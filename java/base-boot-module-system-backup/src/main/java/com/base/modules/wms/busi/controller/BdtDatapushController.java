package com.base.modules.wms.busi.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.RedisUtil;
import com.base.modules.system.entity.*;
import com.base.modules.system.mapper.SysRolePermissionMapper;
import com.base.modules.system.service.*;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfWhService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.base.common.constant.CommonConstantBDT.*;

/**
 * @Auther：ikun
 * @Date：2022/10/23 18:24
 * @version:1.0
 */
@Api(tags="数据推送到bdt")
@RestController
@RequestMapping("/busi/BdtDatapushController")
@Slf4j
public class BdtDatapushController {

    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    public RedisUtil redisUtil;

    @Autowired
    private IConfWhService confWhService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private ISysPermissionService sysPermissionService;

    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private ISysDictItemService sysDictItemService;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private ISysBaseAPI iSysBaseAPI;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;


    /**
     *库存推送
     * @return
     */
    @AutoLog(value = "库存推送")
    @ApiOperation(value="库存推送", notes="库存推送")
    @GetMapping(value = "/getStockWvList")
    public JSONObject getStockWvList() {
        LambdaQueryWrapper<BusiStockWv> busiStockWv = new LambdaQueryWrapper<>();
        busiStockWv.gt(BusiStockWv::getStockNum,0);
        busiStockWv.gt(BusiStockWv::getUseableNum,0);
        busiStockWv.eq(BusiStockWv::getStorageType,"lp").or().eq(BusiStockWv::getStorageType,"blp");
        List<BusiStockWv> BusiStockWvlist = stockWvService.list(busiStockWv);
        Map mapdata = new LinkedHashMap();
        Map map2 = new LinkedHashMap();
        for (BusiStockWv stockWv : BusiStockWvlist) {
            //查询仓库
            LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
            qw.eq(ConfWh::getWarehouseCode,stockWv.getWarehouseCode());
            ConfWh confWh = confWhService.getOne(qw);
            //查询物料
            LambdaQueryWrapper<BaseGoods> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BaseGoods::getMaterialCode,stockWv.getMaterialCode());
            BaseGoods baseGoods = baseGoodsService.getOne(qw2);
            //可用数量
            map2.put("availableQuantity",stockWv.getUseableNum());
            //库存数量
            map2.put("quantity",stockWv.getStockNum());
            //创建时间
            map2.put("createDate",new Date());
            //创建人
            map2.put("createMan",stockWv.getCreateBy());
            //客户编码
            map2.put("customerCode",stockWv.getSupplierCode());
            //客户名
            map2.put("customerName",stockWv.getSupplierName());
            //操作类型
            map2.put("dataType",0);
            //货品编码
            map2.put("goodsCode",stockWv.getMaterialCode());
            //货品名
            map2.put("goodsName",stockWv.getMaterialName());
            //货品id
            map2.put("goodsId",stockWv.getMaterialCode());
            //托盘码
            map2.put("palletCode",stockWv.getStackNo());
            //生产批次
            map2.put("productionBatch",stockWv.getProduceBatchNo());
            //仓库编码
            map2.put("siteCode", stockWv.getWarehouseCode());
            //仓库名
            map2.put("siteName", confWh.getWhName());
            //物料组
            map2.put("stockGroup",stockWv.getUseType());
            //库存类型
            map2.put("type",stockWv.getStorageType());
            //库位编码
            map2.put("stockCode",stockWv.getStorageCode());
        }
        mapdata.put("data",map2);
        mapdata.put("reqId","");
        mapdata.put("sign","");
        JSONObject json = new JSONObject(mapdata);
          bdtPushInterface.createPostJson(ACCEPTGOODSQUANTITYINFO_URL,json);
        return JSONObject.parseObject(COMMONRES);
    }


    /**
     * 菜单推送
     * @return
     */
    @AutoLog(value = "按用户推送菜单")
    @ApiOperation(value="按用户推送菜单", notes="按用户推送菜单")
    @GetMapping(value = "/addbdtpushpermission")
    public Result<?> addbdtpushpermission(@RequestParam(name="username") String username) {

        List<String> wms01 = iSysBaseAPI.getRoleIdsByUsername(username);
        //更具角色id查询出角色权限
        LambdaQueryWrapper<SysRolePermission> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.select(SysRolePermission::getPermissionId);
        queryWrapper.in(SysRolePermission::getRoleId,wms01);
        List<Object> list = sysRolePermissionMapper.selectObjs(queryWrapper);
         LambdaQueryWrapper<SysPermission> qw = new LambdaQueryWrapper();
        qw.eq(SysPermission::getDelFlag,CommonConstant.DEL_FLAG_0);
        qw.in(SysPermission::getId,list);
        qw.orderByAsc(SysPermission::getMenuType);
        List<SysPermission> sysPermissionlist = sysPermissionService.list(qw);
        JSONObject addbdtpushpermission = new JSONObject();
        for (SysPermission sysPermission : sysPermissionlist) {
            //推送接口
            try{
                addbdtpushpermission = bdtPushInterface.addbdtpushpermission(sysPermission);
            }catch (Exception e){

            }
        }
        System.out.println(addbdtpushpermission);
        return Result.ok();
    }

    /**
     * 库存类型推送
     * @return
     */
    @AutoLog(value = "库存类型推送")
    @ApiOperation(value="库存类型推送", notes="库存类型推送")
    @GetMapping(value = "/pushimMaterialType")
    public Result<?> pushimMaterialType() {
        //获取redis中的token

        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode,"stack_type");
        SysDict sysDict = sysDictService.getOne(query,false);
        if(sysDict!=null){
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId,sysDict.getId());
            list = sysDictItemService.list(query2);
        }
        for (SysDictItem sysDictItem : list) {
            Map mapdata = new LinkedHashMap();
            Map map2 = new LinkedHashMap();
            map2.put("typeCode",sysDictItem.getItemValue());
            map2.put("typeName",sysDictItem.getItemText());
            map2.put("blUse",sysDictItem.getDescription());
            mapdata.put("data",map2);
            JSONObject json = new JSONObject(mapdata);
             bdtPushInterface.createPostJson(ACCEPTSTOCKTYPEINFO_URL,json);
         }
        return Result.ok();
    }
    /**
     * 库存组推送
     * @return
     */
    @AutoLog(value = "库存组推送")
    @ApiOperation(value="库存组推送", notes="库存组推送")
    @GetMapping(value = "/pushgoodsGroup")
    public Result<?> pushgoodsGroup() {
        //获取redis中的token

        List<SysDictItem> list = new ArrayList<>();
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode,"im_Goods_Type");
        SysDict sysDict = sysDictService.getOne(query,false);
        if(sysDict!=null){
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId,sysDict.getId());
            list = sysDictItemService.list(query2);
        }
        for (SysDictItem sysDictItem : list) {
            Map mapdata = new LinkedHashMap();
            Map map2 = new LinkedHashMap();
            map2.put("groupCode",sysDictItem.getItemValue());
            map2.put("groupName",sysDictItem.getItemText());
            mapdata.put("data",map2);
            JSONObject json = new JSONObject(mapdata);
             bdtPushInterface.createPostJson(ACCEPTSTOCKGROUPINFO_URL,json);
         }
        return Result.ok();
    }

}
