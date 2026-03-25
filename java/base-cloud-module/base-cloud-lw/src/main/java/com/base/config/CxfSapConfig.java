package com.base.config;
import com.base.modules.ws.service.*;
import org.apache.cxf.Bus;
import org.apache.cxf.bus.spring.SpringBus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.xml.ws.Endpoint;
@Configuration
public class CxfSapConfig {
    /**
     * 接收sap物料主数据接口
     */
    private final static String WEBSERVICE_PATH_sapgoods = "/wms/api/sapgoods";
    @Autowired
    private  SapGoodsService sapGoodsService;
    @Bean(name = Bus.DEFAULT_BUS_ID)
    public SpringBus springBus(){
        return new SpringBus();
    }
    /**
     * 获取物料主数据
     * @return
     */
    @Bean
    public Endpoint endpointsapGoods(){
        try {
            EndpointImpl endpoint = new EndpointImpl(springBus(), sapGoodsService);
            endpoint.publish(WEBSERVICE_PATH_sapgoods);
            return endpoint;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }





}
