package com.base.modules.lwwms.push.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.api.vo.Result;
import com.base.common.util.lwutil.*;
import com.base.modules.lwwms.push.entity.LwPushItem;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskYikuHis;

import java.util.List;

/**
 * @Description: 数据推送表
 * @Author: base-boot
 * @Date:   2023-05-24
 * @Version: V1.0
 */
public interface ILwPushItemService extends IService<LwPushItem> {

    RetDataBO callSapMIGO(JSONObject jsonObject, String uuid, String userName);

    RetDataBO callSapStandard(MMI015Req body, String uuid, String userName);

    RetDataBO callTransfer(ReqMMI013Body body, String uuid, String userName);

    String callSrmArrival(List<ReqSrmHeadBO> srmHeadBOList);

    String callSrmArrivalZhiJian(List<ReqSrmZhiJianBO> srmHZhiJianBOList);
    /**
     * 推送移库信息到SAP(所有未成功推送的记录)
     */
    void postDataYKByAll(String userName);

    /**
     * 推送移库信息到SAP
     * @param his
     */
    void postDataYKByOne(BusiTaskYikuHis his, String userName);
    void postData261or262ByOne(BusiTaskYikuHis his, String userName);

    /**
     * 推送冻结解冻信息到SAP(所有未成功推送的记录)
     */
    void postDataDJJDByAll(String userName);

    /**
     * 推送冻结解冻信息到SAP
     * @param sflist
     * @param ruleNo
     */
    void postDataDJJD(List<BusiStockFreeze> sflist, String ruleNo, String userName);

    /**
     * 推送历史任务信息到SAP
     */
    void postDataTaskImHisByAll(String userName);
    Result<?> postDataToSap(String linkNo, String ruleNo, String id, String userName);
    void zk(String linkNo, String ruleNo, String id, String userName);
    void vl02n(String linkNo, String ruleNo, String chongxiao, String userName);


    /**
     * 推送库存信息到SGMV
     */

    void  sgmvStock(String appid);


    /**
     * 推送库存收发信息到SGMV
     */

    void  sgmvStocksf(String appid);

    Result<?> postDataTosxSap(String linkNo, String opType, String attr2, String userName, String stockNo);
    Result<?> postfaliaoSxSap(String linkno, String opType, String attr2, String userName, String stockNo, List<BusiTaskIm> busiTaskIm);

    Result<?> postlingyongSxSap(String linkno, String opType, String attr2, String userName, String stockNo, List<BusiTaskIm> busiTaskIm);

    Result<?> postDataTosxSapFAshouhuo(String linkNo, String opType, String attr2, String userName, String stockNo, List<BusiImBox> busiimbox);
}
