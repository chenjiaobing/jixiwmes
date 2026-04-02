package com.base.modules.wms.busi.entity;


import com.base.modules.wms.base.entity.BaseGoods;
import lombok.Data;

import java.util.List;

/**
 * @Description: 状态实体
 * @Author: base-boot
 * @Date：2022/10/24 20:59
 * @Version: V1.0
 */
@Data
public class BdtState {
    private  String opDate;//操作时间
    private  String opManCode;//操作人编码
    private  String opManName;//操作人名称
    private  String opType;//操作类型：0-订单状态，1-订单操作
    private  String orderCode;//订单编号
    private  String orderStatus;//订单状态，具体值需要根据业务来定
    private  String orderType;//订单大类：0-TO_C订单，1-TO_B订单
    private  String dataFrom;//操作来源
    private  String opSiteCode;//操作网点|仓库编码
    private  String opSiteName;//操作网点|仓库名称
    private  String orderStatusCn;//订单状态中文描述
    private  String orderStatusEn;//订单状态英文描述
    private  String remark;//操作备注
    private  String materialName; //物料名称
    private  String goodsSku; //物料sku
    private  String quantity; //物料数量
    private  String remarks; //备注
    private  String types; //类型判断
    private  String imgUrl; //图片地址
    private  String videoUrl; //图片地址
    private  String reqNo; //流水号
    private  String imNO; //单号
    private  String inoutType; //单号
    private  String tallyWay; //理货类型
    private  String tallyWayQf; //区分异常理货还是正常理货
    private  String weight; //重量


    //物料集合
    private List<BaseGoods> baseGoods;






}
