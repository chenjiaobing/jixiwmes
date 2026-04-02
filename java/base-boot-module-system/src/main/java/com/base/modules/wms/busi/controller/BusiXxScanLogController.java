package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.busi.entity.BusiXxScanLog;
import com.base.modules.wms.busi.service.IBusiXxScanLogService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 下线扫描表
 * @Author: base-boot
 * @Date:   2022-06-27
 * @Version: V1.0
 */
@Api(tags="下线扫描表")
@RestController
@RequestMapping("/busi/busiXxScanLog")
@Slf4j
public class BusiXxScanLogController extends BaseController<BusiXxScanLog, IBusiXxScanLogService> {
	@Autowired
	private IBusiXxScanLogService busiXxScanLogService;
	 @Autowired
	 private IBusiStockService stockService;
	 @Autowired
	 private IBusiStockWvService stockWvService;
	 @Autowired
	 private IBusiWorkInfoService workInfoService;
	 @Autowired
	 private IBaseGoodsService goodsService;

	/**
	 * 分页列表查询
	 *
	 * @param busiXxScanLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "下线扫描表-分页列表查询")
	@ApiOperation(value="下线扫描表-分页列表查询", notes="下线扫描表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiXxScanLog busiXxScanLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiXxScanLog> queryWrapper = QueryGenerator.initQueryWrapper(busiXxScanLog, req.getParameterMap());
		Page<BusiXxScanLog> page = new Page<BusiXxScanLog>(pageNo, pageSize);
		IPage<BusiXxScanLog> pageList = busiXxScanLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiXxScanLog
	 * @return
	 */
	@AutoLog(value = "分装下线扫描表-添加")
	@ApiOperation(value="分装下线扫描表-添加", notes="分装下线扫描表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiXxScanLog busiXxScanLog) {
		stockService.updateXbStock(busiXxScanLog);
		busiXxScanLogService.save(busiXxScanLog);
		return Result.OK("添加成功！");
	}


	 /**
	  *   添加
	  *
	  * @param busiXxScanLog
	  * @return
	  */
	 @AutoLog(value = "下线扫描表-添加")
	 @ApiOperation(value="下线扫描表-添加", notes="下线扫描表-添加")
	 @PostMapping(value = "/addFzXxScan")
	 public Result<?> addXxScan(@RequestBody BusiXxScanLog busiXxScanLog) {

		 LambdaQueryWrapper<BusiXxScanLog> qwXxScan = new LambdaQueryWrapper<>();
		 qwXxScan.eq(BusiXxScanLog::getWorkNo,busiXxScanLog.getWorkNo());
		 qwXxScan.eq(BusiXxScanLog::getStackNo,busiXxScanLog.getStackNo());
		 BusiXxScanLog xxScanLog = busiXxScanLogService.getOne(qwXxScan, false);


		 String workNo = busiXxScanLog.getWorkNo();
		 String stackNo = busiXxScanLog.getStackNo();
		 List<BusiWorkInfo> workInfos = workInfoService.selectByMainId(workNo);

		 if (!CollectionUtils.isEmpty(workInfos)){
			 if (xxScanLog == null) {
				 busiXxScanLog.setScanType(CommonConstant.XX_SCAN_TYPE_FZXX);
				 busiXxScanLog.setRemark("确认加工单");
				 busiXxScanLogService.save(busiXxScanLog);
			 }
			 // 通过托盘码查询当前托盘上的物料，匹配加工物料
			 LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
			 qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
			 qwStockWv.eq(BusiStockWv::getStorageType,CommonConstant.STOCK_STATUS_ZY);
			 qwStockWv.gt(BusiStockWv::getStockNum,0);
			 List<BusiStockWv> list = stockWvService.list(qwStockWv);

			 if (!CollectionUtils.isEmpty(list)){
				 // 根据物料件号区分
				 Map<String, List<BusiStockWv>> stockMap = list.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode()+"-"+item.getSupplierCode(), Collectors.toList()));
				 for (Map.Entry<String, List<BusiStockWv>> entry : stockMap.entrySet()) {
					 String materialCode = entry.getKey();
					 for (BusiWorkInfo workInfo : workInfos) {
						 if ("1".equals(workInfo.getAttr5())){
							 continue;
						 }
						 if (materialCode.equals(workInfo.getMaterialCode()+"-"+workInfo.getSupplierCode())){
							 workInfo.setAttr5("1");
							 workInfoService.updateById(workInfo);
						 }
					 }

				 }
			 }else{
				 BaseGoods goods = goodsService.getByGoodsNo(stackNo);
				 if (goods == null){
					 return Result.error("C137(01):[stackNo:%s]未找到对应数据！",stackNo);
				 }
				 for (BusiWorkInfo workInfo : workInfos) {
					 if ("1".equals(workInfo.getAttr5())){
						 continue;
					 }
					 if (stackNo.equals(workInfo.getMaterialCode())){
						 workInfo.setAttr5("1");
						 workInfoService.updateById(workInfo);
					 }
				 }
			 }


			 return Result.OK(workInfos);
		 }else{
			 return Result.error("C137(02):[workNo:%s]未找到对应数据！",workNo);
		 }
	 }

	 /**
	 *  编辑
	 *
	 * @param busiXxScanLog
	 * @return
	 */
	@AutoLog(value = "下线扫描表-编辑")
	@ApiOperation(value="下线扫描表-编辑", notes="下线扫描表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiXxScanLog busiXxScanLog) {
		busiXxScanLogService.updateById(busiXxScanLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "下线扫描表-通过id删除")
	@ApiOperation(value="下线扫描表-通过id删除", notes="下线扫描表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiXxScanLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "下线扫描表-批量删除")
	@ApiOperation(value="下线扫描表-批量删除", notes="下线扫描表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiXxScanLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "下线扫描表-通过id查询")
	@ApiOperation(value="下线扫描表-通过id查询", notes="下线扫描表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiXxScanLog busiXxScanLog = busiXxScanLogService.getById(id);
		if(busiXxScanLog==null) {
			return Result.error("C137(03):[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiXxScanLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiXxScanLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiXxScanLog busiXxScanLog) {
        return super.exportXls(request, busiXxScanLog, BusiXxScanLog.class, "下线扫描表");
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
        return super.importExcel(request, response, BusiXxScanLog.class);
    }

}
