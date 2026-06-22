package com.zbc.service.backstage.aggregation.controller;


import com.zbc.service.backstage.aggregation.domain.request.APIChannelPageRequest;
import com.zbc.service.backstage.aggregation.domain.vo.DataStatisticsVO;
import com.zbc.service.backstage.aggregation.service.ChannelUserService;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.ChannelUserDTO;
import com.zbc.service.user.domain.dto.RetrieveChannelUserDTO;
import com.zbc.service.user.domain.request.AddChannelUser;
import com.zbc.service.user.domain.request.UpdateChannelUserRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController()
@RequestMapping("/back-api/v1/channel-user")
public class ChannelUserController {
    @Autowired
    private ChannelUserService channelUserService;

    /**
     * 新增分销渠道
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/add")
    public ResponseEntity<APIResponse<ResultStatus>> addChannelUser(@RequestBody AddChannelUser request) {
        APIResponse<ResultStatus> result = channelUserService.addChannelUser(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 查看分销渠道
     *
     * @param channelNo 渠道用户id
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ChannelUserDTO }>>
     */
    @GetMapping("/retrieve/{channelNo}")
    public ResponseEntity<APIResponse<RetrieveChannelUserDTO>> retrieveChannelUser(@PathVariable("channelNo") String channelNo) {
        APIResponse<RetrieveChannelUserDTO> result = channelUserService.retrieveChannelUser(channelNo);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新分销渠道
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link ResultStatus }>>
     */
    @PostMapping("/update")
    public ResponseEntity<APIResponse<ResultStatus>> updateChannelUser(@RequestBody UpdateChannelUserRequest request) {
        APIResponse<ResultStatus> result = channelUserService.updateChannelUser(request);
        return ResponseEntity.ok(result);
    }

    /**
     * 数据统计
     *
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link DataStatisticsVO }>>
     */
    @GetMapping("/data-statistics/query")
    public ResponseEntity<APIResponse<DataStatisticsVO>> dataStatistics() {
        APIResponse<DataStatisticsVO> result = channelUserService.dataStatistics();
        return ResponseEntity.ok(result);
    }

    /**
     * 分销列表页面
     *
     * @param request 请求
     * @return {@link ResponseEntity }<{@link APIResponse }<{@link PageResult }<{@link ChannelUserDTO }>>>
     */
    @PostMapping("/channel/page")
    public ResponseEntity<APIResponse<PageResult<ChannelUserDTO>>> channelPageByManagerNo(@RequestBody APIChannelPageRequest request) {
        APIResponse<PageResult<ChannelUserDTO>> result = channelUserService.channelPageByManagerNo(request);
        return ResponseEntity.ok(result);
    }
}
