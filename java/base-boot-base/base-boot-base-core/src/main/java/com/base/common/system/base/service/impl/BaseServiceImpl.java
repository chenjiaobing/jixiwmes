package com.base.common.system.base.service.impl;

import com.base.common.system.base.entity.BaseEntity;
import com.base.common.system.base.service.BaseService;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * Service 基类实现
 * 所有业务 Service 实现类继承此类
 *
 * @author dangzhenghui@163.com
 * @date 2019-4-21
 */
@Slf4j
public class BaseServiceImpl<M extends BaseMapper<T>, T extends BaseEntity>
        extends ServiceImpl<M, T> implements BaseService<T> {

}