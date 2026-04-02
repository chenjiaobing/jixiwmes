package com.base.modules.wms.busi.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 历史任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiTaskImHisMapper extends BaseMapper<BusiTaskImHis> {

    BigDecimal countCompleteNumByTaskNo(@Param("taskNo") String taskNo,@Param("linkLineItemNo") String linkLineItemNo);

    void deleteByImNo(@Param("imNo") String imNo);

    //数据报表--纳入列表
    List<ShujuReportVo> ShujuNaruList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params, @Param("auth") String auth);

    List<ShujuReportVo> ShujuShangxianList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> zuoyeShouhuolist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    List<ShujuReportVo> zuoyeShangjialist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    List<ShujuReportVo> zuoyeFaliaolist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    IPage<ShujuReportVo> zuoyeFanbaolist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    Page<ShujuReportVo> zuoyeJipeilist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    Page<ShujuReportVo> zuoyeJihualist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> zuoyeJipeilist1(@Param("param") Map<String, Object> params);
    List<ShujuReportVo> zuoyeJipeilist2(@Param("param") Map<String, Object> params);

    List<ShujuReportVo> ShujuNaruZTList(@Param("param")  Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> ShujuNaruXQList(@Param("param") Map<String, Object> params);

    List<ShujuReportVo> ShujuPandianList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> ShujuPandianTZList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> ShujuSongjianList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    Page<ShujuReportVo> ShujuNixiangList(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<ShujuReportVo> shujuzongbiaolist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    List<BusiTaskImHis> getTaskImHisByDPP(@Param("warehouseCode") String warehouseCode,@Param("storTypeNo") String storTypeNo);

    List<ShujuReportVo> ShujuNaruListDesc(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params);

    IPage<BusiTaskImHis> getListJoinIm(Page<BusiTaskImHis> page, @Param("taskIm") BusiTaskImHis taskIm);

    IPage<BusiTaskImHis> getListJoinOm(Page<BusiTaskImHis> page, @Param("taskIm") BusiTaskImHis busiTaskImHis);

    Page<ShujuReportVo> zuoyeJihualist1(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    Page<ShujuReportVo> zuoyeJihualist2(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params, @Param("auth") String auth);

    Page<ShujuReportVo> stockhislist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params, @Param("auth") String auth);
    Page<ShujuReportVo> stockhislwlist(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params, @Param("auth") String auth);

    List<ShujuReportVo> shujuzongbiaolist2(Page<ShujuReportVo> page, @Param("param") Map<String, Object> params,@Param("auth") String auth);

    Page<BusiTaskImHis> pageNolock(Page<BusiTaskImHis> page, @Param("ew") QueryWrapper<BusiTaskImHis> wrapper);
    Page<BusiTaskImHis> pageNolockOracle(Page<BusiTaskImHis> page, @Param("ew") QueryWrapper<BusiTaskImHis> wrapper);

    List<BusiTaskImHis> listNolock(@Param("ew")QueryWrapper<BusiTaskImHis> ew);
}
