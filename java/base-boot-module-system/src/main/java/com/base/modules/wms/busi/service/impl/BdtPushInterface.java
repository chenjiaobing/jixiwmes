package com.base.modules.wms.busi.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantBDT;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.entity.SysPermission;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysPermissionService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.bms.entity.BmsCostDetail;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.print.entity.PrintServer;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.service.IPrintServerService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.WmsBuisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.base.common.constant.CommonConstant2022.*;
import static com.base.common.constant.CommonConstantBDT.*;

/**
 * @Description: bdt推送接口
 * @Author: base-boot
 * @Date: 2022-10-21
 * @Version: V2.0
 */
@Service
@Slf4j
public class BdtPushInterface {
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
    private IPrintServerService printServerService;

    @Autowired
    private IPrintTempService printTempService;

    @Autowired
    private IBusiScanLogService iBusiScanLogService;

    @Autowired
    private IBusiDayPlanService iBusiDayPlanService;

    @Autowired
    private IBaseGoodsService iBaseGoodsService;

    @Autowired
    private IBaseGoodsSupplyService iBaseGoodsSupplyService;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IBusiScanLogService busiScanLogService;


    @Autowired
    private IBusiDayPlanService dayPlanService;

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

    //新增菜单推送新增接口
    @Transactional
    public JSONObject addbdtpushpermission(SysPermission sysPermission) {
        if ("2".equals(sysPermission.getMenuType())) {//按钮不单独推送
            return null;
        }
        //主表数据
        Map mapdata = new LinkedHashMap();
        //主表数据
        Map map1 = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        //查询数据是否存在
        LambdaQueryWrapper<SysPermission> qw = new LambdaQueryWrapper<>();
        qw.eq(SysPermission::getId, sysPermission.getId());
        SysPermission serviceOne = sysPermissionService.getOne(qw);
        if (serviceOne != null) {
            map1.put("dataType", 0);
            map1.put("id", sysPermission.getId());
            map1.put("menuLevel", sysPermission.getMenuType());
            map1.put("menuPath", sysPermission.getUrl());
            map1.put("menuSequence", sysPermission.getSortNo());
            map1.put("menuCode", sysPermission.getId());
            boolean hidden = sysPermission.isHidden();
            if (hidden) {
                map1.put("menuStatus", 0);
            } else {
                map1.put("menuStatus", 1);
            }
            if (StringUtils.isNotEmpty(sysPermission.getParentId())) {
                map1.put("parentMenuCode", sysPermission.getParentId());
                //map1.put("parentMenuId",sysPermission.getParentId());
            } else {
                map1.put("parentMenuCode", "");
                //map1.put("parentMenuId",sysPermission.getId());
            }
            map1.put("menuName", sysPermission.getName());
            LambdaQueryWrapper<SysPermission> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(SysPermission::getParentId, sysPermission.getParentId());
            qw2.eq(SysPermission::getId, sysPermission.getId());
            qw2.eq(SysPermission::getMenuType, "2");
            List<SysPermission> list = sysPermissionService.list(qw2);
            for (SysPermission permission : list) {
                //按钮菜单
                Map map2 = new LinkedHashMap();
                map2.put("buttonCode", permission.getId());
                map2.put("buttonName", permission.getName());
                map2.put("menuId", permission.getId());
                map2.put("remark", "");
                map2.put("seq", sysPermission.getSortNo());
                mapList.add(map2);
            }
            map1.put("buttons", mapList);
            mapdata.put("data", map1);
        }


        JSONObject json = new JSONObject(mapdata);
        createPostJson(PERMISSION_URL, json);
        return JSONObject.parseObject(COMMONRES);
    }

    //推送状态到第三方接口
    public JSONObject pashlihuo(BdtState bdtState) {
        //主表数据
        Map mapdata = new LinkedHashMap();
        //主表数据
        Map map1 = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        JSONObject object = new JSONObject();
        String pathUrl = "";
        if (TASK_TYPE_LIHUO.equals(bdtState.getTypes())) {
            pathUrl = ACCEPTORDERLHRESULT_URL;
            map1.put("orderCode", bdtState.getOrderCode());
            map1.put("opDate", DateUtils.getDate());
            List<BaseGoods> baseGoods = bdtState.getBaseGoods();
            for (BaseGoods baseGood : baseGoods) {
                Map map2 = new LinkedHashMap();
                map2.put("materialName", baseGood.getMaterialName());
                map2.put("goodsSku", baseGood.getMaterialCode());
                map2.put("quantity", baseGood.getQuantity());
                map2.put("quantityGood", baseGood.getQuantityGood());
                map2.put("quantityDefective", baseGood.getQuantityDefective());
                map2.put("imgUrl", baseGood.getImgUrl());
                map2.put("videoUrl", baseGood.getVideoUrl());
                map2.put("remark", "");
                mapList.add(map2);
            }
            map1.put("details", mapList);
            if (StringUtils.isNotEmpty(bdtState.getImgUrl())) {
                map1.put("imgUrl", bdtState.getImgUrl());
            }
            if (StringUtils.isNotEmpty(bdtState.getVideoUrl())) {
                map1.put("VideoUrl", bdtState.getVideoUrl());
            }
            if (StringUtils.isNotEmpty(bdtState.getQuantity())) {
                map1.put("quantity", bdtState.getQuantity());
            }
            if (StringUtils.isNotEmpty(bdtState.getRemark())) {
                map1.put("remark", bdtState.getRemark());
            }
            //map1.put("videoUrl","");
            map1.put("remarks", "");
            map1.put("orderType", bdtState.getOrderType());
            map1.put("opManCode", bdtState.getOpManCode());
            map1.put("opManName", bdtState.getOpManName());
            map1.put("reqNo", bdtState.getReqNo());
            map1.put("tallyWay", bdtState.getTallyWay());
            mapdata.put("data", map1);

        } else if (StringUtils.isNotEmpty(bdtState.getTypes()) || !TASK_TYPE_LIHUO.equals(bdtState.getTypes())) {
            pathUrl = ACCEPTORDERSTATUS_URL;
            map1.put("opDate", bdtState.getOpDate());
            map1.put("opManCode", bdtState.getOpManCode());
            map1.put("opManName", bdtState.getOpManName());
            map1.put("opType", bdtState.getOpType());
            map1.put("orderCode", bdtState.getOrderCode());
            map1.put("orderStatus", bdtState.getOrderStatus());
            map1.put("dataFrom", bdtState.getDataFrom());
            map1.put("opSiteCode", bdtState.getOpSiteCode());
            map1.put("opSiteName", bdtState.getOpSiteName());
            map1.put("orderStatusCn", bdtState.getOrderStatusCn());
            map1.put("orderStatusEn", bdtState.getOrderStatusEn());
            map1.put("OrderType", bdtState.getOrderType());
            map1.put("inoutType", bdtState.getInoutType());
            map1.put("weight", bdtState.getWeight());
            map1.put("remark", bdtState.getRemark());
            if (StringUtils.isNotEmpty(bdtState.getImgUrl())) {
                map1.put("imgUrl", bdtState.getImgUrl());
            } else {
                map1.put("imgUrl", "");
            }
            if (StringUtils.isNotEmpty(bdtState.getVideoUrl())) {
                map1.put("videoUrl", bdtState.getVideoUrl());
            } else {
                map1.put("videoUrl", "");
            }
            mapdata.put("data", map1);

        }
        //获取redis中的token
        JSONObject json = new JSONObject(mapdata);
        createPostJson(pathUrl, json);
        if (StringUtils.isNotEmpty(bdtState.getImNO())) {
            redisUtil.del(bdtState.getImNO());
        }
        return JSONObject.parseObject(COMMONRES);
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


    //推送异常上报到第三方接口
    public JSONObject acceptOrderExcetion(BusiUnnormal busiUnnormal) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //图片和视频
        String[] split = busiUnnormal.getAttr3().split(",");
        //查询
        //主表数据
        Map mapdata = new LinkedHashMap();
        //主表数据
        Map map1 = new LinkedHashMap();
        //uuid
        UUID uuid = UUID.randomUUID();
        // 异常类型编码
        map1.put("excetionCode", uuid.toString().replaceAll("\\-", ""));
        //异常类型描述
        map1.put("excetionName", busiUnnormal.getUnnarmalDesc());
        //订单号
        //查询入库单
        LambdaQueryWrapper<BusiIm> busiImqw = new LambdaQueryWrapper<>();
        busiImqw.eq(BusiIm::getImNo, busiUnnormal.getUnnarmalNo());
        BusiIm busiIm = busiImService.getOne(busiImqw, false);
        if (busiIm != null) {
            //oms订单单号
            map1.put("orderCode", busiIm.getOmsOrderid());
            //订单类型
            map1.put("type", busiIm.getTypeoforder());
        } else {
            //oms订单单号
            map1.put("orderCode", "");
        }
        LambdaQueryWrapper<BusiOm> busiomqw = new LambdaQueryWrapper<>();
        busiomqw.eq(BusiOm::getOmNo, busiUnnormal.getUnnarmalNo());
        BusiOm busiOm = busiOmService.getOne(busiomqw, false);
        if (busiOm != null) {
            //订单类型
            map1.put("type", busiOm.getTypeoforder());
            //oms订单单号
            map1.put("orderCode", busiOm.getOmsOrderid());
        }
        //问题描述
        map1.put("reason", busiUnnormal.getUnnarmalDesc());
        //流水号
        map1.put("reqNo", String.valueOf(System.currentTimeMillis()));
        if (loginUser != null) {
            //登录人名称
            map1.put("createMan", loginUser.getUsername());
            //登录人编码
            map1.put("createManCode", loginUser.getId());
        } else {
            //登录人名称
            map1.put("createMan", "");
            //登录人编码
            map1.put("createManCode", "");
        }
        //类型
        map1.put("data", loginUser.getId());
        //数据类型
        map1.put("dataType", 0);
        //图片路径
        String url = "";
        //视频路径
        String video = "";
        for (String s : split) {
            String reg = ".+(.JPEG|.jpeg|.JPG|.jpg|.GIF|.gif|.BMP|.bmp|.PNG|.png)$";
            Pattern pattern = Pattern.compile(reg);
            Matcher matcher = pattern.matcher(s);
            if (matcher.find()) {
                url += s + ",";
            } else {
                video += s + ",";
            }
        }
        //图片地址
        if (StringUtils.isNotEmpty(url)) {
            map1.put("imgUrl", url.substring(0, url.length() - 1));
        }
        //视频路径
        if (StringUtils.isNotEmpty(video)) {
            map1.put("videoUrl", url.substring(0, url.length() - 1));
        }
        mapdata.put("data", map1);

        JSONObject json = new JSONObject(mapdata);

        createPostJson(ACCEPTORDEREXCETION_URL, json);
        return JSONObject.parseObject(COMMONRES);
    }


    //账单推送
    public JSONObject pushFicoDetail(BmsCostDetail bmsCostDetail) {

        //接口结构
        Map mapdata = new LinkedHashMap();
        //数据
        Map map1 = new LinkedHashMap();
        //查询仓库
        if (StringUtil.isNotEmpty(bmsCostDetail.getWarehouseCode())) {
            LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
            qw.eq(ConfWh::getWarehouseCode, bmsCostDetail.getWarehouseCode());
            ConfWh confWh = confWhService.getOne(qw);
            if (confWh != null) {
                //操作仓库
                map1.put("balanceSite", confWh.getWhName());
                //操作仓库编码
                map1.put("balanceSiteCode", confWh.getWarehouseCode());
                //操作仓库
                map1.put("siteCode", confWh.getWarehouseCode());
                //操作仓库编码
                map1.put("siteName", confWh.getWhName());
            }
        }
        //结算金额
        map1.put("amt", bmsCostDetail.getCostCoBhsj());
        //含税价格
        map1.put("amtWithTax", bmsCostDetail.getCostCoYhsj());
        //操作人编码
        map1.put("balanceManCode", bmsCostDetail.getCreateBy());
        //操作人
        if (StringUtil.isNotEmpty(bmsCostDetail.getCreateBy())) {
            LoginUser userByName = sysBaseAPI.getUserByName(bmsCostDetail.getCreateBy());
            if (userByName != null) {
                map1.put("balanceMan", userByName.getRealname());
            }
        }
        //结算流水号
        map1.put("balanceNo", bmsCostDetail.getId());

        //结算类型
        map1.put("balanceType", bmsCostDetail.getCostNo());
        //结算类型名称
        map1.put("balanceTypeName", bmsCostDetail.getCostName());
        //客户编码
        map1.put("customerCode", bmsCostDetail.getCostObjNo());
        //客户名称
        map1.put("customerName", bmsCostDetail.getCostObjName());
        //结算时间
        map1.put("balanceDate", bmsCostDetail.getCreateTime());
        //订单号
        map1.put("orderCode", bmsCostDetail.getImNo());
        //订单类型
        map1.put("orderType", bmsCostDetail.getAttr1());
        //货币
        map1.put("currency", bmsCostDetail.getCostHb());
        //操作类型
        map1.put("dataType", bmsCostDetail.getAttr2());
        //备注
        map1.put("remark", "");
        //操作节点
        map1.put("source", "");
        mapdata.put("data", map1);
        JSONObject json = new JSONObject(mapdata);
        createPostJson(ACCEPTBALANCEDETAIL_URL, json);
        return JSONObject.parseObject(COMMONRES);
    }


    //理货打印托码
    public void labelPrinting(String taskNo, String num, String dyType, String stackNo) {
        synchronized (this) {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getTaskNo, taskNo);
            BusiTaskIm busiTaskIm = busiTaskImService.getOne(qw);
            //根据打印类型查询服务器ip
            LambdaQueryWrapper<PrintServer> qwp = new LambdaQueryWrapper<>();
            qwp.eq(PrintServer::getTempNo, dyType);
            PrintServer printServer = printServerService.getOne(qwp, false);
            //查询模板地址
            LambdaQueryWrapper<PrintTemp> qwpt = new LambdaQueryWrapper<>();
            qwpt.eq(PrintTemp::getTempNo, dyType);
            PrintTemp printTemp = printTempService.getOne(qwpt, false);
            //地址
            String pritIp = printServer.getPrtintUrl();
            //打印服务地址
            String dyfwdz = "http://" + pritIp.substring(0, pritIp.indexOf(":")) + ":8082/";
            //模板地址
            String softlinks = "D:/opt/upFiles/" + printTemp.getTempAtta();
            int ix = printServer.getPrintCopy();
            for (int i = 0; i < ix; i++) {
                Map map1 = new LinkedHashMap();
                //类型
                map1.put("type", dyType);
                //打印模板地址
                map1.put("data01", softlinks);
                Map map2 = new LinkedHashMap();
                List<Map> mapList = new ArrayList<>();
                //任务单号
                map2.put("data01", busiTaskIm.getTaskNo());
                //客户名称
                map2.put("data02", busiTaskIm.getSupplierCode());
                //物料编码
                map2.put("data03", busiTaskIm.getMaterialCode());
                //物料名称
                map2.put("data04", busiTaskIm.getMaterialName());
                //数量
                map2.put("data05", num);
                //时间
                map2.put("data06", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                //托盘号
                map2.put("data07", stackNo);
                mapList.add(map2);
                map1.put("printitem", mapList);
                JSONObject jsonObj = new JSONObject(map1);
                String Json = jsonObj.toString();
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
//                String post = HttpUtil.post(dyfwdz + "util/uwms/client/print/lihuo/admin", Json);
//                wmsBuisUtil.savelog("wmsout", "打印" + Json, post);

//                System.out.println(post + "打印结果");
            }
        }
    }


    public JSONObject acceptOrderBoardInfo(List<BusiTaskIm> busiTaskIms) {

        //主表数据
        Map mapdata = new LinkedHashMap();
        //转为数组形式的集合
        List<Map> mapList = new ArrayList<>();
        if (!CollectionUtil.isEmpty(busiTaskIms)) {
            //查出多条任务进行循环添加map集合中返回
            int i = 0;
            for (BusiTaskIm taskIm : busiTaskIms) {
                //主表数据
                Map map1 = new LinkedHashMap();
                //查询扫描日志表找到扫描重量单个字段数据
                LambdaQueryWrapper<BusiScanLog> qw2 = new LambdaQueryWrapper();
                qw2.eq(BusiScanLog::getScanType, DEVICE_TYPE_DEVICE_WEIGHT);
                qw2.eq(BusiScanLog::getMacId, taskIm.getExpressNo());
                List<BusiScanLog> busiScanLogs = iBusiScanLogService.selectList(qw2);
                //备注
                map1.put("remark", taskIm.getRemark());
                //序号
                map1.put("seq", i + 1);
                //托盘号
                map1.put("wmsBoardNo", taskIm.getStackNo());
                //重量
                if (CollectionUtil.isNotEmpty(busiScanLogs)) {
                    map1.put("wmsWeight", busiScanLogs.get(0).getOperResult());
                } else {
                    map1.put("wmsWeight", "999999");
                }
                //转为数组方式集合
                mapList.add(map1);
                mapdata.put("details", mapList);
                //流水号
                mapdata.put("reqId", "");
                //签名
                mapdata.put("sign", "");
                //订单号
                mapdata.put("orderCode", taskIm.getOmsOrderid());
                //订单类型
                try {
                    LambdaQueryWrapper<BusiDayPlan> qw3 = new LambdaQueryWrapper<>();
                    qw3.eq(BusiDayPlan::getOmsOrderid, taskIm.getOmsOrderid());
                    BusiDayPlan busiDayPlan = iBusiDayPlanService.getOne(qw3, false);
                    mapdata.put("orderType", busiDayPlan.getTypeoforder());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                i++;
            }
        }
        JSONObject json = new JSONObject(mapdata);
        createPostJson(ACCEPTORDERBOARDINFO_URL, json);
        return JSONObject.parseObject(COMMONRES);

    }

    public JSONObject acceptCommodityModification(BaseGoods baseGoods, String goodsMaterial, String whNO) {
        LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseGoods::getMaterialCode, baseGoods.getMaterialCode()).eq(BaseGoods::getBarCode, baseGoods.getBarCode())
                .eq(BaseGoods::getWarehouseCode, baseGoods.getWarehouseCode());
        BaseGoods baseGoods1 = iBaseGoodsService.getOne(qw, false);
        LambdaQueryWrapper<BaseGoodsSupply> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BaseGoodsSupply::getMaterialCode, baseGoods1.getMaterialCode());
        BaseGoodsSupply baseGoodsSupply = iBaseGoodsSupplyService.getOne(qw2, false);
        //主表数据
        Map mapdata = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        //主表数据
        Map map1 = new LinkedHashMap();
        map1.put("blConfirm", 1);
        map1.put("confirmDate", "");
        map1.put("confirmRemark", baseGoods1.getRemark());
        map1.put("customerCode", baseGoodsSupply.getSupplyNo());
        map1.put("customerName", baseGoodsSupply.getSupplierName());
        map1.put("dataType", 1);
        map1.put("goodsCode", baseGoods1.getBarCode());
        map1.put("goodsId", baseGoods1.getMaterialCode());
        map1.put("siteCode", whNO);
        map1.put("siteName", baseGoodsSupply.getWarehouseCode());
        map1.put("wmsAttach", "");
        map1.put("wmsGoodsName", baseGoods1.getMaterialName());
        map1.put("wmsGoodsValue", baseGoods1.getGoodsProperty());
        map1.put("wmsHeight", baseGoods1.getHeighs());
        map1.put("wmsLength", baseGoods1.getLongs());
        map1.put("wmsWeight", baseGoods1.getGw());
        map1.put("wmsWidth", baseGoods1.getWidths());
        map1.put("wmsGoodsMaterial", goodsMaterial);
        mapdata.put("data", map1);
        mapdata.put("reqId", "");
        mapdata.put("sign", "");
        JSONObject json = new JSONObject(mapdata);
        createPostJson(ACCEPTCOMMODITYMODIFICATION, json);
        return JSONObject.parseObject(COMMONRES);
    }


    public void updateOrderStatus(List<String> linknolist, LoginUser loginUser,String operType) {
        try {
            HashSet set = new HashSet(linknolist);
            linknolist.clear();
            linknolist.addAll(set);
            for (String s : linknolist) {
                BusiIm busiIm = busiImService.lambdaQuery().eq(BusiIm::getImNo, s).one();
                BdtState bdtState = new BdtState();
                bdtState.setOpDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                if(loginUser!=null){
                    bdtState.setOpManCode(loginUser.getUsername());
                    bdtState.setOpManName(loginUser.getUsername());
                }
                bdtState.setOpType(String.valueOf(DATATYPE_ONE));
                bdtState.setOrderCode(busiIm.getOmsOrderid());
                bdtState.setOrderType(busiIm.getTypeoforder());
                bdtState.setInoutType("入库");
                bdtState.setDataFrom("上架");
                bdtState.setTypes(TASK_TYPE_SHANGJIA);
                //订单状态中文描述
                //订单状态英文
                if(TASK_TYPE_LIHUO.equals(operType)){
                    bdtState.setOrderStatusCn("已理货");
                    bdtState.setOrderStatus("已理货");
                    bdtState.setOrderStatusEn("yilihuo");
                }
                if(TASK_TYPE_SHANGJIA.equals(operType)){
                    bdtState.setOrderStatusCn("已上架");
                    bdtState.setOrderStatus("已上架");
                    bdtState.setOrderStatusEn("yishangjia");
                }
                JSONObject pashlihuo = pashlihuo(bdtState);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void updateOmOrderStatus(List<String> linknolist,
                                    String orderStatus,
                                    String  outType   ,
                                    String dataFrom,
                                    String types,
                                    String orderStatusCn,
                                    String orderStatusEn,
                                    LoginUser loginUser,
                                    String opType) {
        HashSet set = new HashSet(linknolist);
        linknolist.clear();
        linknolist.addAll(set);
        for (String s : linknolist) {
            try {
                LambdaQueryWrapper<BusiDayPlan> busiDayPlanqw = new LambdaQueryWrapper<>();
                busiDayPlanqw.eq(BusiDayPlan::getOmsOrderid, s);
//                busiDayPlanqw.groupBy(BusiDayPlan::getOmsOrderid);
                BusiDayPlan one = dayPlanService.list(busiDayPlanqw).get(0);
                 if(one != null){
                    //下架状态回传
                    BdtState bdtState = new BdtState();
                    bdtState.setOpDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                    if (loginUser != null) {
                        bdtState.setOpManCode(loginUser.getUsername());
                        bdtState.setOpManName(loginUser.getUsername());
                    }
                    bdtState.setOpType(opType);
                    bdtState.setOrderCode(one.getOmsOrderid());
                    bdtState.setOrderStatus(orderStatus);
                    bdtState.setOrderType(one.getTypeoforder());
                    bdtState.setInoutType(outType);
                    bdtState.setDataFrom(dataFrom);
                    bdtState.setTypes(types);
                    //流水号
                    bdtState.setReqNo(String.valueOf(System.currentTimeMillis()));
                    //订单状态中文描述
                    bdtState.setOrderStatusCn(orderStatusCn);
                    //订单状态英文
                    bdtState.setOrderStatusEn(orderStatusEn);
                    bdtState.setRemark("");

                    try{
                        if(dataFrom.equals("称重")||dataFrom.equals("装袋")){
                        LambdaQueryWrapper<BusiScanLog> busiScanLog2 = new LambdaQueryWrapper<>();
                        busiScanLog2.eq(BusiScanLog::getMacId, one.getExpressNo());
                        BusiScanLog busiScanLog = busiScanLogService.getOne(busiScanLog2, false);
                        bdtState.setWeight(busiScanLog.getOperResult());
                        }

                    }catch (Exception e){
                    }
                    pashlihuo(bdtState);
                 }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
   public void   pushzhuangdai(String StackNo){
       try{
           //主表数据
           Map mapdata = new LinkedHashMap();
           //主表数据
           Map map1 = new LinkedHashMap();
           List<Map> mapList = new ArrayList<>();
           //派送单打包信息回传
           LambdaQueryWrapper<BusiTaskIm> qw2 = new LambdaQueryWrapper<>();
           qw2.eq(BusiTaskIm::getStackNo,StackNo);
           qw2.groupBy(BusiTaskIm::getExpressNo);
           List<BusiTaskIm> list1 = busiTaskImService.list(qw2);

           BigDecimal sumweight = BigDecimal.ZERO;
           //袋号
           map1.put("bagNo",StackNo);
           for (BusiTaskIm busiTaskIm : list1) {
               Map map2 = new LinkedHashMap();
               //oms单号
               map2.put("orderCode",busiTaskIm.getOmsOrderid());
               //查询这个袋子和面单号任务
               LambdaQueryWrapper<BusiTaskIm> sumTasknum = new LambdaQueryWrapper<>();
               sumTasknum.eq(BusiTaskIm::getStackNo,StackNo);
               sumTasknum.eq(BusiTaskIm::getExpressNo,busiTaskIm.getExpressNo());
               List<BusiTaskIm> list2 = busiTaskImService.list(sumTasknum);
               //查询仓库
               LambdaQueryWrapper<ConfWh> confWhqw = new LambdaQueryWrapper<>();
               confWhqw.eq(ConfWh::getWarehouseCode,busiTaskIm.getWarehouseCode());
               ConfWh confWh = confWhService.getOne(confWhqw);
               //查询面单重量
               BigDecimal sum = BigDecimal.ZERO;
               for (BusiTaskIm taskIm : list2) {
                   sum = sum.add(taskIm.getTaskNum());
               }
               map2.put("orderCode",busiTaskIm.getOmsOrderid());
               map2.put("pieceNumber",sum);
               map2.put("sendSiteCode",busiTaskIm.getWarehouseCode());
               map2.put("sendSite",confWh.getWhName());
               map2.put("weight","0");
               try{
                   LambdaQueryWrapper<BusiScanLog> busiScanLog2 = new LambdaQueryWrapper<>();
                   busiScanLog2.eq(BusiScanLog::getMacId, busiTaskIm.getExpressNo());
                   BusiScanLog busiScanLog = busiScanLogService.getOne(busiScanLog2, false);
                   map2.put("weight",busiScanLog.getOperResult());
                   //重量
                   BigDecimal zl = new BigDecimal(busiScanLog.getOperResult());
                   sumweight = sumweight.add(zl);
               }catch (Exception e){
                   e.printStackTrace();
               }

               mapList.add(map2);
           }
           map1.put("pushDate",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
           map1.put("quantity",list1.size());
           map1.put("customerCode",list1.get(0).getSupplierCode());
           map1.put("weight",sumweight);
           map1.put("details",mapList);
           mapdata.put("data",map1);
           JSONObject json = new JSONObject(mapdata);
           createPostJson(SYNCORDERDISP_URL,json);
       }catch (Exception e){
           //打印堆栈信息
           e.printStackTrace();
           //打印错误日志
           log.error("装袋返回", e.getMessage());
       }


   }


    public JSONObject findTocPrintInfo(String orderCodeList) {
        //主表数据
        Map mapdata = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        //主表数据
        Map map1 = new LinkedHashMap();
        map1.put("qid", "FIND_BROKER_DATA_PRONT");
        map1.put("orderCode", orderCodeList);
        JSONObject json = new JSONObject(mapdata);
        String dataStr = json.toString();
        String textByCode = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.IP);
        String token = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.TOKEN);
        //String result = HttpUtil.createPost("http://inter.8dt.com" + FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();
        String result = HttpUtil.createPost(textByCode + FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();

        return JSONObject.parseObject(result);
    }

    public JSONObject findTocPrintInfoPdd(String orderCodeList) {
        //主表数据
        Map mapdata = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        //主表数据
        Map map1 = new LinkedHashMap();
        map1.put("qid", "FIND_BROKER_GOODS_DATA_PRONT");
        map1.put("orderCodeList", orderCodeList);
        String textByCode = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.IP);
        String token = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.TOKEN);
        //String result = HttpUtil.createPost("http://inter.8dt.com" + FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();
        String result = HttpUtil.createPost(textByCode + CommonConstantBDT.FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();
        return JSONObject.parseObject(result);
    }

    public JSONObject findTocPrintTemplate(String id) {
        //主表数据
        Map mapdata = new LinkedHashMap();
        List<Map> mapList = new ArrayList<>();
        //主表数据
        Map map1 = new LinkedHashMap();
        map1.put("qid", "FIND_SYS_ORDER_TEMPLATE");
        map1.put("id", id);
        String textByCode = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.IP);
        String token = sysDictService.getTextByCode(CommonConstantBDT.BDT_API_IP, CommonConstantBDT.TOKEN);
        //String result = HttpUtil.createPost("http://inter.8dt.com" + FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();
        String result = HttpUtil.createPost(textByCode + CommonConstantBDT.FINDALLBYCALLID).header("Authorization", token).form(map1).execute().body();
        return JSONObject.parseObject(result);
    }

}
