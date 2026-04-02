package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiCarSeq;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiIm;

import java.util.List;
import java.util.Map;

/**
 * @Description: 车辆排队表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiCarSeqService extends IService<BusiCarSeq> {

    void generateCarSeq(BusiIm busiIm);

    void deleteByImNo(String imNo);

    BusiCarSeq getByImNo(String imNo);

    List<Map> getBusiCarSeqInfoByStatus(String carStatus);

    List<Map> getBusiImInfo();

    List<Map> getWhtotalinfo();

    List<Map> getUnShangjiaInfo(String tasktype);

    List<Map> getSupUseInfo();

    List<Map> getImBaoCheck();

    List<Map> getImSongCheck();

    List<Map> getImUnCheck();

    Map<String, String> getStatusTotal();
}
