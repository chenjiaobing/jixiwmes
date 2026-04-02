package com.base.modules.wms.mes.service;

import com.base.modules.wms.mes.entity.MesProcessRoute;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: MES 工艺路线服务接口
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
public interface IMesProcessRouteService extends IService<MesProcessRoute> {
    
    /**
     * 发布工艺路线
     * @param routeCode 工艺路线编码
     * @return 是否成功
     */
    boolean publish(String routeCode);
    
    /**
     * 停用工艺路线
     * @param routeCode 工艺路线编码
     * @return 是否成功
     */
    boolean disable(String routeCode);
    
    /**
     * 复制工艺路线
     * @param sourceRouteCode 源工艺路线编码
     * @param newRouteCode 新工艺路线编码
     * @return 新工艺路线 ID
     */
    String copyRoute(String sourceRouteCode, String newRouteCode);
}
