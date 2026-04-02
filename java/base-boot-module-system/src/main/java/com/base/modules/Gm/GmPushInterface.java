package com.base.modules.Gm;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantBDT;
import com.base.common.util.RedisUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysPermissionService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.util.WmsBuisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.base.common.constant.CommonConstantBDT.*;

/**
 * @Description: GM推送接口
 * @Author: base-boot
 * @Date: 2022-10-21
 * @Version: V2.0
 */
@Service
@Slf4j
public class GmPushInterface {
    @Autowired
    private ISysPermissionService sysPermissionService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private IBusiImService busiImService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private WmsBuisUtil wmsBuisUtil;

    @Autowired
    private IBusiScanLogService busiScanLogService;


    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;

    ExecutorService executor = Executors.newFixedThreadPool(100);

    public void createPostJson(String pathUrl, JSONObject data) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                String dataStr = data.toString();
                String textByCode = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.IP);
                String token = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.TOKEN);
                String result = HttpUtil.createPost(textByCode + pathUrl).body(dataStr).header("Authorization", token).execute().body();
                wmsBuisUtil.savelog("wms2oms", pathUrl, dataStr, result);
            }
        });

    }


    /**
     * 库存推送
     *
     * @return
     */
    @Transactional
    public JSONObject pashStockWvList(BusiStock busiStock) {


        Map mapdata = new LinkedHashMap();
        Map map2 = new LinkedHashMap();
        //查询仓库
        LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfWh::getWarehouseCode, busiStock.getWarehouseCode());
        ConfWh confWh = confWhService.getOne(qw);
        //查询物料
        LambdaQueryWrapper<BaseGoods> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BaseGoods::getMaterialCode, busiStock.getMaterialCode());
        BaseGoods baseGoods = baseGoodsService.getOne(qw2);
        //库存类型
        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, "stack_type");
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            list = sysDictItemService.list(query2);
        }
        //库存分组
        List<SysDictItem> listfz = new ArrayList<>();
        LambdaQueryWrapper<SysDict> queryfz = new LambdaQueryWrapper<>();
        queryfz.eq(SysDict::getDictCode, "im_Goods_Type");
        SysDict sysDictfz = sysDictService.getOne(queryfz, false);
        if (sysDictfz != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDictfz.getId());
            listfz = sysDictItemService.list(query2);
        }
        //库存类型
        for (SysDictItem sysDictItem : list) {
            if (sysDictItem.getItemValue().equals(busiStock.getStorageType())) {
                //库存类型
                map2.put("type", sysDictItem.getItemText());
                break;
            }
        }
        //库存分组
        for (SysDictItem sysDictItem : listfz) {
            if (sysDictItem.getItemValue().equals(busiStock.getUseType())) {
                //物料组
                map2.put("stockGroup", sysDictItem.getItemText());
                break;
            }
        }
        //查询入库单
        LambdaQueryWrapper<BusiIm> busiImqw = new LambdaQueryWrapper<>();
        busiImqw.eq(BusiIm::getImNo, busiStock.getImNo());
        BusiIm busiIm = busiImService.getOne(busiImqw, false);
        if (busiIm != null) {
            //oms订单单号
            map2.put("orderCode", busiIm.getOmsOrderid());
            //订单类型
            map2.put("orderType", busiIm.getTypeoforder());
        } else {
            //oms订单单号
            map2.put("orderCode", "");
        }
        LambdaQueryWrapper<BusiOm> busiomqw = new LambdaQueryWrapper<>();
        busiomqw.eq(BusiOm::getOmNo, busiStock.getImNo());
        BusiOm busiOm = busiOmService.getOne(busiomqw, false);
        if (busiOm != null) {
            //订单类型
            map2.put("orderType", busiOm.getTypeoforder());
        }
        //可用数量
        map2.put("availableQuantity", busiStock.getUseableNum());
        //库存数量
        map2.put("quantity", busiStock.getStockNum());
        //创建时间
        map2.put("createDate", new Date());
        //创建人
        map2.put("createMan", busiStock.getCreateBy());
        //客户编码
        map2.put("customerCode", busiStock.getSupplierCode());
        //客户名
        map2.put("customerName", busiStock.getSupplierName());
        //操作类型
        map2.put("dataType", 0);
        //货品编码
        map2.put("goodsCode", busiStock.getMaterialCode());
        //货品名
        map2.put("materialName", busiStock.getMaterialName());
        //货品id
        map2.put("goodsId", busiStock.getMaterialCode());
        //托盘码
        map2.put("palletCode", busiStock.getStackNo());
        //生产批次
        map2.put("productionBatch", busiStock.getProduceBatchNo());
        //失效期
        map2.put("goodsValidity", busiStock.getImBatchNo());
        //仓库编码
        map2.put("siteCode", busiStock.getWarehouseCode());
        //仓库名
        map2.put("siteName", confWh.getWhName());
        //库位编码
        map2.put("stockCode", busiStock.getStorageCode());
        //流水号
        map2.put("reqNo", String.valueOf(System.currentTimeMillis()));
        //物料组
        map2.put("stockGroupCode", busiStock.getUseType());
        //库存类型
        map2.put("typeCode", busiStock.getStorageType());
        //库存标记编号
        map2.put("stockNo", busiStock.getUniqueNo());
        //库存类型
        map2.put("storageTypeCode", busiStock.getStorTypeNo());
        //库存类型名称
        map2.put("storageTypeName", busiStock.getStorTypeName());
        //单位
        map2.put("unit", busiStock.getUnit());
        mapdata.put("data", map2);
        mapdata.put("reqId", "");
        mapdata.put("sign", "");
        JSONObject json = new JSONObject(mapdata);
        createPostJson(ACCEPTGOODSQUANTITYINFO_URL, json);
        return JSONObject.parseObject(COMMONRES);
    }


    public void pushOrderStatusOrWeight(String taskNo) {
        // TODO: 2023/5/30  货转完成调用

        //主表数据
        Map mapdata = new LinkedHashMap();
        //主表数据
        Map map1 = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();

        //派送单打包信息回传
        LambdaQueryWrapper<BusiTaskYiku> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiTaskYiku::getTaskNo, taskNo);
        qw2.groupBy(BusiTaskYiku::getTaskNo);
        List<BusiTaskYiku> list1 = busiTaskYikuService.list(qw2);
        //袋号
        map1.put("orderCode", taskNo);
        for (BusiTaskYiku busiTaskIm : list1) {
            Map map2 = new LinkedHashMap();
            //oms单号
            map2.put("orderItem", busiTaskIm.getAttr5());
            try {
                LambdaQueryWrapper<BusiScanLog> busiScanLog2 = new LambdaQueryWrapper<>();
                busiScanLog2.eq(BusiScanLog::getMacId, busiTaskIm.getAttr5());
                BusiScanLog busiScanLog = busiScanLogService.getOne(busiScanLog2, false);
                map2.put("weight", busiScanLog.getOperResult());
                //重量
            } catch (Exception e) {
                e.printStackTrace();
            }
            mapList.add(map2);
        }
        map1.put("details", mapList);

        mapdata.put("data", map1);
        JSONObject json = new JSONObject(mapdata);
        createPostJson(SYNCORDERDISP_URL, json);


    }

}
