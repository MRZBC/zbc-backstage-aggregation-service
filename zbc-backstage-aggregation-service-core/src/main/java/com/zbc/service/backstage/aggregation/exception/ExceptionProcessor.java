package com.zbc.service.backstage.aggregation.exception;

import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.enums.SystemErrorEnum;
import com.zbc.service.user.common.exception.SystemException;
import org.apache.dubbo.common.utils.StringUtils;
import org.slf4j.Logger;

import java.sql.SQLException;
import java.sql.SQLSyntaxErrorException;

/**
 * 描述:
 * 链接服务
 *
 * @author SHUI
 * @create 2020-10-19 6:48 下午
 */
public class ExceptionProcessor {

    /**
     * Process exception
     */
    public static void catchException(final Logger log, Exception e, APIResponse<?> message) {
        if (StringUtils.isNotBlank(e.getMessage())) {
            message.setMessage(e.getMessage());
            log.error(e.getMessage(), e);
        } else {
            log.error("catchException printStackTrace", e);
            message.setMessage(SystemErrorEnum.UNEXPECTED_ERROR.getMessage());
        }
        if (e instanceof BlException) {
            message.setCode(((BlException) e).getCode());
            return;
        }
        if (e instanceof SystemException) {
            message.setCode(((SystemException) e).getCode());
            return;
        }

        if (e instanceof SQLException || e instanceof SQLSyntaxErrorException) {
            String message1 = SystemErrorEnum.SERVICE_ERROR.getMessage();
            String msg = String.format(message1, "数据获取失败");
            message.setMessage(msg);
            message.setCode(SystemErrorEnum.PARAMETER_ERROR.getCode());
            return;
        } else {
            message.setMessage(SystemErrorEnum.UNEXPECTED_ERROR.getMessage());
            message.setCode(SystemErrorEnum.UNEXPECTED_ERROR.getCode());
        }
        message.setCode(SystemErrorEnum.UNEXPECTED_ERROR.getCode());
    }

}
