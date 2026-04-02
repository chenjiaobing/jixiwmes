package com.base.modules.wms.getdata.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.*;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseCustomerService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.di.service.IDiItDsService;
import com.base.modules.wms.util.DateUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Api(tags="主数据获取接口")
@RestController
@RequestMapping("/base/getdata")
@Slf4j
public class GetDataController {
    @Autowired
    ILwCusWlDataService lwCusWlDataService;


    /**
     *   添加
     *
     * @param req
     * @return
     */
    @AutoLog(value = "物料资料(主)-添加开放接口")
    @ApiOperation(value="物料资料(主)-添加开放接口", notes="物料资料(主)-添加开放接口")
    @PostMapping(value = "/addGoods")
    public Result<?> addGoods(@RequestBody MMI002Req req) {

        return Result.OK("添加成功！");
    }

    /**
     *   添加
     *
     * @param req
     * @return
     */
    @AutoLog(value = "供应商主数据(主)-添加开放接口")
    @ApiOperation(value="供应商主数据(主)-添加开放接口", notes="供应商主数据(主)-添加开放接口")
        @PostMapping(value = "/addSupply")
    public Result<?> addSupply(@RequestBody MMI004Req req) {

        return Result.OK("添加成功！");
    }


    /**
     *   添加
     *
     * @param req
     * @return
     */
    @AutoLog(value = "客户主数据(主)-添加开放接口")
    @ApiOperation(value="客户主数据(主)-添加开放接口", notes="客户主数据(主)-添加开放接口")
    @PostMapping(value = "/addCus")
    public Result<?> addCus(@RequestBody MMI004Req req) {

        return Result.OK("添加成功！");
    }

    /**
     *   客户物料号
     *
     * @param req
     * @return
     */
    @AutoLog(value = "客户物料号(主)-添加开放接口")
    @ApiOperation(value="客户物料号(主)-添加开放接口", notes="客户物料号(主)-添加开放接口")
    @PostMapping(value = "/addCusWl")
    public Result<?> addCusWl(@RequestBody SDI020Req req) {

        return Result.OK("添加成功！");
    }
}
