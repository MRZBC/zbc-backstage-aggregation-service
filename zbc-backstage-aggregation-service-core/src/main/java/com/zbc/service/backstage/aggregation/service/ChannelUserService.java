package com.zbc.service.backstage.aggregation.service;


import com.zbc.service.backstage.aggregation.domain.request.APIChannelPageRequest;
import com.zbc.service.backstage.aggregation.domain.vo.DataStatisticsVO;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageResult;
import com.zbc.service.user.common.domain.base.ResultStatus;
import com.zbc.service.user.domain.dto.ChannelUserDTO;
import com.zbc.service.user.domain.dto.RetrieveChannelUserDTO;
import com.zbc.service.user.domain.request.AddChannelUser;
import com.zbc.service.user.domain.request.UpdateChannelUserRequest;


public interface ChannelUserService {
    /**
     * 新增分销渠道
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> addChannelUser(AddChannelUser request);

    /**
     * 查看分销渠道
     *
     * @param channelNo 频道号
     * @return {@link APIResponse }<{@link RetrieveChannelUserDTO }>
     */
    APIResponse<RetrieveChannelUserDTO> retrieveChannelUser(String channelNo);

    /**
     * 更新分销渠道
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link ResultStatus }>
     */
    APIResponse<ResultStatus> updateChannelUser(UpdateChannelUserRequest request);

    /**
     * 数据统计
     *
     * @return {@link APIResponse }<{@link DataStatisticsVO }>
     */
    APIResponse<DataStatisticsVO> dataStatistics();

    /**
     * 分销列表页面
     *
     * @param request 请求
     * @return {@link APIResponse }<{@link PageResult }<{@link ChannelUserDTO }>>
     */
    APIResponse<PageResult<ChannelUserDTO>> channelPageByManagerNo(APIChannelPageRequest request);
}
