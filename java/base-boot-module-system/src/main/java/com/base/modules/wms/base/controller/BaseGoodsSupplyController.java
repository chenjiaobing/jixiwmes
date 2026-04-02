package com.base.modules.wms.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.aspect.annotation.PermissionData;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseGoodsSupplyService;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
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
 * @Description: base_goods_supply
 * @Author: base-boot
 * @Date:   2022-05-12
 * @Version: V1.0
 */
@Api(tags="base_goods_supply")
@RestController
@RequestMapping("/base/baseGoodsSupply")
@Slf4j
public class BaseGoodsSupplyController extends BaseController<BaseGoodsSupply, IBaseGoodsSupplyService> {
	@Autowired
	private IBaseGoodsSupplyService baseGoodsSupplyService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsCheckUtil wmsCheckUtil;
	 @Autowired
	 private WmsGoodsUtil wmsGoodsUtil;
	 @Autowired
	 private IBaseGoodsTransportStorService goodsTransportStorService;
	/**
	 * 分页列表查询
	 *
	 * @param baseGoodsSupply
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-分页列表查询")
	@ApiOperation(value="base_goods_supply-分页列表查询", notes="base_goods_supply-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent="wms/base/BaseGoodsSupplyList")
	public Result<?> queryPageList(BaseGoodsSupply baseGoodsSupply,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseGoodsSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseGoodsSupply, req.getParameterMap());

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		//数据隔离 一对多  多供应商-多仓库
		if (StringUtil.isNotEmpty(login.getWarehouseCodes())){
			queryWrapper.in("warehouse_code",login.getWarehouseCodes().split(","));
		}
		if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
			queryWrapper.in("supply_no", login.getSupplierCodes().split(","));
		}

		Page<BaseGoodsSupply> page = new Page<>(pageNo, pageSize);
		IPage<BaseGoodsSupply> pageList = baseGoodsSupplyService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseGoodsSupply
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-添加")
	@ApiOperation(value="base_goods_supply-添加", notes="base_goods_supply-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseGoodsSupply baseGoodsSupply) {
		String materialCode = baseGoodsSupply.getMaterialCode();
		String supplyNo = baseGoodsSupply.getSupplyNo();
		String warehouseCode = baseGoodsSupply.getWarehouseCode();

		BaseGoodsSupply goodsSupply = baseGoodsSupplyService.getUniqueGoodsSupply(warehouseCode,supplyNo,materialCode);
		if (goodsSupply == null) {
			baseGoodsSupplyService.save(baseGoodsSupply);
		}else{
			return Result.error("C065(01):[warehouseCode:%s,supplyNo:%s,materialCode:%s]仓库物料供应商已存在！",warehouseCode,supplyNo,materialCode);
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseGoodsSupply
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-编辑")
	@ApiOperation(value="base_goods_supply-编辑", notes="base_goods_supply-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseGoodsSupply baseGoodsSupply) {
		baseGoodsSupplyService.updateById(baseGoodsSupply);
		BigDecimal dmNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getDmNum())?baseGoodsSupply.getDmNum():"1");
		BigDecimal dmBoxNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getDmBoxNum())?baseGoodsSupply.getDmBoxNum():"1");
		BigDecimal eachDBoxNum = new BigDecimal(StringUtils.isNotBlank(baseGoodsSupply.getEachDBoxNum())?baseGoodsSupply.getEachDBoxNum():"1");
		BigDecimal multiply = dmNum.multiply(dmBoxNum).multiply(eachDBoxNum);
		BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(baseGoodsSupply.getWarehouseCode(), baseGoodsSupply.getMaterialCode(), baseGoodsSupply.getSupplyNo(), "200");
		goodsTrans.setTransportNum1(multiply.toString());
		goodsTransportStorService.updateById(goodsTrans);
		return Result.OK("操作成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-通过id删除")
	@ApiOperation(value="base_goods_supply-通过id删除", notes="base_goods_supply-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseGoodsSupplyService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-批量删除")
	@ApiOperation(value="base_goods_supply-批量删除", notes="base_goods_supply-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseGoodsSupplyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_goods_supply-通过id查询")
	@ApiOperation(value="base_goods_supply-通过id查询", notes="base_goods_supply-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseGoodsSupply baseGoodsSupply = baseGoodsSupplyService.getById(id);
		if(baseGoodsSupply==null) {
			return Result.error("C065(02):[id:%s]未找到对应数据",id);
		}
		return Result.OK(baseGoodsSupply);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseGoodsSupply
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseGoodsSupply baseGoodsSupply) {
        return super.exportXls(request, baseGoodsSupply, BaseGoodsSupply.class, "base_goods_supply");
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
        return super.importExcel(request, response, BaseGoodsSupply.class);
    }

}
