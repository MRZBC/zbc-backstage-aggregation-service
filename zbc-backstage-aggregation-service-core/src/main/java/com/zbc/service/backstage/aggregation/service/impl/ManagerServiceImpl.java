package com.zbc.service.backstage.aggregation.service.impl;


import cn.dev33.satoken.stp.SaLoginConfig;
import cn.dev33.satoken.stp.StpUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.zbc.service.backstage.aggregation.common.enums.ErrorEnum;
import com.zbc.service.backstage.aggregation.configurer.SwapcodeConfig;
import com.zbc.service.backstage.aggregation.domain.model.ManagerLoginInfo;
import com.zbc.service.backstage.aggregation.domain.model.Meta;
import com.zbc.service.backstage.aggregation.domain.request.APIUserLoginRequest;
import com.zbc.service.backstage.aggregation.domain.request.DeleteManagerRequest;
import com.zbc.service.backstage.aggregation.domain.vo.ManagerVO;
import com.zbc.service.backstage.aggregation.domain.vo.MenuVO;
import com.zbc.service.backstage.aggregation.exception.BlException;
import com.zbc.service.backstage.aggregation.helper.ManagerLoginInfoHelper;
import com.zbc.service.backstage.aggregation.service.ManagerService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.common.enums.StatusYNEnum;
import com.zbc.service.user.common.utils.EntityUtils;
import com.zbc.service.user.domain.dto.ManagerDTO;
import com.zbc.service.user.domain.dto.ManagerDetailDTO;
import com.zbc.service.user.domain.dto.SysMenuDTO;
import com.zbc.service.user.domain.enums.MenuTypeEnum;
import com.zbc.service.user.domain.request.*;
import com.zbc.service.user.service.ManagerInterface;
import com.zbc.service.user.service.RolesAndPermissionInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ManagerServiceImpl implements ManagerService {

    @DubboReference
    private ManagerInterface managerInterface;
    @Autowired
    private SwapcodeConfig.Matcher matcher;
    @DubboReference
    private RolesAndPermissionInterface rolesAndPermissionInterface;
    @Autowired
    @Qualifier("permissionCache")
    private Cache<String, List<String>> permissionCache;
    @Autowired
    @Qualifier("roleCache")
    private Cache<String, List<String>> roleCache;

    /**
     * 登录
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    @Override
    public APIResponse<ManagerVO> login(APIUserLoginRequest request) {
        ManagerVO managerVO = loginProcessing(request);
        return new APIResponse<>(managerVO);
    }

    @Override
    public APIResponse<ManagerVO> verifyLogin(APIUserLoginRequest request, HttpServletRequest httpServletRequest) {
        // 滑动验证
        swipeCaptchaToVerify(request, httpServletRequest);
        ManagerVO managerVO = loginProcessing(request);
        return new APIResponse<>(managerVO);
    }

    /**
     * 查找所有业务经理列表
     *
     * @return 业务经理列表
     */
    @Override
    public APIResponse<List<ManagerDTO>> findAllManager() {
        List<ManagerDTO> allManager = managerInterface.findAllManager().get();
        return new APIResponse<>(allManager);
    }

    @Override
    public APIResponse<List<MenuVO>> findAllMenu() {
        String managerNo = ManagerLoginInfoHelper.getManagerNo();
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.getRoleMenusByManagerNo(managerNo).get();
        sysMenuDTOS = sysMenuDTOS.stream().filter(menu -> !menu.getMenuType().equals(MenuTypeEnum.BUTTON.getCode())).collect(Collectors.toList());
        return new APIResponse<>(buildMenuTreeByBFS(sysMenuDTOS));
    }

    @Override
    public APIResponse<List<String>> findButtonByMenuNo(String menuNo) {
        String managerNo = ManagerLoginInfoHelper.getManagerNo();
        List<SysMenuDTO> sysMenuDTOS = rolesAndPermissionInterface.getRoleMenusByManagerNo(managerNo).get();
        sysMenuDTOS = sysMenuDTOS.stream().filter(menu -> menu.getMenuType().equals(MenuTypeEnum.BUTTON.getCode())).collect(Collectors.toList());
        List<String> menuNoList = sysMenuDTOS.stream().map(SysMenuDTO::getMenuNo).distinct().collect(Collectors.toList());
        return new APIResponse<>(menuNoList);
    }

    @Override
    public APIResponse<ResultStatus> addManager(AddManagerRequest request) {
        ResultStatus rpcResult = managerInterface.addManager(request).get();
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> enableOrDisableManager(EnableOrDisableManagerRequest request) {
        ResultStatus rpcResult = managerInterface.enableOrDisableManager(request).get();
        String managerNo = request.getManagerNo();
        String isEnable = request.getIsEnable();
        if (isEnable.equals(StatusYNEnum.NO.getCode())) {
            StpUtil.logout(managerNo);
        }
        clearUserRightsCache(request.getManagerNo());
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> deleteManager(DeleteManagerRequest request) {
        String managerNo = request.getManagerNo();
        ResultStatus rpcResult = managerInterface.deleteManager(managerNo).get();
        // 清除该用户缓存
        clearUserRightsCache(request.getManagerNo());
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<ManagerDetailDTO> managerDetail(String managerNo) {
        ManagerDetailDTO resultStatus = managerInterface.managerDetailByManagerNo(managerNo).get();
        return new APIResponse<>(resultStatus);
    }

    @Override
    public APIResponse<ResultStatus> updateManager(UpdateManagerRequest request) {
        ResultStatus rpcResult = managerInterface.updateManager(request).get();
        // 清除该用户缓存
        clearUserRightsCache(request.getManagerNo());
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<ResultStatus> updatePassword(UpdatePasswordRequest request) {
        ResultStatus rpcResult = managerInterface.updatePasswordByManagerNo(request).get();
        StpUtil.logout(request.getManagerNo());
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<PageResult<ManagerDTO>> managerPage(ManagerPageRequest request) {
        PageResult<ManagerDTO> rpcResult = managerInterface.managerPage(request).get();
        PageResult<ManagerDTO> resultStatus = new PageResult<>();
        resultStatus.setBody(rpcResult.getBody());
        resultStatus.setTotal(rpcResult.getTotal());
        return new APIResponse<>(resultStatus);
    }

    /************************* 内部方法 *************************/

    private ManagerVO loginProcessing(APIUserLoginRequest request) {
        String mobile = request.getMobile();
        String password = request.getPassword();
        if (StringUtils.isBlank(mobile) || StringUtils.isBlank(password)) {
            throw new BlException(ErrorEnum.PARAMETER_ERROR);
        }

        ManagerRequest managerRequest = EntityUtils.build(request, ManagerRequest.class);
        ManagerDTO managerDTO = managerInterface.queryManagerInfo(managerRequest).get();

        password = DigestUtils.md5DigestAsHex(password.getBytes());

        // 比对密码
        if (!password.equals(managerDTO.getPassword())) {
            //密码错误
            throw new BlException(ErrorEnum.MANAGER_ERROR_10000);
        }

        Map<String, Object> extraData = new HashMap<>();
        extraData.put("mobile", request.getMobile());
        extraData.put("username", managerDTO.getUsername());
        // 根据账号id，进行登录
        StpUtil.login(managerDTO.getManagerNo(), SaLoginConfig.setExtraData(extraData));
        // 在登录时缓存 ManagerLoginInfo 对象
        ManagerLoginInfo managerLoginInfo = EntityUtils.build(managerDTO, ManagerLoginInfo.class);
        StpUtil.getSession().set(managerDTO.getManagerNo(), managerLoginInfo);
        ManagerVO managerVO = EntityUtils.build(managerDTO, ManagerVO.class);
        managerVO.setTokenName(StpUtil.getTokenName());
        managerVO.setToken(StpUtil.getTokenValue());
        return managerVO;
    }

    private void swipeCaptchaToVerify(APIUserLoginRequest request, HttpServletRequest httpServletRequest) {
        String ipAddress = httpServletRequest.getHeader("x-forwarded-for");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("HTTP_CLIENT_IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getRemoteAddr();
        }
        log.info("员工登录：{},IP：{}", request, ipAddress);
        Boolean match = matcher.match(request.getSessionId(), request.getSig(), request.getToken(), request.getScene(), ipAddress);
        if (match == null || match.equals(false)) {
            throw new BlException(ErrorEnum.MANAGER_ERROR_10002);
        }
    }


    /************************* 内部方法 *************************/


    public List<MenuVO> buildMenuTreeByBFS(List<SysMenuDTO> sysMenuDTOS) {
        // 1. DTO → VO 映射
        Map<String, MenuVO> voMap = new HashMap<>(sysMenuDTOS.size());
        for (SysMenuDTO dto : sysMenuDTOS) {
            MenuVO vo = new MenuVO();
            // 填充 Meta
            Meta meta = new Meta();
            meta.setMenuNo(dto.getMenuNo());
            meta.setTitle(dto.getTitle());
            meta.setIcon(dto.getIcon());
            vo.setMeta(meta);
            // 其它字段
            vo.setPath(dto.getPath());
            vo.setComponent(dto.getComponent());
            vo.setName(dto.getName());
            vo.setParentId(dto.getParentId());
            vo.setSort(dto.getSort());
            vo.setMenuType(dto.getMenuType());
            vo.setRemark(dto.getRemark());

            voMap.put(dto.getMenuNo(), vo);
        }
        // 2. 组装树
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO vo : voMap.values()) {
            String pid = vo.getParentId();
            if (pid == null || !voMap.containsKey(pid)) {
                // 没有父节点，归为根节点
                roots.add(vo);
            } else {
                // 挂载到父节点
                voMap.get(pid).getChildren().add(vo);
            }
        }

        // 3. 迭代排序：先给根节点排序，再给每层 children 排序
        // 3.1 根节点升序
        roots.sort(Comparator.comparing(MenuVO::getSort, Comparator.nullsLast(Integer::compareTo)));

        // 3.2 用栈遍历各层，对子节点列表升序排序
        Deque<MenuVO> stack = new ArrayDeque<>(roots);
        while (!stack.isEmpty()) {
            MenuVO current = stack.pop();
            List<MenuVO> children = current.getChildren();
            // 从小到大排序，null 最后
            children.sort(Comparator.comparing(MenuVO::getSort, Comparator.nullsLast(Integer::compareTo)));
            // 将下一层节点压栈，继续排序它们的子节点
            for (MenuVO child : children) {
                stack.push(child);
            }
        }

        return roots;
    }

    private MenuVO dtoToVo(SysMenuDTO dto) {
        MenuVO vo = new MenuVO();
        // 如果属性逐个赋值较多，可使用 BeanUtils 或 MapStruct
        BeanUtils.copyProperties(dto, vo, "menuType", "visible", "permCode");
        return vo;
    }

    /**
     * 清除用户权限缓存
     *
     * @param managerNo 后台用户编号
     */
    private void clearUserRightsCache(String managerNo) {
        permissionCache.invalidate(managerNo);
        roleCache.invalidate(managerNo);
        // 登出该用户
        StpUtil.logout(managerNo);
    }
}
