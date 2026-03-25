package org.jeecg.modules.base.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.apache.ibatis.annotations.Param;
import com.base.common.api.dto.LogDTO;
import org.jeecg.modules.base.entity.DiItLog;

import java.util.List;
import java.util.Map;

public interface BaseCommonMapper {

    /**
     * 保存日志
     * @param dto
     */
    //@SqlParser(filter=true)
    @InterceptorIgnore(illegalSql = "true", tenantLine = "true")
    void saveLog(@Param("dto")LogDTO dto);
    /**
     * 保存日志
     * @param dto
     */
    //@SqlParser(filter=true)
    @InterceptorIgnore(illegalSql = "true", tenantLine = "true")
    void saveDataLog(@Param("dto")LogDTO dto);
    /**
     * 保存日志
     * @param dto
     */
    //@SqlParser(filter=true)
//    @InterceptorIgnore(illegalSql = "true", tenantLine = "true")
    void addDiLog(@Param("dto") DiItLog dto);


    String queryMaxDataVer(@Param("tableName") String tableName, @Param("dataId") String dataId);

    List<Map<String,String>> queryMapByCodeValue(@Param("code") String code, @Param("value") String value);
}
