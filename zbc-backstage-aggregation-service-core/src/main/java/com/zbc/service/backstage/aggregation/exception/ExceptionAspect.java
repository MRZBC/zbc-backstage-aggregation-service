package com.zbc.service.backstage.aggregation.exception;


import com.alibaba.fastjson2.JSON;
import com.zbc.service.user.common.domain.base.APIResponse;
import com.zbc.service.user.common.enums.SystemErrorEnum;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 描述:
 *
 * @author SHUI
 * @create 2020-11-05 4:51 下午
 */
@Aspect
@Component
@Slf4j
public class ExceptionAspect {

    @Pointcut("execution(public com.zbc.service.user.common.domain.base.APIResponse com.zbc.service.backstage.aggregation.service.impl.*mpl.*(..))")
    public void logPointCut() {

    }

    @Around("logPointCut()")
    public APIResponse<?> calcAround(ProceedingJoinPoint joinPoint) {
        APIResponse<?> message = null;
        try {
            message = (APIResponse<?>) joinPoint.proceed(); // 执行目标方法
            log.debug("-> 接口返回值 : [{}]", JSON.toJSONString(message));
            return message;
        } catch (Exception e) {
            if (message == null) {
                message = new APIResponse<>();
            }
            ExceptionProcessor.catchException(log, e, message);
        } catch (Throwable throwable) {
            if (message == null) {
                message = new APIResponse<>();
            }
            log.error("calcAround printStackTrace ", throwable);
            ExceptionProcessor.catchException(log, new BlException(SystemErrorEnum.UNEXPECTED_ERROR), message);
        }
        return message;
    }

}
