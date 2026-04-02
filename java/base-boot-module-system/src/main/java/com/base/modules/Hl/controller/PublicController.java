package com.base.modules.Hl.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.Hl.entity.VHlGoodsGroup;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.impl.BaseBinServiceImpl;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.IOmsOrderdownloadConfigDetailService;
import com.base.modules.wms.busi.service.IOmsOrderdownloadConfigService;
import com.base.modules.wms.busi.service.impl.BusiImInfoServiceImpl;
import com.base.modules.wms.busi.service.impl.BusiTaskImServiceImpl;
import com.base.modules.wms.busi.vo.BusiImPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.service.impl.ConfStorTypeServiceImpl;
import com.base.modules.wms.config.service.impl.ConfWhServiceImpl;
import com.base.modules.Hl.utils.EntityConverterUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

import static com.base.common.constant.CommonConstant2022.TASK_TALLYTYPE_WWC;
import static com.base.common.constant.CommonConstant2022.TASK_TYPE_SHANGJIA;

@Api(tags = "HL调用接口")
@RestController
@RequestMapping("/Hl/Hlcallinginterface")
@Slf4j
public class PublicController {

    @Autowired
    private ConfWhServiceImpl confWhService;

    @Autowired
    private BaseBinServiceImpl baseBinService;

    @Autowired
    private IOmsOrderdownloadConfigService omsOrderdownloadConfigService;

    @Autowired
    private IOmsOrderdownloadConfigDetailService omsOrderdownloadConfigDetailService;
    @Autowired
    private EntityConverterUtil entityconverterutil;

    @Autowired
    private ConfStorTypeServiceImpl confStorTypeService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private BusiImInfoServiceImpl busiImInfoService;

    @Autowired
    private BusiTaskImServiceImpl busiTaskImService;

    @Autowired
    private VBusiStockController busiStockController;

    @AutoLog(value = "到货审核收货")
    @ApiOperation(value = "到货审核收货", notes = "到货审核收货")
    @PostMapping(value = "/actNuRuAndNuRu")
    public Result<?> actNuRu(@RequestBody List<BusiImPage> list) {
        log.info("到货审核收货 ： " + JSON.toJSONString(list));
        //是否已到货审核0否，1是
        Integer isState = 0;
        if (CollectionUtil.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                BusiImPage busiImPage = list.get(i);
                if (busiImPage.getStatus().equals("已完成")) {
                    return Result.error("C013(01):%s该订单已确认到货",busiImPage.getImNo());
                }
                if (!busiImPage.getOrderType().equals("THRK") && !busiImPage.getOrderType().equals("DBRK") && !busiImPage.getOrderType().equals("SYRK")) {
                    return Result.error("C013(02):%s该订单不支持手动到货审核收货",busiImPage.getImNo());
                }
                if (StringUtils.isNotEmpty(busiImPage.getState()) && busiImPage.getState().equals("已到仓")) {
                    log.info(busiImPage.getImNo() + ":该单据已到仓未收货");
                    isState = 1;
                }
                if (isState == 0) {
                    //到货审核
                    Result<?> result = entityconverterutil.actNuRuResult(busiImPage.getImNo());
                    log.info("actNuRuAndNuRu -isState == 0- 收货 : " + JSON.toJSONString(result));
                    if (result.getCode() == 200) {
                        //收货
                        Result<?> naRuresult = entityconverterutil.nuRuResult(busiImPage.getImNo());
                        log.info("actNuRuAndNuRu -isState == 1- 收货 : " + JSON.toJSONString(naRuresult));
                        if (naRuresult.getCode() != 200) {
                            String[] stringStr = {busiImPage.getImNo(),naRuresult.getMessage()};
                            return Result.error("C013(03):收货异常",stringStr);
                        }
                    } else {
                        return Result.error("C013(04):到货审核执行错误:%s",result.getMessage());
                    }
                } else if (isState == 1) {
                    //收货
                    Result<?> result = entityconverterutil.nuRuResult(busiImPage.getImNo());
                    log.info("actNuRuAndNuRu -isState == 1- 收货 : " + JSON.toJSONString(result));
                    if (result.getCode() != 200) {
                        String[] stringStr = {busiImPage.getImNo(),result.getMessage()};
                        return Result.error("C013(05):收货失败:%s",stringStr);
                    }
                }

            }
            return Result.OK();
        } else {
            return Result.error("C013(06):前端传入数据不能为空");
        }
    }

    @AutoLog(value = "上架")
    @ApiOperation(value = "上架", notes = "上架")
    @PostMapping(value = "/shangjia")
    public Result<?> shangjia(@RequestBody List<BusiImPage> list) {
        if (CollectionUtil.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                BusiImPage busiImPage = list.get(i);
                if (!busiImPage.getOrderType().equals("THRK") && !busiImPage.getOrderType().equals("DBRK") && !busiImPage.getOrderType().equals("SYRK")) {
                    return Result.error( "C013(07):%s该订单不支持手动上架",busiImPage.getImNo());
                }

                List<BusiImInfo> infoList = busiImInfoService.lambdaQuery().eq(BusiImInfo::getImNo, busiImPage.getImNo()).list();
                if (CollectionUtil.isNotEmpty(infoList)){
                    for (int j = 0; j < infoList.size(); j++) {
                        BusiImInfo info = infoList.get(j);
                        //上架任务
                        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.eq(BusiTaskIm::getLinkNo,busiImPage.getImNo());
                        queryWrapper.eq(BusiTaskIm::getTaskType,TASK_TYPE_SHANGJIA);
                        queryWrapper.eq(BusiTaskIm::getTaskStatus,TASK_TALLYTYPE_WWC);
                        queryWrapper.isNotNull(BusiTaskIm::getStackNo);
                        queryWrapper.eq(BusiTaskIm::getMaterialCode,info.getMaterialCode());
                        List<BusiTaskIm> taskImList = busiTaskImService.list(queryWrapper);
                        System.out.println(JSON.toJSONString(taskImList));
                        if (CollectionUtil.isNotEmpty(taskImList)){
                            for (int k = 0; k < taskImList.size(); k++) {
                                BusiTaskIm taskIm = taskImList.get(k);
                                Result<?> result = entityconverterutil.shangjiaResult(taskIm.getStackNo());
                                log.info("上架响应结果 shangjia ： "+JSON.toJSONString(result));
                            }
                        }else {
                            return Result.error("C013(08):%s无上架任务",busiImPage.getImNo()+":"+info.getMaterialCode());
                        }
                    }
                }else {
                    return Result.error("C013(09):%s无物料详情",busiImPage.getImNo());
                }
            }
            return Result.OK();
        } else {
            return Result.error("C013(10):查无数据");
        }
    }

    @AutoLog(value = "入库详情")
    @ApiOperation(value = "入库详情", notes = "入库详情")
    @PostMapping(value = "/getImInfo")
    public Result<?> getImInfo(@RequestBody String imNo) {
        return Result.OK(busiImInfoService.lambdaQuery().eq(BusiImInfo::getImNo, imNo).list());
    }

    /**
     * 货位库存
     *
     * @param
     * @return
     */
    @AutoLog(value = "货位库存")
    @ApiOperation(value = "货位库存", notes = "货位库存")
    @PostMapping(value = "/getStorage")
    public Result<?> getStorage(@RequestBody JSONObject jsonObject, HttpServletRequest req) {
        String warehouseCode = jsonObject.getString("WHSE_ID"); // 仓库编码
        String storageCode = jsonObject.getString("CELL_ID"); // 货位编码（可选）
        String areaId = jsonObject.getString("AREA_ID"); // 库区编码（可选）
        String materialCode = jsonObject.getString("ITEM_ID"); // 卷烟编码（可选）
        VHlGoodsGroup group = new VHlGoodsGroup();
        if (StringUtils.isNotEmpty(storageCode)){
            group.setStorageCode(storageCode);
        }
        if (StringUtils.isNotEmpty(areaId)){
            group.setKuqu(areaId);
        }
        if (StringUtils.isNotEmpty(materialCode)){
            group.setProductcode(materialCode);
        }
        Result<?> result = busiStockController.getGoodsListPage(group, 1, 9999999, req);
        log.info("汇总查询结果：---"+JSON.toJSONString(result));
        Integer code = result.getCode();
        if (code != 200){
            return Result.error("C013(11):查无数据");
        }
        Object resultResult = result.getResult();
        log.info(JSON.toJSONString(resultResult));
        JSONObject parseObject1 = JSONObject.parseObject(JSON.toJSONString(resultResult));
        JSONArray jsonArray1 = (JSONArray) parseObject1.get("records");
        if (CollectionUtil.isNotEmpty(jsonArray1)){
            JSONArray jsonObject2 = JSONArray.parseArray(JSON.toJSONString(jsonArray1));
            List<VHlGoodsGroup> groupList = jsonObject2.toJavaList(VHlGoodsGroup.class);
            List<Map> mapList = new ArrayList<>();
            for (VHlGoodsGroup stockWv : groupList) {
                Map map = new HashMap();
                map.put("WHSE_ID", "A0000001");
                map.put("CELL_ID", stockWv.getStorageCode());
                map.put("CELL_NAME", stockWv.getStorageCode());
                map.put("CELL_TYPE", "00");
                map.put("AREA_ID", "");
                map.put("AREA_NAME", stockWv.getKuqu());
                map.put("INSTATUS", "1");
                map.put("ITEM_ID", stockWv.getProductcode());
                map.put("BATCH_ID", "");
                map.put("TRAY_RFID", "");
                map.put("STORE_IN_DATE", "");
                map.put("QTY", stockWv.getQty());
                mapList.add(map);
            }
            return Result.OK(mapList);
        }else {
            return Result.error("C013(12):查无数据");
        }
    }


    /**
     * 数据转换
     *
     * @param
     * @return
     */
    @AutoLog(value = "数据转换")
    @ApiOperation(value = "数据转换", notes = "数据转换")
    @PostMapping(value = "/convertEntity")
    public Result<?> convertEntity(@RequestBody Map<String, Object> map) throws Exception {
        Object source = map.get("source"); // 实体，源数据
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(source);
        String type = map.get("type").toString(); // 转换类型
        //查询主表数据
        LambdaQueryWrapper<OmsOrderdownloadConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(OmsOrderdownloadConfig::getOmsOrderplatformCode, type);
        OmsOrderdownloadConfig omsz = omsOrderdownloadConfigService.getOne(qw);
        //查询子表数据
        LambdaQueryWrapper<OmsOrderdownloadConfigDetail> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(OmsOrderdownloadConfigDetail::getOmsConfigId, omsz.getId());
        List<OmsOrderdownloadConfigDetail> list = omsOrderdownloadConfigDetailService.list(qw2);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }

        // 获取主表实体
        Class<?> targetClass = entityconverterutil.FindEntityClass(omsz.getPrimarySurface());
        // 开始转换主表
        Object o = entityconverterutil.convertEntity(jsonObject, targetClass, list);
        // 判断是否有子表
        List<Object> objectList = new ArrayList<>();
        Object o1 = null;
        if (StringUtils.isNotEmpty(omsz.getSonSurface())) {
            JSONObject convertedJsonObject = new JSONObject();
            for (String key : jsonObject.keySet()) {
                String upperCaseKey = key.toUpperCase();
                convertedJsonObject.put(upperCaseKey, jsonObject.get(key));
            }
            // 获取子表数据
            JSONArray dataline = (JSONArray) convertedJsonObject.get("DATALINE");
            // 获取子表实体
            Class<?> targetInfoClass = entityconverterutil.FindEntityClass(omsz.getSonSurface());
            // 开始转换子表
            for (Object o2 : dataline) {
                JSONObject item = (JSONObject) o2;
                o1 = entityconverterutil.convertEntity(item, targetInfoClass, list);
                objectList.add(o1);
            }
        }
        // 成功后新增数据到表中
        Map<String, String> stringStringMap = entityconverterutil.EntityAdd(o, objectList, type);
        return Result.OK(stringStringMap);
    }
}
