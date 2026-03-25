package com.base.modules.wms.comconf.service.impl;

import com.base.modules.wms.comconf.entity.ComconfModfunAs;
import com.base.modules.wms.comconf.mapper.ComconfModfunAsMapper;
import com.base.modules.wms.comconf.service.IComconfModfunAsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Description: 模块功能分配
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Service
public class ComconfModfunAsServiceImpl extends ServiceImpl<ComconfModfunAsMapper, ComconfModfunAs> implements IComconfModfunAsService {
    @Resource
    private ComconfModfunAsMapper comconfModfunAsMapper;
    @Override
    public List<Map<String, Object>> executeSelect(String sql){
                return   comconfModfunAsMapper.executeSelect(sql);
    }

}
