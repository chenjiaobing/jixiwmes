package com.base.modules.wms.busi.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.base.common.aspect.annotation.AutoLog;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.service.ISysRoleService;
import com.base.modules.system.service.ISysUserRoleService;
import com.base.modules.system.service.ISysUserService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.entity.vo.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.service.IConfWhService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "钢贸看板 Controller")
@RestController
@RequestMapping("/busi/board")
@Slf4j
public class BusiBoardController {

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private IBaseSupplyService baseSupplyService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private ISysUserRoleService sysUserRoleService;

    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private IBusiImService busiImService;

    @Autowired
    private IBusiImInfoService busiImInfoService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiOmInfoService busiOmInfoService;

    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;

    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBaseBinService baseBinService;


    @AutoLog(value = "中控")
    @ApiOperation(value="中控", notes="中控")
    @GetMapping("/getTotal/{type}")
    public BBTotal getTotal(@PathVariable("type") String type){
        System.out.println("---"+type);
        String s = "%";
        BBTotal total = new BBTotal();
        switch (type){
            case "ll":
                //来料    已完成任务百分比 = (已完成任务数 / 总任务数) * 100
                LambdaQueryWrapper<BusiIm> js1 = new LambdaQueryWrapper<>();
                //已完成任务数
                int jsllywc = busiImService.list(js1.eq(BusiIm::getStatus, "已完成")).size();
                //总任务数
                int jslszrws1 = busiImService.list().size();

                if (jsllywc == 0 || jslszrws1 == 0){
                    total.setValue("0%");
                }else {
                    Double decimal3 = new Double(jsllywc);
                    Double decimal4 = new Double(jslszrws1);
                    double v = (decimal3 / decimal4) * 100;
                    // 设置保留两位小数的格式
                    DecimalFormat df = new DecimalFormat("#.00");
                    String result = df.format(v);

                    total.setValue(result+s);
                }
                break;
            case "llzrw":
                //来料总任务
                List<BusiIm> imList = busiImService.list();
                total.setValue(String.valueOf(imList.size()));
                break;
            case "llywc":
                //来料已完成
                LambdaQueryWrapper<BusiIm> im1 = new LambdaQueryWrapper<>();
                int llywc = busiImService.list(im1.eq(BusiIm::getStatus, "已完成")).size();
                total.setValue(String.valueOf(llywc));
                break;
            case "llwwc":
                //来料未完成
                LambdaQueryWrapper<BusiIm> im2 = new LambdaQueryWrapper<>();
                int llwwc = busiImService.list(im2.eq(BusiIm::getStatus, "未完成")).size();
                total.setValue(String.valueOf(llwwc));
                break;
            case "llyc":
                //来料异常
                LambdaQueryWrapper<BusiIm> im3 = new LambdaQueryWrapper<>();
                int llyc = busiImService.list(im3.eq(BusiIm::getIsDel,1)).size();
                total.setValue(String.valueOf(llyc));
                break;
            case "fl":
                //发料    已完成任务百分比 = (已完成任务数 / 总任务数) * 100
                //已完成任务数
                LambdaQueryWrapper<BusiOm> jsom1 = new LambdaQueryWrapper<>();
                jsom1.eq(BusiOm::getOmType,"CGTH");
                jsom1.eq(BusiOm::getStatus,"已完成");
                int jsflywc = busiOmService.list(jsom1).size();
                //总任务数
                LambdaQueryWrapper<BusiOm> jsom = new LambdaQueryWrapper<>();
                int jsflzrw = busiOmService.list(jsom.eq(BusiOm::getOmType,"CGTH")).size();

                if (jsflywc == 0 || jsflzrw == 0){
                    total.setValue("0%");
                }else {
                    Double decimal3 = new Double(jsflywc);
                    Double decimal4 = new Double(jsflzrw);
                    double v = (decimal3 / decimal4) * 100;
                    // 设置保留两位小数的格式
                    DecimalFormat df = new DecimalFormat("#.00");
                    String result = df.format(v);

                    total.setValue(result+s);
                }
                break;
            case "flzrw":
                LambdaQueryWrapper<BusiOm> om = new LambdaQueryWrapper<>();
                int flzrw = busiOmService.list(om.eq(BusiOm::getOmType,"CGTH")).size();
                total.setValue(String.valueOf(flzrw));
                break;
            case "flywc":
                LambdaQueryWrapper<BusiOm> om1 = new LambdaQueryWrapper<>();
                om1.eq(BusiOm::getOmType,"CGTH");
                om1.eq(BusiOm::getStatus,"已完成");
                int flywc = busiOmService.list(om1).size();
                total.setValue(String.valueOf(flywc));
                break;
            case "flwwc":
                LambdaQueryWrapper<BusiOm> om2 = new LambdaQueryWrapper<>();
                om2.eq(BusiOm::getOmType,"CGTH");
                om2.eq(BusiOm::getStatus,"未完成");
                int flwwc = busiOmService.list(om2).size();
                total.setValue(String.valueOf(flwwc));
                break;
            case "flyc":
                LambdaQueryWrapper<BusiOm> om3 = new LambdaQueryWrapper<>();
                om3.eq(BusiOm::getOmType,"CGTH");
                om3.ne(BusiOm::getIsDel,0);
                int flyc = busiOmService.list(om3).size();
                total.setValue(String.valueOf(flyc));
                break;
            case "zy":
                //发料    已完成任务百分比 = (已完成任务数 / 总任务数) * 100
                //已完成任务数
                LambdaQueryWrapper<BusiStockFreeze> jsstockFreeze1 = new LambdaQueryWrapper<>();
                jsstockFreeze1.eq(BusiStockFreeze::getFreezeStatus,1);
                int jszyywc = busiStockFreezeService.list(jsstockFreeze1).size();
                //总任务数
                int jszyzrw = busiStockFreezeService.list().size();

                if (jszyywc == 0 || jszyzrw == 0){
                    total.setValue("0%");
                }else {
                    Double decimal3 = new Double(jszyywc);
                    Double decimal4 = new Double(jszyzrw);
                    double v = (decimal3 / decimal4) * 100;
                    // 设置保留两位小数的格式
                    DecimalFormat df = new DecimalFormat("#.00");
                    String result = df.format(v);

                    total.setValue(result+s);
                }
                break;
            case "zyzrw":
                int zyzrw = busiStockFreezeService.list().size();
                total.setValue(String.valueOf(zyzrw));
                break;
            case "zyywc":
                LambdaQueryWrapper<BusiStockFreeze> stockFreeze1 = new LambdaQueryWrapper<>();
                stockFreeze1.eq(BusiStockFreeze::getFreezeStatus,1);
                int zyywc = busiStockFreezeService.list(stockFreeze1).size();
                total.setValue(String.valueOf(zyywc));
                break;
            case "zywwc":
                LambdaQueryWrapper<BusiStockFreeze> stockFreeze2 = new LambdaQueryWrapper<>();
                stockFreeze2.ne(BusiStockFreeze::getFreezeStatus,1);
                int zywwc = busiStockFreezeService.list(stockFreeze2).size();
                total.setValue(String.valueOf(zywwc));
                break;
            case "zyyc":
                LambdaQueryWrapper<BusiStockFreeze> stockFreeze3 = new LambdaQueryWrapper<>();
                stockFreeze3.ne(BusiStockFreeze::getIsDel,0);
                int zyyc = busiStockFreezeService.list(stockFreeze3).size();
                total.setValue(String.valueOf(zyyc));
                break;
            case "hz":
                //发料    已完成任务百分比 = (已完成任务数 / 总任务数) * 100
                //已完成任务数
                LambdaQueryWrapper<BusiOm> om51 = new LambdaQueryWrapper<>();
                om51.eq(BusiOm::getOmType,"HQZY");
                om51.eq(BusiOm::getStatus,"已完成");
                int hzywc1 = busiOmService.list(om51).size();
                //总任务数
                LambdaQueryWrapper<BusiOm> om14 = new LambdaQueryWrapper<>();
                int hzzrw11 = busiOmService.list(om14.eq(BusiOm::getOmType,"HQZY")).size();

                if (hzywc1 == 0 || hzzrw11 == 0){
                    total.setValue("0%");
                }else {
                    Double decimal3 = new Double(hzywc1);
                    Double decimal4 = new Double(hzzrw11);
                    double v = (decimal3 / decimal4) * 100;
                    // 设置保留两位小数的格式
                    DecimalFormat df = new DecimalFormat("#.00");
                    String result = df.format(v);

                    total.setValue(result+s);
                }
                break;
            case "hzzrw":
                LambdaQueryWrapper<BusiOm> om4 = new LambdaQueryWrapper<>();
                int hzzrw = busiOmService.list(om4.eq(BusiOm::getOmType,"HQZY")).size();
                total.setValue(String.valueOf(hzzrw));
                break;
            case "hzywc":
                LambdaQueryWrapper<BusiOm> om5 = new LambdaQueryWrapper<>();
                om5.eq(BusiOm::getOmType,"HQZY");
                om5.eq(BusiOm::getStatus,"已完成");
                int hzywc = busiOmService.list(om5).size();
                total.setValue(String.valueOf(hzywc));
                break;
            case "hzwwc":
                LambdaQueryWrapper<BusiOm> om6 = new LambdaQueryWrapper<>();
                om6.eq(BusiOm::getOmType,"HQZY");
                om6.eq(BusiOm::getStatus,"未完成");
                int hzwwc = busiOmService.list(om6).size();
                total.setValue(String.valueOf(hzwwc));
                break;
            case "hzyc":
                LambdaQueryWrapper<BusiOm> om7 = new LambdaQueryWrapper<>();
                om7.eq(BusiOm::getOmType,"HQZY");
                om7.ne(BusiOm::getIsDel,0);
                int hzyc = busiOmService.list(om7).size();
                total.setValue(String.valueOf(hzyc));
                break;
            case "cksl":
                int size = confWhService.list().size();
                total.setValue(String.valueOf(size));
                break;
            case "cwsl":
                total.setValue(String.valueOf(baseBinService.list().size()));
                break;
            case "khsl":
                total.setValue(String.valueOf(baseSupplyService.list().size()));
                break;
            case "hwsl":
                total.setValue(String.valueOf(baseGoodsService.list().size()));
                break;
            default:
                total.setValue(String.valueOf(0));
        }
        return total;
    }

    @AutoLog(value = "发料")
    @ApiOperation(value="发料", notes="发料")
    @GetMapping("/getBusiOmInfoList")
    public List<BBusiOmInfo> getBusiOmInfoList(){
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 获取月初日期
        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        // 获取月末日期
        LocalDate lastDayOfMonth = currentDate.with(TemporalAdjusters.lastDayOfMonth());
        QueryWrapper<BusiOmInfo> lambdaQueryWrapper = new QueryWrapper<>();
        lambdaQueryWrapper.lambda().eq(BusiOmInfo::getStatus,"已完成");
        lambdaQueryWrapper.lambda().ge(BusiOmInfo::getCreateTime,firstDayOfMonth);
        lambdaQueryWrapper.lambda().le(BusiOmInfo::getCreateTime,lastDayOfMonth);
        lambdaQueryWrapper.select(" SUM(gen_num) gen_num,suply_name,status,material_code,material_name ");
        lambdaQueryWrapper.lambda().groupBy(BusiOmInfo::getMaterialName);
        lambdaQueryWrapper.lambda().groupBy(BusiOmInfo::getMaterialCode);
        lambdaQueryWrapper.lambda().groupBy(BusiOmInfo::getSupplierCode);
        lambdaQueryWrapper.lambda().groupBy(BusiOmInfo::getSupplierName);
        lambdaQueryWrapper.lambda().groupBy(BusiOmInfo::getStatus);

        List<BusiOmInfo> list = busiOmInfoService.list(lambdaQueryWrapper);
        List<BBusiOmInfo> bBusiImInfos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(list)){
            for (int i = 0; i < list.size(); i++) {
                BusiOmInfo busiOmInfo = list.get(i);
                BBusiOmInfo omInfo = new BBusiOmInfo();
                omInfo.setSerialNumber(i+1);
                omInfo.setStatus(busiOmInfo.getStatus());
                omInfo.setGenNum(busiOmInfo.getGenNum());
                omInfo.setSupplierName(busiOmInfo.getSupplierName());
                omInfo.setMaterialName(busiOmInfo.getMaterialName());

                bBusiImInfos.add(omInfo);
            }
        }

        return bBusiImInfos;
    }


    @AutoLog(value = "用户")
    @ApiOperation(value="用户", notes="用户")
    @GetMapping("/getSysUserList")
    public List<BSysUser> getSysUserList(){
        List<SysUser> list = sysUserService.list();
        List<BSysUser> bSysUserList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(list)){
            for (int i = 0; i < list.size(); i++) {
                SysUser sysUser = list.get(i);
                BSysUser bSysUser = new BSysUser();
                bSysUser.setSerialNumber(i+1);
                bSysUser.setUserName(sysUser.getUsername());
                bSysUser.setRealName(sysUser.getRealname());

                bSysUserList.add(bSysUser);
            }
        }
        return bSysUserList;
    }

    @AutoLog(value = "物料")
    @ApiOperation(value="物料", notes="物料")
    @GetMapping("/getBaseGoodsList")
    public List<BBaseGoods> getBaseGoodsList(){
        List<BaseGoods> list = baseGoodsService.list();
        List<BBaseGoods> bBaseGoodsList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(list)){
            for (int i = 0; i < list.size(); i++) {
                BaseGoods baseGoods = list.get(i);
                BBaseGoods bBaseGoods = new BBaseGoods();
                bBaseGoods.setSerialNumber(i+1);
                bBaseGoods.setMaterialCode(baseGoods.getMaterialCode());
                bBaseGoods.setMaterialName(baseGoods.getMaterialName());

                bBaseGoodsList.add(bBaseGoods);
            }
        }
        return bBaseGoodsList;
    }


    @AutoLog(value = "货主")
    @ApiOperation(value="货主", notes="货主")
    @GetMapping("/getBaseSupplyList")
    public List<BBaseSupply> getBaseSupplyList(){
        List<BaseSupply> list = baseSupplyService.list();
        List<BBaseSupply> baseSupplyList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(list)){
            for (int i = 0; i < list.size(); i++) {
                BaseSupply supply = list.get(i);
                BBaseSupply baseSupply = new BBaseSupply();
                baseSupply.setSerialNumber(i+1);
                baseSupply.setSupplyNo(supply.getSupplyNo());
                baseSupply.setSupplierName(supply.getSupplyZhName());

                baseSupplyList.add(baseSupply);
            }
        }
        return baseSupplyList;
    }

    @AutoLog(value = "入库")
    @ApiOperation(value="入库", notes="入库")
    @GetMapping("/getBusiImInfoList")
    public List<BBusiImInfo> getBusiImInfoList(){
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 获取月初日期
        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        // 获取月末日期
        LocalDate lastDayOfMonth = currentDate.with(TemporalAdjusters.lastDayOfMonth());

        List<BBusiImInfo> bBusiImInfos = new ArrayList<>();

        LambdaQueryWrapper<BusiIm> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<BusiIm> busiImList = busiImService.list(lambdaQueryWrapper.eq(BusiIm::getStatus, "已完成"));
        if (CollectionUtils.isNotEmpty(busiImList)){
            QueryWrapper<BusiImInfo> busiImInfoLambdaQueryWrapper = new QueryWrapper<>();
            busiImInfoLambdaQueryWrapper.select(" SUM(ys_num) ys_num,suply_name,status,material_code,material_name ");
//        busiImInfoLambdaQueryWrapper.lambda().eq(BusiImInfo::getStatus,"已完成");
            busiImInfoLambdaQueryWrapper.lambda().in(BusiImInfo::getImNo,busiImList.stream().map(BusiIm::getImNo).collect(Collectors.toList()));
            busiImInfoLambdaQueryWrapper.lambda().ge(BusiImInfo::getCreateTime,firstDayOfMonth);
            busiImInfoLambdaQueryWrapper.lambda().le(BusiImInfo::getCreateTime,lastDayOfMonth);
            busiImInfoLambdaQueryWrapper.lambda().groupBy(BusiImInfo::getSupplierCode);
            busiImInfoLambdaQueryWrapper.lambda().groupBy(BusiImInfo::getSupplierName);
            busiImInfoLambdaQueryWrapper.lambda().groupBy(BusiImInfo::getMaterialCode);
            busiImInfoLambdaQueryWrapper.lambda().groupBy(BusiImInfo::getMaterialName);
            busiImInfoLambdaQueryWrapper.lambda().groupBy(BusiImInfo::getStatus);
            List<BusiImInfo> list = busiImInfoService.list(busiImInfoLambdaQueryWrapper);

            if (CollectionUtils.isNotEmpty(list)){
                for (int i = 0; i < list.size(); i++) {
                    BusiImInfo busiImInfo = list.get(i);
                    BBusiImInfo imInfo = new BBusiImInfo();
                    imInfo.setSerialNumber(i+1);
                    imInfo.setStatus("已完成");
                    imInfo.setCountNumber(busiImInfo.getYsNum());
                    imInfo.setSupplierName(busiImInfo.getSupplierName());
                    imInfo.setMaterialName(busiImInfo.getMaterialName());

                    bBusiImInfos.add(imInfo);
                }
            }
            return bBusiImInfos;
        }else {
            return bBusiImInfos;
        }
    }

    @AutoLog(value = "实时库存")
    @ApiOperation(value="实时库存", notes="实时库存")
    @GetMapping("/getStockWvList")
    public List<BStockGoods> getStockWvList(){
        QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
        qwStockWv.lambda().gt(BusiStockWv::getStockNum,0);
        qwStockWv.lambda().in(BusiStockWv::getStorageType,"lp");
        qwStockWv.lambda().ne(BusiStockWv::getStorageCode,"");
        qwStockWv.lambda().isNotNull(BusiStockWv::getStorageCode);
        qwStockWv.select(" material_code,material_name,supplier_name,SUM(STOCK_NUM) STOCK_NUM ");
        qwStockWv.lambda().groupBy(BusiStockWv::getMaterialCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getMaterialName);
        qwStockWv.lambda().groupBy(BusiStockWv::getSupplierCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getSupplierName);
        qwStockWv.lambda().groupBy(BusiStockWv::getWarehouseCode);
        qwStockWv.lambda().groupBy(BusiStockWv::getUnit);
        qwStockWv.lambda().groupBy(BusiStockWv::getUseType);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
        System.out.println(JSON.toJSONString(list));
        List<BStockGoods> bStockGoodsList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            BusiStockWv wv = list.get(i);
            BStockGoods stockGoods = new BStockGoods();
            stockGoods.setSerialNumber(i+1);
            stockGoods.setMaterialName(wv.getMaterialName());
            stockGoods.setMaterialCode(wv.getMaterialCode());
            stockGoods.setStockNum(wv.getStockNum());
            stockGoods.setSupplierName(wv.getSupplierName());
            bStockGoodsList.add(stockGoods);
        }
        return bStockGoodsList;
    }



}
