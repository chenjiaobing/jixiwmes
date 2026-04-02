package com.base.modules.wms.busi.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.controller.BaseUserController;
import com.base.modules.wms.base.entity.BaseUserConf;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.wms.busi.service.IOmsOrderdownloadConfigDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
* @Description: 订单下载配置子表
* @Author: base-boot
* @Date:   2022-06-21
* @Version: V1.0
*/
@Api(tags="订单下载配置子表")
@RestController
@RequestMapping("/base/omsOrderdownloadConfigDetail")
@Slf4j
public class OmsOrderdownloadConfigDetailController extends BaseController<OmsOrderdownloadConfigDetail, IOmsOrderdownloadConfigDetailService> {
   @Autowired
   private IOmsOrderdownloadConfigDetailService omsOrderdownloadConfigDetailService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private BaseUserController baseUserController;

   /**
    * 分页列表查询
    *
    * @param omsOrderdownloadConfigDetail
    * @param pageNo
    * @param pageSize
    * @param req
    * @return
    */
   @AutoLog(value = "订单下载配置子表-分页列表查询")
   @ApiOperation(value="订单下载配置子表-分页列表查询", notes="订单下载配置子表-分页列表查询")
   @GetMapping(value = "/list")
   public Result<?> queryPageList(OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail,
                                  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                  HttpServletRequest req) {
       QueryWrapper<OmsOrderdownloadConfigDetail> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderdownloadConfigDetail, req.getParameterMap());
       LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
       String workNo = login.getWorkNo();
       Result<?> result = baseUserController.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
       BaseUserConf dataisolation = new BaseUserConf();
       if (result.getCode() == 200){
           BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
           if (baseUserConf != null) {
               dataisolation = baseUserConf;
           }
       }
       if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
           queryWrapper.in("oms_suply_code",dataisolation.getSupplyNos());
       }
       Page<OmsOrderdownloadConfigDetail> page = new Page<OmsOrderdownloadConfigDetail>(pageNo, pageSize);
       IPage<OmsOrderdownloadConfigDetail> pageList = omsOrderdownloadConfigDetailService.page(page, queryWrapper);
       return Result.OK(pageList);
   }

   /**
    *   添加
    *
    * @param omsOrderdownloadConfigDetail
    * @return
    */
   @AutoLog(value = "订单下载配置子表-添加")
   @ApiOperation(value="订单下载配置子表-添加", notes="订单下载配置子表-添加")
   @PostMapping(value = "/add")
   public Result<?> add(@RequestBody OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail) {
       LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
       String workNo = login.getWorkNo();
       Result<?> result = baseUserController.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
       BaseUserConf dataisolation = new BaseUserConf();
       if (result.getCode() == 200){
           BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
           if (baseUserConf != null) {
               dataisolation = baseUserConf;
           }
       }
       if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
           omsOrderdownloadConfigDetail.setOmsSuplyCode(dataisolation.getSupplyNo());
       }
       omsOrderdownloadConfigDetailService.save(omsOrderdownloadConfigDetail);
       return Result.OK("添加成功！");
   }

   /**
    *  编辑
    *
    * @param omsOrderdownloadConfigDetail
    * @return
    */
   @AutoLog(value = "订单下载配置子表-编辑")
   @ApiOperation(value="订单下载配置子表-编辑", notes="订单下载配置子表-编辑")
   @PutMapping(value = "/edit")
   public Result<?> edit(@RequestBody OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail) {
       omsOrderdownloadConfigDetailService.updateById(omsOrderdownloadConfigDetail);
       return Result.OK("编辑成功!");
   }

   /**
    *   通过id删除
    *
    * @param id
    * @return
    */
   @AutoLog(value = "订单下载配置子表-通过id删除")
   @ApiOperation(value="订单下载配置子表-通过id删除", notes="订单下载配置子表-通过id删除")
   @DeleteMapping(value = "/delete")
   public Result<?> delete(@RequestParam(name="id",required=true) String id) {
       omsOrderdownloadConfigDetailService.removeById(id);
       return Result.OK("删除成功!");
   }

   /**
    *  批量删除
    *
    * @param ids
    * @return
    */
   @AutoLog(value = "订单下载配置子表-批量删除")
   @ApiOperation(value="订单下载配置子表-批量删除", notes="订单下载配置子表-批量删除")
   @DeleteMapping(value = "/deleteBatch")
   public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
       this.omsOrderdownloadConfigDetailService.removeByIds(Arrays.asList(ids.split(",")));
       return Result.OK("批量删除成功!");
   }

   /**
    * 通过id查询
    *
    * @param id
    * @return
    */
   @AutoLog(value = "订单下载配置子表-通过id查询")
   @ApiOperation(value="订单下载配置子表-通过id查询", notes="订单下载配置子表-通过id查询")
   @GetMapping(value = "/queryById")
   public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
       OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail = omsOrderdownloadConfigDetailService.getById(id);
       if(omsOrderdownloadConfigDetail==null) {
           return Result.error("C140(01):[id:%s]未找到对应数据",id);
       }
       return Result.OK(omsOrderdownloadConfigDetail);
   }

   /**
   * 导出excel
   *
   * @param request
   * @param omsOrderdownloadConfigDetail
   */
   @RequestMapping(value = "/exportXls")
   public ModelAndView exportXls(HttpServletRequest request, OmsOrderdownloadConfigDetail omsOrderdownloadConfigDetail) {
       return super.exportXls(request, omsOrderdownloadConfigDetail, OmsOrderdownloadConfigDetail.class, "订单下载配置子表");
   }

   /**
     * 通过excel导入数据
   *
   * @param request
   * @param response
   * @return
   */
   @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
   public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
       return super.importExcel(request, response, OmsOrderdownloadConfigDetail.class);
   }

}
