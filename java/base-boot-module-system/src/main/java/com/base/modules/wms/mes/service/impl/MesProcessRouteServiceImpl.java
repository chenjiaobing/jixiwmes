package com.base.modules.wms.mes.service.impl;

import com.base.modules.wms.mes.entity.MesProcessRoute;
import com.base.modules.wms.mes.mapper.MesProcessRouteMapper;
import com.base.modules.wms.mes.service.IMesProcessRouteService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * @Description: MES 工艺路线服务实现
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Service
public class MesProcessRouteServiceImpl extends ServiceImpl<MesProcessRouteMapper, MesProcessRoute> implements IMesProcessRouteService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publish(String routeCode) {
        try {
            // 1. 查询工艺路线
            LambdaQueryWrapper<MesProcessRoute> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MesProcessRoute::getRouteCode, routeCode);
            MesProcessRoute route = this.getOne(queryWrapper);
            
            if (route == null) {
                log.error("工艺路线不存在：{}", routeCode);
                return false;
            }
            
            // 2. 更新状态为生效
            route.setStatus("1"); // 1-生效
            route.setUpdateTime(new Date());
            
            // 3. 更新数据库
            boolean success = this.updateById(route);
            
            if (success) {
                log.info("工艺路线发布成功：{}, 版本：{}", routeCode, route.getVersion());
            }
            
            return success;
        } catch (Exception e) {
            log.error("工艺路线发布失败：{}", routeCode, e);
            throw new RuntimeException("发布失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disable(String routeCode) {
        try {
            // 1. 查询工艺路线
            LambdaQueryWrapper<MesProcessRoute> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MesProcessRoute::getRouteCode, routeCode);
            MesProcessRoute route = this.getOne(queryWrapper);
            
            if (route == null) {
                log.error("工艺路线不存在：{}", routeCode);
                return false;
            }
            
            // 2. 更新状态为停用
            route.setStatus("2"); // 2-停用
            route.setUpdateTime(new Date());
            
            // 3. 更新数据库
            boolean success = this.updateById(route);
            
            if (success) {
                log.info("工艺路线停用成功：{}, 版本：{}", routeCode, route.getVersion());
            }
            
            return success;
        } catch (Exception e) {
            log.error("工艺路线停用失败：{}", routeCode, e);
            throw new RuntimeException("停用失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String copyRoute(String sourceRouteCode, String newRouteCode) {
        try {
            // 1. 查询源工艺路线
            LambdaQueryWrapper<MesProcessRoute> sourceQueryWrapper = new LambdaQueryWrapper<>();
            sourceQueryWrapper.eq(MesProcessRoute::getRouteCode, sourceRouteCode);
            MesProcessRoute source = this.getOne(sourceQueryWrapper);
            
            if (source == null) {
                log.error("源工艺路线不存在：{}", sourceRouteCode);
                return null;
            }
            
            // 2. 检查新工艺路线编码是否已存在
            Long count = Long.valueOf(this.count(
                new LambdaQueryWrapper<MesProcessRoute>()
                    .eq(MesProcessRoute::getRouteCode, newRouteCode)
            ));
            
            if (count > 0) {
                log.error("新工艺路线编码已存在：{}", newRouteCode);
                return null;
            }
            
            // 3. 复制并创建新工艺路线
            MesProcessRoute newRoute = new MesProcessRoute();
            BeanUtils.copyProperties(source, newRoute);
            newRoute.setRouteCode(newRouteCode);
            newRoute.setVersion("V1.0"); // 新版本从 V1.0 开始
            newRoute.setStatus("0"); // 草稿状态
            newRoute.setId(null); // 清空 ID，让 MyBatis 生成新 ID
            
            this.save(newRoute);
            
            log.info("工艺路线复制成功：{} -> {}, 新 ID: {}", 
                sourceRouteCode, newRouteCode, newRoute.getId());
            
            return newRoute.getId();
        } catch (Exception e) {
            log.error("工艺路线复制失败", e);
            return null;
        }
    }
}
