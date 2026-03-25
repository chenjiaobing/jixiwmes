package com.base.modules.wms.busi.webapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.mapper.BusiStockMapper;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.entity.BusiTaskTp;
import com.base.modules.wms.busi.webapi.mapper.BusiScanLogWvMapper;
import com.base.modules.wms.busi.webapi.mapper.BusiStockWvMapper;
import com.base.modules.wms.busi.webapi.mapper.BusiTaskTpMapper;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.webapi.service.IBusiTaskTpService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Description: 序列号库存视图
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiScanLogWvServiceImpl extends ServiceImpl<BusiScanLogWvMapper, BusiScanLogWv> implements IBusiScanLogWvService {

}
