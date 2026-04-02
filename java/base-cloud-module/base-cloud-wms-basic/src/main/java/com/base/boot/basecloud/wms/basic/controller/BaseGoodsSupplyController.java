package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsSupply;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsTransportStor;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsSupplyService;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsTransportStorService;
import com.base.boot.basecloud.wms.basic.service.IBaseUserConfService;
// TODO: WmsGoodsUtil 需要重构为 Feign Client 版本
// import com.base.boot.basecloud.wms.basic.util.WmsGoodsUtil;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Arrays;

/**
 * @Description: 物料供应商关系管理
 * @Author: base-boot
 * @Date: 2022-05-12
 * @Version: V1.0
 */
@Api(tags = "物料供应商关系")
@RestController
@RequestMapping("/base/baseGoodsSupply")
@Slf4j
public class BaseGoodsSupplyController extends BaseController<BaseGoodsSupply, IBaseGoodsSupplyService> {

	@Autowired
	private IBaseGoodsSupplyService baseGoodsSupplyService;

	@Autowired
	private IBaseUserConfService baseUserConfService;

	// 修复：注入缺失的工具类

// @Deprecated - 缺失的依赖，待修复
// 	private WmsCheckUtil wmsCheckUtil;

	// TODO: WmsGoodsUtil 需要重构为 Feign Client 版本
// 	private WmsGoodsUtil wmsGoodsUtil;
	private IBaseGoodsTransportStorService goodsTransportStorService;

	/**
	 * 分页列表查询
	 */
	@AutoLog(value = "物料供应商关系-分页列表查询")
	@ApiOperation(value = "物料供应商关系-分页列表查询", notes = "物料供应商关系-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "wms/base/BaseGoodsSupplyList")
	public Result<?> queryPageList(BaseGoodsSupply baseGoodsSupply,
	                               @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
	                               @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
	                               HttpServletRequest req) {
		QueryWrapper<BaseGoodsSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseGoodsSupply, req.getParameterMap());

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		// 数据权限：仓库权限
		if (StringUtil.isNotEmpty(login.getWarehouseCodes())) {
			queryWrapper.in("warehouse_code", login.getWarehouseCodes().split(","));
		}
		// 数据权限：供应商权限
		// TODO: wmsCheckUtil 需要重构为 Feign Client 版本
		// if (StringUtil.isNotEmpty(login.getSupplierCodes()) && !wmsCheckUtil.getProdLw()) {
		if (StringUtil.isNotEmpty(login.getSupplierCodes())) {
			queryWrapper.in("supply_no", login.getSupplierCodes().split(","));
		}

		Page<BaseGoodsSupply> page = new Page<>(pageNo, pageSize);
		IPage<BaseGoodsSupply> pageList = baseGoodsSupplyService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 * 添加
	 */
	@AutoLog(value = "物料供应商关系-添加")
	@ApiOperation(value = "物料供应商关系-添加", notes = "物料供应商关系-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseGoodsSupply baseGoodsSupply) {
		String materialCode = baseGoodsSupply.getMaterialCode();
		String supplyNo = baseGoodsSupply.getSupplyNo();
		String warehouseCode = baseGoodsSupply.getWarehouseCode();

		// 校验唯一性：仓库+供应商+物料 不能重复
		BaseGoodsSupply goodsSupply = baseGoodsSupplyService.getUniqueGoodsSupply(warehouseCode, supplyNo, materialCode);
		if (goodsSupply == null) {
			baseGoodsSupplyService.save(baseGoodsSupply);
		} else {
			// 修复：字符串格式化语法 + 乱码修正
			return Result.error(String.format("C065(01):仓库[%s]、供应商[%s]、物料[%s]已存在！", warehouseCode, supplyNo, materialCode));
		}
		return Result.OK("添加成功！");
	}

	/**
	 * 编辑
	 */
	@AutoLog(value = "物料供应商关系-编辑")
	@ApiOperation(value = "物料供应商关系-编辑", notes = "物料供应商关系-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseGoodsSupply baseGoodsSupply) {
		// 先更新主表
		baseGoodsSupplyService.updateById(baseGoodsSupply);

		// 计算单位换算数量
		BigDecimal dmNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getDmNum()) ? baseGoodsSupply.getDmNum() : "1");
		BigDecimal dmBoxNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getDmBoxNum()) ? baseGoodsSupply.getDmBoxNum() : "1");
		BigDecimal eachDBoxNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getEachDBoxNum()) ? baseGoodsSupply.getEachDBoxNum() : "1");
		BigDecimal multiply = dmNum.multiply(dmBoxNum).multiply(eachDBoxNum);

		// 修复：空指针判断
		// TODO: WmsGoodsUtil 需要重构为 Feign Client 版本
		// BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(
		// 		baseGoodsSupply.getWarehouseCode(),
		// 		baseGoodsSupply.getMaterialCode(),
		// 		baseGoodsSupply.getSupplyNo(),
		// 		"200");
		BaseGoodsTransportStor goodsTrans = goodsTransportStorService.getOne(new LambdaQueryWrapper<BaseGoodsTransportStor>()
			.eq(BaseGoodsTransportStor::getWarehouseCode, baseGoodsSupply.getWarehouseCode())
			.eq(BaseGoodsTransportStor::getMaterialCode, baseGoodsSupply.getMaterialCode())
			.eq(BaseGoodsTransportStor::getSupplyNo, baseGoodsSupply.getSupplyNo())
			.eq(BaseGoodsTransportStor::getStorTypeNo, "200"));

		if (goodsTrans != null) {
			goodsTrans.setTransportNum1(multiply.toString());
			goodsTransportStorService.updateById(goodsTrans);
		}

		return Result.OK("操作成功!");
	}

	/**
	 * 通过ID删除
	 */
	@AutoLog(value = "物料供应商关系-通过ID删除")
	@ApiOperation(value = "物料供应商关系-通过ID删除", notes = "物料供应商关系-通过ID删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
		baseGoodsSupplyService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 * 批量删除
	 */
	@AutoLog(value = "物料供应商关系-批量删除")
	@ApiOperation(value = "物料供应商关系-批量删除", notes = "物料供应商关系-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
		this.baseGoodsSupplyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过ID查询
	 */
	@AutoLog(value = "物料供应商关系-通过ID查询")
	@ApiOperation(value = "物料供应商关系-通过ID查询", notes = "物料供应商关系-通过ID查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
		BaseGoodsSupply baseGoodsSupply = baseGoodsSupplyService.getById(id);
		if (baseGoodsSupply == null) {
			return Result.error(String.format("C065(02):ID[%s]未找到对应数据", id));
		}
		return Result.OK(baseGoodsSupply);
	}

	/**
	 * 导出excel
	 */
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, BaseGoodsSupply baseGoodsSupply) {
		return super.exportXls(request, baseGoodsSupply, BaseGoodsSupply.class, "物料供应商关系");
	}

	/**
	 * 通过excel导入数据
	 */
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, BaseGoodsSupply.class);
	}

}
