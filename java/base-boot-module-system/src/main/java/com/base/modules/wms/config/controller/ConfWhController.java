package com.base.modules.wms.config.controller;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @Description: 配置表-组织定义-仓库
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Api(tags="配置表-组织定义-仓库")
@RestController
@RequestMapping("/wmsConfig/confWh")
@Slf4j
public class ConfWhController extends BaseController<ConfWh, IConfWhService> {
	@Autowired
	private IConfWhService confWhService;

	@Autowired
	private IConfStorTypeService confStorTypeService;

	@Autowired
	private IBaseBinService baseBinService;

	@Autowired
	private IBusiStockService busiStockService;

	/**
	 * 分页列表查询
	 *
	 * @param confWh
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-分页列表查询")
	@ApiOperation(value="配置表-组织定义-仓库-分页列表查询", notes="配置表-组织定义-仓库-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ConfWh confWh,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ConfWh> queryWrapper = QueryGenerator.initQueryWrapper(confWh, req.getParameterMap());
		Page<ConfWh> page = new Page<ConfWh>(pageNo, pageSize);
		IPage<ConfWh> pageList = confWhService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param confWh
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-添加")
	@ApiOperation(value="配置表-组织定义-仓库-添加", notes="配置表-组织定义-仓库-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ConfWh confWh) {
		confWhService.save(confWh);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param confWh
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-编辑")
	@ApiOperation(value="配置表-组织定义-仓库-编辑", notes="配置表-组织定义-仓库-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ConfWh confWh) {
		confWhService.updateById(confWh);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-通过id删除")
	@ApiOperation(value="配置表-组织定义-仓库-通过id删除", notes="配置表-组织定义-仓库-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		confWhService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-批量删除")
	@ApiOperation(value="配置表-组织定义-仓库-批量删除", notes="配置表-组织定义-仓库-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.confWhService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "配置表-组织定义-仓库-通过id查询")
	@ApiOperation(value="配置表-组织定义-仓库-通过id查询", notes="配置表-组织定义-仓库-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ConfWh confWh = confWhService.getById(id);
		if(confWh==null) {
			return Result.error("C171(01):配置表-组织定义-仓库,[id:%s]未找到对应数据",id);
		}
		return Result.OK(confWh);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param confWh
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConfWh confWh) {
        return super.exportXls(request, confWh, ConfWh.class, "配置表-组织定义-仓库");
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
        return super.importExcel(request, response, ConfWh.class);
    }

	 /**
	  * 3D仓库数据
	  * @param warehouseCode
	  * @return
	  */
	 @AutoLog(value = "3D仓库数据")
	 @ApiOperation(value="3D仓库数据", notes="3D仓库数据")
	 @GetMapping(value = "/list3D")
	 public Result<?> list3D(@RequestParam(name="warehouseCode",required=true) String warehouseCode) {

	 	 HashMap<String, Object> map = new HashMap<>();
		 List<ConfWh> confWhs = confWhService.lambdaQuery().eq(ConfWh::getWarehouseCode, warehouseCode).list();
		 Assert.notEmpty(confWhs,"仓库不存在");
		 ConfWh confWh = confWhs.get(0);
		 map.put("confwh",confWh);

		 List<ConfStorType> storTypes = confStorTypeService.lambdaQuery().eq(ConfStorType::getWarehouseCode, warehouseCode).list();
		 map.put("storTypes",storTypes);

		 List<BaseBin> baseBins = baseBinService.lambdaQuery().eq(BaseBin::getWarehouseCode, warehouseCode).list();
		 map.put("baseBins",baseBins);

		 List<BusiStock> busiStocks = busiStockService.lambdaQuery().eq(BusiStock::getWarehouseCode, warehouseCode).list();
		 map.put("busiStocks",busiStocks);

		 return Result.OK(map);
	 }


	/**
	 * oms根据编号查找仓库
	 * @param warehouseCode
	 * @return
	 */
	@GetMapping(value = "/listConfWh")
	public Result<?> listBaseSupply(@RequestParam(name="warehouseCode", defaultValue="1") String warehouseCode) {
		LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
		qw.eq(ConfWh::getWarehouseCode,warehouseCode);
		List<ConfWh> list = confWhService.list(qw);
		Assert.notEmpty(list,"查无此仓库");
		return Result.OK(list.get(0));
	}

}
