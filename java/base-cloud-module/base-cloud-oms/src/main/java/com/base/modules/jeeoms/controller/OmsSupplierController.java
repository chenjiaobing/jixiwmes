package com.base.modules.jeeoms.controller;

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
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsSupplier;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsSupplierService;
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
 * @Description: oms_supplier
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Api(tags="供应商")
@RestController
@RequestMapping("/jeeoms/omsSupplier")
@Slf4j
public class OmsSupplierController extends BaseController<OmsSupplier, IOmsSupplierService> {
	@Autowired
	private IOmsSupplierService omsSupplierService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsSupplier
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "oms_supplier-分页列表查询")
	@ApiOperation(value="oms_supplier-分页列表查询", notes="oms_supplier-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsSupplier omsSupplier,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsSupplier> queryWrapper = QueryGenerator.initQueryWrapper(omsSupplier, req.getParameterMap());
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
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
		Page<OmsSupplier> page = new Page<OmsSupplier>(pageNo, pageSize);
		IPage<OmsSupplier> pageList = omsSupplierService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsSupplier
	 * @return
	 */
	@AutoLog(value = "oms_supplier-添加")
	@ApiOperation(value="oms_supplier-添加", notes="oms_supplier-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsSupplier omsSupplier) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			omsSupplier.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsSupplierService.save(omsSupplier);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsSupplier
	 * @return
	 */
	@AutoLog(value = "oms_supplier-编辑")
	@ApiOperation(value="oms_supplier-编辑", notes="oms_supplier-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsSupplier omsSupplier) {
		omsSupplierService.updateById(omsSupplier);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_supplier-通过id删除")
	@ApiOperation(value="oms_supplier-通过id删除", notes="oms_supplier-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsSupplierService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "oms_supplier-批量删除")
	@ApiOperation(value="oms_supplier-批量删除", notes="oms_supplier-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsSupplierService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "oms_supplier-通过id查询")
	@ApiOperation(value="oms_supplier-通过id查询", notes="oms_supplier-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsSupplier omsSupplier = omsSupplierService.getById(id);
		if(omsSupplier==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsSupplier);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsSupplier
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsSupplier omsSupplier) {
        return super.exportXls(request, omsSupplier, OmsSupplier.class, "供应商");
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
        return super.importExcel(request, response, OmsSupplier.class);
    }

}
