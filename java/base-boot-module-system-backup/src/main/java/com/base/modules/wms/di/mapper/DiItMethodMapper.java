package com.base.modules.wms.di.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.di.entity.DiItMethod;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * @Description: 数据集成
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface DiItMethodMapper extends BaseMapper<DiItMethod> {
    /**
     * 传递sql执行
     * @param sql
     * @return
     */
    @Insert("${sql}")
    int creatDatacoll(@Param("sql") String sql);
    /**
     * 传递sql执行
     * @param sql
     * @return
     */
    @Select("${sql}")
    List<Map<String, Object>> selectDatacoll(@Param("sql") String sql);
    @Select("select count(*) from ${tableName} where id = #{id}")
    int getByTableNameId(@Param("tableName")String tableName,@Param("id") String id);
}
