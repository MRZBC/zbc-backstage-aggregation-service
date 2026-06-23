package com.zbc.service.backstage.aggregation.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.alibaba.fastjson2.JSONObject;
import com.zbc.service.backstage.aggregation.common.enums.ErrorEnum;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.exception.SystemException;
import org.apache.dubbo.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.ServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 描述:
 *
 * @author SHUI
 * @create 2019-03-15 13:50
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public GlobalExceptionHandler() {
    }


    @ResponseBody
    @ExceptionHandler({Exception.class, HttpMessageConversionException.class,})
    @ResponseStatus(value = HttpStatus.OK)
    public ResponseEntity handleException(Throwable e, ServletRequest request) {
        // 请求地址不正确
        APIResponse apiResponse = formatErrorMsg(e);
        if (e instanceof NoHandlerFoundException) {
            log.error(">>> 错误的路径 : [{}] ;  <<<", e.getLocalizedMessage());
            return ResponseEntity.ok(apiResponse);
        }
        log.error(">>> HANDLE EXCEPTION MESSAGE : [{}] ; PARAM : [{}] <<<", e.getLocalizedMessage(),
                JSONObject.toJSONString(request.getParameterMap()));
        log.error(">>> 异常 时间 [{}] 异常信息 ", new Date(), e);
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * 转换异常
     *
     * @param e
     * @return
     */
    public static APIResponse formatErrorMsg(Throwable e) {
        String code = null;
        String message = null;

        // 业务异常
        if (e instanceof SystemException) {
            code = ((SystemException) e).getCode();
            message = e.getMessage();
        }

        if (e instanceof BlException) {
            code = ((BlException) e).getCode();
            message = e.getMessage();
        }

        // 请求地址不正确
        if (e instanceof NoHandlerFoundException) {
            code = ErrorEnum.REQUEST_INVALID.getCode();
            message = "无该接口！";
        }
        // 接口请求方法不正确
        if (e instanceof HttpRequestMethodNotSupportedException) {
            code = ErrorEnum.REQUEST_INVALID.getCode();
            message = "接口请求方法不正确！";
        }
        // 接口请求方法不正确
        if (e instanceof HttpMediaTypeNotSupportedException) {
            code = ErrorEnum.REQUEST_INVALID.getCode();
            message = "接口请求媒体类型不对应！";
        }

        // 参数缺失
        if (e instanceof MissingServletRequestPartException) {
            code = ErrorEnum.PARAMETER_ERROR.getCode();
            message = "接口参数错误";
        }
        if (e instanceof MethodArgumentNotValidException) {
            List<ObjectError> allErrors = ((MethodArgumentNotValidException) e).getBindingResult().getAllErrors();
            ArrayList<String> list = new ArrayList<>();
            for (ObjectError allError : allErrors) {
                list.add(allError.getDefaultMessage());
            }
            code = ErrorEnum.PARAMETER_ERROR.getCode();
            message = list.get(0);
        }
        if (e instanceof BindException) {
            List<ObjectError> allErrors = ((BindException) e).getBindingResult().getAllErrors();
            ArrayList<String> list = new ArrayList<>();
            for (ObjectError allError : allErrors) {
                list.add(allError.getDefaultMessage());
            }
            code = ErrorEnum.PARAMETER_ERROR.getCode();
            message = list.get(0);
        }
        if (e instanceof HttpMessageNotReadableException) {
            code = ErrorEnum.PARAMETER_ERROR.getCode();
            message = "接口参数错误";
        }

        if (StringUtils.isBlank(code)) {
            code = "-1";
            message = "系统异常，请联系技术支持！";
        }
        // 权限异常
        if (e instanceof NotPermissionException) {
            code = ErrorEnum.PERMISSIONS_ERROR.getCode();
            message = e.getMessage();
        }
        // 角色异常
        if (e instanceof NotRoleException) {
            code = ErrorEnum.ROLE_ERROR.getCode();
            message = e.getMessage();
        }
        // 未能读取到有效 token
        if (e instanceof NotLoginException) {
            code = ErrorEnum.MANAGER_ERROR_10001.getCode();
            message = ErrorEnum.MANAGER_ERROR_10001.getMessage();
        }
        return new APIResponse(code, message);
    }


}
