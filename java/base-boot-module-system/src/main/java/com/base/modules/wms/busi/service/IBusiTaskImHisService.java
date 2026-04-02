package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.vo.ShujuReportVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description: 历史任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskImHisService extends IService<BusiTaskImHis> {

    String saveTaskImHis(BusiTaskIm taskIm, BigDecimal storNum);
    String saveTaskImHis(BusiTaskIm taskIm);
    String saveTaskImHisLw(BusiTaskIm taskIm,BigDecimal completeNum);
    Map<String,String> getPrintMap(String hisId);
    Map<String,String> getPrintMap(BusiTaskIm taskIm);
    Map<String,String> getPrintMap(String hisId,String isPrint);
    BigDecimal countCompleteNumByTaskNo(String taskNo, String linkLineItemNo);

    void deleteByImNo(String imNo);

    //数据报表
    Page<ShujuReportVo> shujureport(Page<ShujuReportVo> page, Map<String, Object> params, String auth);

    IPage<ShujuReportVo> zuoyeguochenglist(Page<ShujuReportVo> page, Map<String, Object> params,String auth);

    IPage<ShujuReportVo> shujuzongbiaolist(Page<ShujuReportVo> page, Map<String, Object> params,String auth);

    List<BusiTaskImHis> getTaskImHisByDPP(String warehouseCode,String storTypeNo);

    IPage<ShujuReportVo> shujuzongbiaolistDesc(Page<ShujuReportVo> page, Map<String, Object> params);

    IPage<BusiTaskImHis> getListJoinIm(Page<BusiTaskImHis> page, BusiTaskImHis busiTaskImHis);

    IPage<BusiTaskImHis> getListJoinOm(Page<BusiTaskImHis> page, BusiTaskImHis busiTaskImHis);


    IPage<ShujuReportVo> shujuzongbiaolist2(Page<ShujuReportVo> page, Map<String, Object> params, String auth);

    Page<BusiTaskImHis> pageNolock(Page<BusiTaskImHis> page, QueryWrapper<BusiTaskImHis> wrapper);

    List<BusiTaskImHis> listNolock(QueryWrapper<BusiTaskImHis> queryWrapper);
}
