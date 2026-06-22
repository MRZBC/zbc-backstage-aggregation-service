package com.zbc.service.backstage.aggregation.configurer;

import com.alibaba.fastjson2.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.afs.model.v20180112.AuthenticateSigRequest;
import com.aliyuncs.afs.model.v20180112.AuthenticateSigResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.zbc.service.backstage.aggregation.common.enums.ErrorEnum;
import com.zbc.service.backstage.aggregation.exception.BlException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SwapcodeConfig {

    @Value("${aliyun.afs.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.afs.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.afs.app-key}")
    private String appKey;

    @Bean(name = "acsClient")
    public IAcsClient iClientProfile() throws ClientException {
        String regionid = "cn-hangzhou";
        IClientProfile profile = DefaultProfile.getProfile(regionid, accessKeyId, accessKeySecret);
        IAcsClient client = new DefaultAcsClient(profile);
        DefaultProfile.addEndpoint("cn-hangzhou", "cn-hangzhou", "afs", "afs.aliyuncs.com");
        return client;
    }

    @Bean
    public Matcher check(@Qualifier("acsClient") IAcsClient client) {
        return (sessionId, sig, token, scene, remoteIp) -> {
            AuthenticateSigRequest request = new AuthenticateSigRequest();
            request.setSessionId(sessionId);
            request.setSig(sig);
            request.setToken(token);
            request.setScene(scene);
            request.setAppKey(appKey);
            request.setRemoteIp(remoteIp);
            try {
                log.info("滑动验证入参:{}", JSONObject.toJSONString(request));
                AuthenticateSigResponse response = client.getAcsResponse(request);
                log.info("滑动验证响应:{}", JSONObject.toJSONString(response));
                if (response.getCode().equals(100)) {
                    return true;
                } else if (response.getCode().equals(900)) {
                    return false;
                } else {
                    throw new BlException(ErrorEnum.REQUEST_ERROR);
                }
            } catch (Exception e) {
                log.error("滑动验证错误:", e);
                throw new BlException(ErrorEnum.REQUEST_ERROR);
            }
        };
    }

    public interface Matcher {
        /**
         * 校验
         */
        Boolean match(String sessionId, String sig, String token, String scene, String remoteIp);
    }
}
