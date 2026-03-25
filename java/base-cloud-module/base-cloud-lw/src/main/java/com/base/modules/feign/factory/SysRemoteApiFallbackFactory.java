package com.base.modules.feign.factory;

import com.base.modules.feign.SysRemoteApi;
import com.base.modules.feign.fallback.SysRemoteApiFallback;

import feign.hystrix.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class SysRemoteApiFallbackFactory implements FallbackFactory<SysRemoteApi> {

    @Override
    public SysRemoteApi create(Throwable throwable) {
        SysRemoteApiFallback fallback = new SysRemoteApiFallback();
        fallback.setCause(throwable);
        return fallback;
    }

}
