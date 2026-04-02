package com.base.modules.wms.busi.mapper;

import java.util.List;

import com.base.modules.wms.busi.entity.BusiTaskIm;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiResourcePlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 资源计划表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiResourcePlanMapper extends BaseMapper<BusiResourcePlan> {

    void deleteByImNo(@Param("imNo") String imNo,@Param("lineItemNo") String lineItemNo);

    List<BusiResourcePlan> getFanbaoResPlan(@Param("linkNo")String linkNo,@Param("linkType") String linkType,@Param("resourceType") String resourceType,@Param("storageArea") String storageArea);
    List<BusiResourcePlan> getFanbaoResPlan1(@Param("linkNo")String linkNo,@Param("linkType") String linkType,@Param("resourceType") String resourceType,@Param("storageArea") String storageArea);
    List<BusiResourcePlan> getFanbaoResPlan2(@Param("linkNo")String linkNo,@Param("linkType") String linkType);

    List<BusiResourcePlan> getPlanByLinkNo(@Param("linkNo")String linkNo,@Param("userNO") String userNO,@Param("resType") String resType,@Param("materialCode") String materialCode);

    List<BusiTaskIm> getPlanByLinkNo1(@Param("linkNo")String linkNo, @Param("userNO") String userNO, @Param("taskType") String taskType, @Param("taskStatus") String taskStatus);
}
