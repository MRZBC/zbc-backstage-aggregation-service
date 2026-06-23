package com.zbc.service.backstage.aggregation.exception;


import com.alibaba.fastjson2.JSON;
import com.zbc.service.backstage.aggregation.common.enums.ErrorEnum;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.domain.base.PageRequest;
import com.zbc.service.user.common.enums.SystemErrorEnum;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 描述:
 * 传输业务异常
 *
 * @author SHUI
 * @create 2020-10-20 1:14 下午
 */
public class BlException extends RuntimeException {

    private String message;

    private String code;

    private PageRequest pageRequest;

    public BlException(String message, String code) {
        super(message);
        this.message = message;
        this.code = code;
    }

    public BlException(Throwable e) {
        this.message = e.getMessage();
        this.code = SystemErrorEnum.UNEXPECTED_ERROR.getCode();
    }

    public BlException(String message) {
        super(message);
        this.message = String.format(SystemErrorEnum.PARAMETER_ERROR.getMessage(), message);
        this.code = SystemErrorEnum.PARAMETER_ERROR.getCode();
    }

    public BlException(ErrorEnum enums) throws RuntimeException {
        super(enums.getMessage());
        this.message = enums.getMessage();
        this.code = enums.getCode();
    }

    public BlException(SystemErrorEnum enums) throws RuntimeException {
        this.message = enums.getMessage();
        this.code = enums.getCode();
    }

    public BlException(SystemErrorEnum enums, String errorMessgae) {
        this.message = String.format(enums.getMessage(), errorMessgae);
        this.code = enums.getCode();
    }

    public BlException(SystemErrorEnum enums, PageRequest pageRequest) throws RuntimeException {
        this.message = enums.getMessage();
        this.code = enums.getCode();
        this.pageRequest = pageRequest;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public String getCode() {
        return code;
    }

    public PageRequest getPageRequest() {
        return pageRequest;
    }

    public void setPageRequest(PageRequest pageRequest) {
        this.pageRequest = pageRequest;
    }

    public static void write(HttpServletResponse response, ErrorEnum errorEnum) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.getOutputStream().write(JSON.toJSONString(new APIResponse(errorEnum.getCode(), errorEnum.getMessage())).getBytes("UTF-8"));
    }

    public static void write(HttpServletResponse response, String code, String message) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.getOutputStream()
                .write(JSON.toJSONString(new APIResponse(code, message))
                        .getBytes("UTF-8"));
    }
}
