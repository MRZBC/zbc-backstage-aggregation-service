package com.zbc.service.backstage.aggregation.common.enums;


import com.zbc.service.backstage.aggregation.common.constants.Constant;
import lombok.Getter;

/**
 * 业务异常枚举
 */
@Getter
public enum ErrorEnum {

    REQUEST_INVALID("请求地址无效", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "1001"),
    /**
     * 系统异常
     */
    PARAMETER_ERROR("参数错误", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "00002"),
    UNKNOWN("网络繁忙", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "9999"),
    RUNTIME_ERROR("运行时网络繁忙", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00002"),
    NULL_POINTER_ERROR("空指针异常", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00003"),
    SERVICE_FAULT("服务失败", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00004"),
    REQUEST_ERROR("网络请求失败", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00005"),
    NO_DATA("暂无数据", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00006"),
    SMS_ERROR("短信发送失败", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00007"),
    REDIS_ERROR("缓存异常", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00008"),
    PERMISSIONS_ERROR("权限异常", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00019"),
    ROLE_ERROR("角色异常", Constant.ErrorCode.Mould.SYSTEM + Constant.ErrorCode.Rank.SYSTEM + "00020"),


    /**
     * 管理员
     */
    MANAGER_ERROR_10000("账户或密码错误", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "10000"),
    MANAGER_ERROR_10001("请重新登录", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "10001"),
    MANAGER_ERROR_10002("滑动验证码错误", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "10002"),
    MANAGER_ERROR_10003("当前订单状态不为审核成功状态，无法发起申请", Constant.ErrorCode.Mould.COMMON + Constant.ErrorCode.Rank.BUSINESS + "10000"),


    ;


    private final String message;
    private final String code;

    ErrorEnum(String message, String code) {
        this.message = message;
        this.code = code;
    }

}
