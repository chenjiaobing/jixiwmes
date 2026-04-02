package com.base.modules.jeeoms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.mapper.OmsSaleOrdersDetailMapper;
import com.base.modules.jeeoms.mapper.OmsSaleOrdersMapper;
import com.base.modules.jeeoms.service.IOmsBusiImInfoService;
import com.base.modules.jeeoms.service.IOmsBusiImService;
import com.base.modules.jeeoms.service.IOmsOrderDealService;
import com.base.modules.jeeoms.service.IOmsSaleOrdersService;
import com.base.modules.jeeoms.util.CreateOrderNum;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage2;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseSupplyVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.PropertyDescriptor;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YWC;

/**
 * @Description: oms_sale_orders
 * @Author: base-boot
 * @Date: 2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsSaleOrdersServiceImpl extends ServiceImpl<OmsSaleOrdersMapper, OmsSaleOrders> implements IOmsSaleOrdersService {

    @Autowired
    private OmsSaleOrdersMapper omsSaleOrdersMapper;
    @Autowired
    private OmsSaleOrdersDetailMapper omsSaleOrdersDetailMapper;
    @Autowired
    private IOmsOrderDealService omsOrderDealService;

    @Autowired
    private IOmsBusiImService omsBusiImService;
    @Autowired
    private IOmsBusiImInfoService omsBusiImInfoService;

    @Autowired
    private WmsFeign wmsFeign;

    @Override
    @Transactional
    public void saveMain(OmsSaleOrders omsSaleOrders, List<OmsSaleOrdersDetail> omsSaleOrdersDetailList) {

        //覆盖
        if (StringUtil.isNotEmpty(omsSaleOrders.getOrderprimarykey()) && StringUtil.isNotEmpty(omsSaleOrders.getOmsKeyOverwrites()) && omsSaleOrders.getOmsKeyOverwrites().equals("1")){
            String  invoke = "";
            String fieldName = "";
            Class aClass = omsSaleOrders.getClass();
            Field[] declaredFields = aClass.getDeclaredFields();
            for (Field declaredField : declaredFields) {
                if (declaredField.getName().equalsIgnoreCase(omsSaleOrders.getOrderprimarykey())){
                    fieldName = declaredField.getName();
                    String substring = fieldName.substring(0, 1);
                    String substring2 = fieldName.substring(1);
                    String s = substring.toUpperCase();
                    fieldName = s+substring2;
                    Method method = null;
                    try {
                        method = aClass.getMethod("get" + fieldName);
                        invoke = (String) method.invoke(omsSaleOrders);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
            //获取数据库字段格式
            String st = getSt(fieldName);
            QueryWrapper<OmsSaleOrders> wrapper = new QueryWrapper<>();
            if (StringUtil.isNotEmpty(invoke)){
                wrapper.eq(st,invoke);
            }
            List<OmsSaleOrders> list = list(wrapper);
            if (CollectionUtil.isNotEmpty(list)){
                for (OmsSaleOrders saleOrders : list) {
                    String omsOrderCode = saleOrders.getOmsOrderCode();
                    String ordersId = saleOrders.getId();
                    omsSaleOrdersDetailMapper.deleteByMainId(saleOrders.getOmsOrderCode());
                    BeanUtil.copyProperties(omsSaleOrders,saleOrders);
                    saleOrders.setOmsOrderCode(omsOrderCode);
                    omsSaleOrders.setOmsOrderStatus("待确认");
                    saleOrders.setId(ordersId);
                    omsSaleOrdersMapper.updateById(saleOrders);
                    if (omsSaleOrdersDetailList != null && omsSaleOrdersDetailList.size() > 0) {
                        for (OmsSaleOrdersDetail entity : omsSaleOrdersDetailList) {
                            //外键设置
                            entity.setOmsOrderCode(omsOrderCode);
                            omsSaleOrdersDetailMapper.insert(entity);
                        }
                    }
                }
            }else {
                String today = DateUtils.date2Str(new SimpleDateFormat("yyyy-MM-dd"));
                List<OmsSaleOrders> list2 = omsSaleOrdersMapper.listOrderNum(today);
                Integer max = 0;
                if (CollectionUtil.isNotEmpty(list2)) {
                    List<Integer> list1 = new ArrayList<>();
                    for (OmsSaleOrders noticeH : list2) {
                        String orderCode = noticeH.getOmsOrderCode();
                        String s = StringUtils.split(orderCode, "-")[1];
                        Integer integer = Convert.toInt(s);
                        list1.add(integer);
                    }
                    max = Collections.max(list1);
                }
                String orderNum = CreateOrderNum.createOrderNum(omsSaleOrders.getOmsOrderType(), max);
                omsSaleOrders.setOmsOrderCode(orderNum);
                omsSaleOrders.setOmsOrderStatus("待确认");
                omsSaleOrdersMapper.insert(omsSaleOrders);
                if (omsSaleOrdersDetailList != null && omsSaleOrdersDetailList.size() > 0) {
                    for (OmsSaleOrdersDetail entity : omsSaleOrdersDetailList) {
                        //外键设置
                        entity.setOmsOrderCode(omsSaleOrders.getOmsOrderCode());
                        omsSaleOrdersDetailMapper.insert(entity);
                    }
                }
            }
        }else {
            String today = DateUtils.date2Str(new SimpleDateFormat("yyyy-MM-dd"));
            List<OmsSaleOrders> list = omsSaleOrdersMapper.listOrderNum(today);
            Integer max = 0;
            if (CollectionUtil.isNotEmpty(list)) {
                List<Integer> list1 = new ArrayList<>();
                for (OmsSaleOrders noticeH : list) {
                    String orderCode = noticeH.getOmsOrderCode();
                    String s="";
                    //是否包含
                    if(orderCode.contains("-")){
                        s = StringUtils.split(orderCode, "-")[1];
                    }else{
                        s=orderCode;
                    }

                    Integer integer = Convert.toInt(s);
                    list1.add(integer);
                }
                max = Collections.max(list1);
            }
            String orderNum = CreateOrderNum.createOrderNum(omsSaleOrders.getOmsOrderType(), max);
            omsSaleOrders.setOmsOrderCode(orderNum);
            omsSaleOrders.setOmsOrderStatus("待确认");
            omsSaleOrdersMapper.insert(omsSaleOrders);
            if (omsSaleOrdersDetailList != null && omsSaleOrdersDetailList.size() > 0) {
                for (OmsSaleOrdersDetail entity : omsSaleOrdersDetailList) {
                    //外键设置
                    entity.setOmsOrderCode(omsSaleOrders.getOmsOrderCode());
                    omsSaleOrdersDetailMapper.insert(entity);
                }
            }
        }

    }

    @Override
    @Transactional
    public void updateMain(OmsSaleOrders omsSaleOrders, List<OmsSaleOrdersDetail> omsSaleOrdersDetailList) {
        omsSaleOrdersMapper.updateById(omsSaleOrders);

        //1.先删除子表数据
        omsSaleOrdersDetailMapper.deleteByMainId(omsSaleOrders.getOmsOrderCode());

        //2.子表数据重新插入
        if (omsSaleOrdersDetailList != null && omsSaleOrdersDetailList.size() > 0) {
            for (OmsSaleOrdersDetail entity : omsSaleOrdersDetailList) {
                //外键设置
                entity.setOmsOrderCode(omsSaleOrders.getOmsOrderCode());
                omsSaleOrdersDetailMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        OmsSaleOrders byId = omsSaleOrdersMapper.selectById(id);
        omsSaleOrdersDetailMapper.deleteByMainId(byId.getOmsOrderCode());
        omsSaleOrdersMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            OmsSaleOrders byId = omsSaleOrdersMapper.selectById(id.toString());
            omsSaleOrdersDetailMapper.deleteByMainId(byId.getOmsOrderCode());
            omsSaleOrdersMapper.deleteById(id);
        }
    }

    public String getSt(String field){
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < field.length(); i++) {
            if (Character.isUpperCase(field.charAt(i))) {
                sb.append("_");
                sb.append(field.charAt(i));
            } else {
                sb.append(field.charAt(i));
            }
        }
        String result = sb.toString();
        String substring = result.substring(1);
        String s = substring.toLowerCase();
        return s;
    }

    @Override
    @Transactional
    public Map<String,OmsOrderDealPage> orderNotNull(OmsOrderDealPage2 omsOrderDealPage2){
        System.out.println(omsOrderDealPage2);
        HashMap<String, OmsOrderDealPage> map = new HashMap<>();
        System.out.println("==="+map);
        Class<? extends OmsOrderDealPage2> aClass = omsOrderDealPage2.getClass();
        Field[] fields = aClass.getDeclaredFields();
        for (Field field : fields) {
            String name = field.getName();
            PropertyDescriptor pd = null;
            OmsOrderDealPage invoke =null;
            try {
                pd = new PropertyDescriptor(field.getName(), aClass);
                invoke = (OmsOrderDealPage) pd.getReadMethod().invoke(omsOrderDealPage2);
            } catch (Exception e) {
                e.printStackTrace();
            }
            OmsOrderDealPage s = invoke;
            if (s!=null){
                map.put(name,s);
            }
        }
        System.out.println(map+"++++++");
        return map;
    }



    @Override
    public void createOmsBusiIm(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList) {
        OmsBusiIm omsBusiIm = new OmsBusiIm();
        /**仓库编号*/
        omsBusiIm.setWarehouseCode(omsSaleOrders.getWarehouseCode());
        /**订单类型*/
        omsBusiIm.setOrderType("naru");
        /**货物来源*/
        omsBusiIm.setShPlace("gys");
        /**供应商编码*/
        omsBusiIm.setSupplierCode(omsSaleOrders.getOmsSuplyCode());
        //获取供应商
        Result<?> result = wmsFeign.listbaseSupply(omsSaleOrders.getOmsSuplyCode());
        if (result.getCode()==200){
            BaseSupplyVo baseSupplyVo = JSON.parseObject(result.getResult().toString(), BaseSupplyVo.class);
            if (baseSupplyVo!=null){
                /**供应商编码*/
                omsBusiIm.setSupplierCode(baseSupplyVo.getSupplyNo());
                /**供应商名称*/
                omsBusiIm.setSupplierName(baseSupplyVo.getSupplyZhName());
            }
        }
        List<OmsBusiImInfo> omsBusiImInfos = new ArrayList<>();
        for (OmsSaleOrdersDetail omsSaleOrdersDetail : omsSaleOrdersDetailList) {
            OmsBusiImInfo busiImInfo = new OmsBusiImInfo();
            /**物料件号*/
            busiImInfo.setMaterialCode(omsSaleOrdersDetail.getOmsGoodsCode());
            /**物料名称*/
            busiImInfo.setMaterialName(omsSaleOrdersDetail.getOmsGoodsName());
            /**计划数量*/
            busiImInfo.setPlanNum(NumberUtil.toBigDecimal(omsSaleOrdersDetail.getOmsBuyorderNumber()));
            /**物料单位*/
            busiImInfo.setUnit(omsSaleOrdersDetail.getOmsGoodsUnit());
            /**是否免检*/
            busiImInfo.setMianjianType(omsSaleOrdersDetail.getMianjianType());
            /**是否退货*/
            busiImInfo.setIsReturn(1);
            /**箱数*/
            busiImInfo.setBoxNum(omsSaleOrdersDetail.getBoxNum());
            omsBusiImInfos.add(busiImInfo);
        }
        omsBusiIm.setOmsOriginalorderNumber(omsSaleOrders.getOmsOrderCode());
        omsBusiIm.setOmsShipmentsStatus("待推送");
        omsBusiIm.setOmsOrderType("06");
        omsBusiIm.setOmsSuplyCode(omsSaleOrders.getOmsSuplyCode());
        omsBusiImService.saveMain(omsBusiIm, omsBusiImInfos);

        omsSaleOrders.setOmsRightStatus("I");
        omsSaleOrders.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
        this.updateById(omsSaleOrders);
    }


    @Override
    public void createOutReservation(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList) {
        OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
        BeanUtil.copyProperties(omsSaleOrders, omsOrderDeal);
        omsOrderDeal.setId("");
        omsOrderDeal.setOmsOrderCode("");
        omsOrderDeal.setOmsOriginalorderNumber(omsSaleOrders.getOmsOrderCode());
        List<OmsOrderDealDetail> omsOrderDealDetails = new ArrayList<>();
        for (OmsSaleOrdersDetail omsSaleOrdersDetail : omsSaleOrdersDetailList) {
            OmsOrderDealDetail dealDetail = new OmsOrderDealDetail();
            BeanUtil.copyProperties(omsSaleOrdersDetail, dealDetail);
            omsSaleOrdersDetail.setId("");
            omsSaleOrdersDetail.setOmsOrderCode("");
            omsOrderDealDetails.add(dealDetail);
        }
        omsOrderDeal.setOmsOriginalorderNumber(omsSaleOrders.getOmsOrderCode());
        omsOrderDeal.setOmsShipmentsStatus("待发货");
        omsOrderDeal.setOmsOrderType("04");
        omsOrderDealService.saveMain(omsOrderDeal, omsOrderDealDetails);
        omsSaleOrders.setOmsRightStatus("I");
        omsSaleOrders.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
        this.updateById(omsSaleOrders);
    }

    @Override
    public  List<String> checkObjFieldIsNull(Object obj, List<String> checkField){

        List<String> res = new ArrayList<>();
        //获取对象的类
        Class<?> aClass = obj.getClass();
        //获取对象的所有字段，包含public、private和proteced
        Field[] declaredFields = aClass.getDeclaredFields();
        //筛选出包含在要检查的list 并且 属性为null的字段
        Arrays.stream(declaredFields).forEach(field -> {
            //设置属性可访问
            field.setAccessible(true);
            try {
                if(checkField.contains(field.getName()) && field.get(obj) == null){
                    //获取字段名
                    res.add(field.getName());
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        });
        return res;
    }

}
