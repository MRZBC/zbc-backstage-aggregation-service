package com.zbc.service.backstage.aggregation.service.impl;


import com.zbc.service.backstage.aggregation.domain.request.APIChannelPageRequest;
import com.zbc.service.backstage.aggregation.domain.vo.DataStatisticsVO;
import com.zbc.service.backstage.aggregation.helper.ManagerLoginInfoHelper;
import com.zbc.service.backstage.aggregation.service.ChannelUserService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.ChannelUserDTO;
import com.zbc.service.user.domain.dto.GetChannelAmountDTO;
import com.zbc.service.user.domain.dto.RetrieveChannelUserDTO;
import com.zbc.service.user.domain.request.AddChannelUser;
import com.zbc.service.user.domain.request.ChannelPageRequest;
import com.zbc.service.user.domain.request.UpdateChannelUserRequest;
import com.zbc.service.user.service.ChannelUserInterface;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ChannelUserServiceImpl implements ChannelUserService {

    @DubboReference
    private ChannelUserInterface channelUserInterface;

    @Override
    public APIResponse<ResultStatus> addChannelUser(AddChannelUser request) {
        String managerNo = ManagerLoginInfoHelper.getManagerNo();
        request.setManagerNo(managerNo);
        ResultStatus rpcResult = channelUserInterface.addChannelUser(request).get();
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<RetrieveChannelUserDTO> retrieveChannelUser(String channelNo) {
        RetrieveChannelUserDTO resultStatus = channelUserInterface.retrieveChannelUser(channelNo).get();
        return new APIResponse<>(resultStatus);
    }

    @Override
    public APIResponse<ResultStatus> updateChannelUser(UpdateChannelUserRequest request) {
        ResultStatus rpcResult = channelUserInterface.updateChannelUser(request).get();
        return new APIResponse<>(new ResultStatus(rpcResult.getStatus()));
    }

    @Override
    public APIResponse<DataStatisticsVO> dataStatistics() {
        // 获取当前登录的 managerNo
        String managerNo = ManagerLoginInfoHelper.getManagerNo();

        // 获取渠道金额信息
        GetChannelAmountDTO channelAmountDTO = channelUserInterface.getChannelAmount(managerNo).get();

        // 构建数据统计对象（仅渠道统计数据，性能数据已移除）
        DataStatisticsVO dataStatisticsVO = new DataStatisticsVO();
        dataStatisticsVO.setAccumulatedAmount(0D);
        dataStatisticsVO.setAmountOfThisMonth(0D);
        dataStatisticsVO.setCompareWithYesterday(0D);
        dataStatisticsVO.setTotalsChannelAmount(channelAmountDTO.getTotalsChannelAmount());
        dataStatisticsVO.setEnableChannelAmount(channelAmountDTO.getEnableChannelAmount());

        return new APIResponse<>(dataStatisticsVO);
    }

    @Override
    public APIResponse<PageResult<ChannelUserDTO>> channelPageByManagerNo(APIChannelPageRequest request) {
        Integer currentPage = request.getCurrentPage();
        Integer pageSize = request.getPageSize();
        String managerNo = ManagerLoginInfoHelper.getManagerNo();

        PageResult<ChannelUserDTO> pageResult = new PageResult<>(currentPage, pageSize);
        try {
            ChannelPageRequest channelPageRequest = new ChannelPageRequest();
            channelPageRequest.setManagerNo(managerNo);
            channelPageRequest.setUsername(request.getUsername());
            channelPageRequest.setMobile(request.getMobile());
            channelPageRequest.setStatus(request.getStatus());
            channelPageRequest.setCurrentPage(currentPage);
            channelPageRequest.setPageSize(pageSize);
            PageResult<ChannelUserDTO> rpcResult = channelUserInterface.channelPageByManagerNo(channelPageRequest).get();
            pageResult.setBody(rpcResult.getBody());
            pageResult.setTotal(rpcResult.getTotal());
            // 绩效数据已移除
            return new APIResponse<>(pageResult);
        } catch (Exception e) {
            log.error("分销列表页面查询错误： ", e);
            return new APIResponse<>(pageResult);
        }
    }
}
