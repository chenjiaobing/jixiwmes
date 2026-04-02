package com.base.modules.wms.print.service.impl;

import com.base.modules.wms.print.entity.PrintLog;
import com.base.modules.wms.print.mapper.PrintLogMapper;
import com.base.modules.wms.print.service.IPrintLogService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 打印日志
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class PrintLogServiceImpl extends ServiceImpl<PrintLogMapper, PrintLog> implements IPrintLogService {

}
