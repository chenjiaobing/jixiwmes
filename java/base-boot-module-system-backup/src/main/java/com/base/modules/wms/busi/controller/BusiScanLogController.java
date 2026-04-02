package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IWmsPdaService;
import org.apache.commons.lang.StringUtils;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.base.modules.wms.busi.service.IBusiScanLogService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 硬件扫描记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="硬件扫描记录表")
@RestController
@RequestMapping("/busi/busiScanLog")
@Slf4j
public class BusiScanLogController extends BaseController<BusiScanLog, IBusiScanLogService> {
	@Autowired
	private IBusiScanLogService busiScanLogService;
	@Autowired
	private IBusiStockService stockService;
	@Autowired
	private ISysDictService dictService;
	@Autowired
	private IBaseContainerTypeService containerTypeService;
	 @Autowired
	 private IWmsPdaService wmsPdaService;

	/**
	 * 分页列表查询
	 *
	 * @param busiScanLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-分页列表查询")
	@ApiOperation(value="硬件扫描记录表-分页列表查询", notes="硬件扫描记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiScanLog busiScanLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiScanLog> queryWrapper = QueryGenerator.initQueryWrapper(busiScanLog, req.getParameterMap());
		Page<BusiScanLog> page = new Page<BusiScanLog>(pageNo, pageSize);
		IPage<BusiScanLog> pageList = busiScanLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiScanLog
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-添加")
	@ApiOperation(value="硬件扫描记录表-添加", notes="硬件扫描记录表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiScanLog busiScanLog) {
		// 下线扫描同时更新线边库存
		busiScanLogService.save(busiScanLog);

		return Result.OK("添加成功！");
	}

	 /**
	  *   添加
	  *
	  * @param busiScanLog
	  * @return
	  */
	 @AutoLog(value = "硬件扫描记录表-添加")
	 @ApiOperation(value="硬件扫描记录表-添加", notes="硬件扫描记录表-添加")
	 @PostMapping(value = "/addScan")
	 public Result<?> addScan(@RequestBody BusiScanLog busiScanLog) {
		 // 下线扫描同时更新线边库存
//		stockService.updateXbStock(busiScanLog);

		 String attr2 = busiScanLog.getAttr2();
		 if (StringUtils.isBlank(attr2)){
			 attr2 = CommonConstant.BUSI_SCAN_TYPE_DEFAULT_PATH;
		 }
		 String scanType = dictService.queryDictTextByKey(CommonConstant.BUSI_SCAN_TYPE_DICT_LJLX,attr2);
		 if (StringUtils.isBlank(scanType)){
			 scanType = CommonConstant.BUSI_SCAN_TYPE_DEFAULT;
		 }
		 busiScanLog.setMarkType("rfid");
		 busiScanLog.setScanType(scanType);
		 busiScanLogService.save(busiScanLog);

		 return Result.OK("添加成功！");
	 }


	 /**
	  *   添加
	  *
	  * @param busiScanLog
	  * @return
	  */
	 @AutoLog(value = "PDA硬件扫描页面-添加")
	 @ApiOperation(value="PDA硬件扫描页面-添加", notes="PDA硬件扫描页面-添加")
	 @PostMapping(value = "/addScanComm")
	 public Result<?> addScanComm(@RequestBody BusiScanLog busiScanLog) {

		 busiScanLogService.save(busiScanLog);
		 if (CommonConstant.BUSI_SCAN_TYPE_SJBD.equals(busiScanLog.getScanType())){
			 String markType = busiScanLog.getMarkType();
			 return wmsPdaService.checkByStackNoOrSave(busiScanLog.getMarkNo(),null,markType);
		 }
		 return Result.OK("添加成功！");
	 }

	/**
	 *  编辑
	 *
	 * @param busiScanLog
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-编辑")
	@ApiOperation(value="硬件扫描记录表-编辑", notes="硬件扫描记录表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiScanLog busiScanLog) {
		busiScanLogService.updateById(busiScanLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-通过id删除")
	@ApiOperation(value="硬件扫描记录表-通过id删除", notes="硬件扫描记录表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiScanLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-批量删除")
	@ApiOperation(value="硬件扫描记录表-批量删除", notes="硬件扫描记录表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiScanLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "硬件扫描记录表-通过id查询")
	@ApiOperation(value="硬件扫描记录表-通过id查询", notes="硬件扫描记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiScanLog busiScanLog = busiScanLogService.getById(id);
		if(busiScanLog==null) {
			return Result.error("C105(01):硬件扫描记录表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiScanLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiScanLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiScanLog busiScanLog) {
        return super.exportXls(request, busiScanLog, BusiScanLog.class, "硬件扫描记录表");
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
        return super.importExcel(request, response, BusiScanLog.class);
    }

}
