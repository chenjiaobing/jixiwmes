package com.base.modules.wms.busi.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiDayPlan;
import com.base.modules.wms.busi.vo.BusiTaskImVo;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiTaskImMapper extends BaseMapper<BusiTaskIm> {

    void deleteByImNo(@Param("imNo") String imNo);

    int getCountJyTaskNum(@Param("linkNo")String linkNo,@Param("materialCode") String materialCode);

    List<BusiTaskIm> getCountJyTasks(@Param("linkNo") String linkNo,@Param("materialCode") String materialCode);

    List<BusiTaskImVo> treeTaskImMenu(@Param("taskType") String taskType);

    Page<BusiTaskIm> getTaskList(Page<BusiTaskIm> page,@Param("taskIm") BusiTaskImVo taskIm);

    List<Map<String, String>> getByByllbl();

    List<Map<String, String>> getCsrw();

    Map<String, String> getyczs();

    IPage<BusiTaskIm> getTaskListexpressNo(Page<BusiTaskIm> page,@Param("map") HashMap<String,String> map);

    List<BusiTaskIm> getTaskListexpressNo2(@Param("map") HashMap<String,String> map);

    List<BusiTaskIm> getTaskListecfj(@Param("map") HashMap<String,String> map);
    List<BusiTaskIm> getTaskImO(@Param("material_code") String material_code,@Param("warehouse_code") String warehouse_code,@Param("task_type") String task_type,@Param("task_status") String task_status);

    List<BusiDayPlan> getTaskListecfjxq(@Param("map") HashMap<String,String> map);

    List<BusiDayPlan> getTaskListecfjxq2(@Param("map") HashMap<String,String> map);

    IPage<BusiTaskIm> getAllChukuYwc(Page<BusiTaskIm> page,@Param("map") HashMap<String,String> map);

    List<BusiTaskIm> getImNoLiHuo(@Param("imNo") String imNo);
    List<BusiTaskIm> getImNoLiHuo2(@Param("imNo") String imNo);

    List<BusiTaskIm> getImNoLiHuo3(@Param("imNo") String imNo);

    List<BusiTaskIm> getImNoLiHuo4(@Param("imNo") String imNo);

    IPage<BusiTaskIm> getTaskOccupation(Page<BusiTaskIm> page,@Param("map") HashMap<String,String> map);


    @Override
    List<BusiTaskIm> selectList(@Param("ew") Wrapper queryWrapper);



    int checkBinGroup(@Param("linkNo")String linkNo,@Param("stackNo") String stackNo,@Param("binGroup") String binGroup);

    BusiTaskIm getByLineItemNo(@Param("linkNo") String linkNo);
}
