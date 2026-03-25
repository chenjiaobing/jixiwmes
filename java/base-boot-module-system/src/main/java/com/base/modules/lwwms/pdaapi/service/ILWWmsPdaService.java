package com.base.modules.lwwms.pdaapi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.entity.ApiResultEntity;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;

public interface ILWWmsPdaService {
    Page<ApiResultEntity> queryListType01(Page<ApiResultEntity> page, HashMap<String, String> querymap,String listType,int pageNo,int pageSize);
    Result<?> updaeTaskType01(ApiEntity apiEntity) throws Exception;
    Result<?> pdaPrint(ApiEntity apiEntity,String printQuery) throws InvocationTargetException, IllegalAccessException;

    Result<?> pdaPrint2(ApiEntity apiEntity,String printQuery) throws InvocationTargetException, IllegalAccessException;
 }
