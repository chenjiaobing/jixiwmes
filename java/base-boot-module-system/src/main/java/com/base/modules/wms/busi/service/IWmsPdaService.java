package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public interface IWmsPdaService {
    Object queryListType01(Page<ApiResultEntity> page, HashMap<String, String> querymap,String listType,int pageSize);


    Object updaeTaskType01(ApiEntity apiEntity) throws InvocationTargetException, IllegalAccessException;

    void loadTaskConf()  throws Exception;

    Map<String, Object> queryCensusType01(HashMap<String, String> querymap) throws Exception;

    Result<?> getTaskImByStackNo(String linkNo, String stackNo, String taskType);

    Object checkByStackNo(String stackNo);

    Integer getFbNumByTaskNo(String taskNo,String stackNo);

    Object getStackImg(String taskNo);

    Result<?> checkByTarbinNo(String binNo, String taskNo);

    Result<?> checkByStackNoOrSave(String stackNo,String imNo,String stackName);

    Object getImType(String taskNo,String queryType);

}
