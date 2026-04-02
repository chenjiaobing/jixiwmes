package com.base.modules.wms.busi.controller;

import java.math.BigDecimal;
import java.util.*;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiMesJoinEpc;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.vo.SpsPlanReport;
import com.base.modules.wms.busi.service.IBusiMesJoinEpcService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.service.IConfWaveService;
import com.base.modules.wms.importpage.BusiPlanImportPage;
import com.base.modules.wms.sps.util.SpsGenerateUtil;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.base.modules.wms.busi.service.IBusiPlanService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 计划管理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="计划管理")
@RestController
@RequestMapping("/busi/busiPlan")
@Slf4j
public class BusiPlanController extends BaseController<BusiPlan, IBusiPlanService> {
	@Autowired
	private IBusiPlanService busiPlanService;
	@Autowired
	private WmsGenerateTaskUtil wmsGenerateTaskUtil;
	@Autowired
	private GenerateCodeUtil generateCodeUtil;
	@Autowired
	private IConfWaveService confWaveService;
	@Autowired
	private IBusiTaskImService taskImService;
	@Autowired
	private SpsGenerateUtil spsGenerateUtil;
	@Autowired
	private WmsRedisUtil wmsRedisUtil;
	@Autowired
	private IBusiMesJoinEpcService joinEpcService;
	@Autowired
	private IBusiMesJoinEpcService busiMesJoinEpcService;
	/**
	 * 分页列表查询
	 *
	 * @param busiPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计划管理-分页列表查询")
	@ApiOperation(value="计划管理-分页列表查询", notes="计划管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiPlan busiPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiPlan> queryWrapper = QueryGenerator.initQueryWrapper(busiPlan, req.getParameterMap());
		Page<BusiPlan> page = new Page<BusiPlan>(pageNo, pageSize);
		IPage<BusiPlan> pageList = busiPlanService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 * 分页列表查询
	 *
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计划管理-分页列表查询")
	@ApiOperation(value="计划管理-分页列表查询", notes="计划管理-分页列表查询")
	@GetMapping(value = "/listspsPlan")
	public Result<?> listspsPlan(@RequestParam(name="mesNo",required = false) String mesNo,
								 @RequestParam(name="vsn",required = false) String vsn,
								 @RequestParam(name="xqsj",required = false) String xqsj,
								 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								 HttpServletRequest req) {
		Page<SpsPlanReport> page = new Page<SpsPlanReport>(pageNo, pageSize);
		IPage<SpsPlanReport> pageList = busiPlanService.listspsPlan(page, mesNo,vsn,xqsj);
		return Result.OK(pageList);
	}

	/**
	 * 日计划
	 *
	 * @return
	 */
	@AutoLog(value = "日计划-统计")
	@ApiOperation(value="日计划-统计", notes="日计划-统计")
	@GetMapping(value = "/getStatusTotal")
	public Result<?> getStatusTotal() {
		Map<String,String> map = busiPlanService.getStatusTotal();
		if (map == null) {
			map = new HashMap<>();
			map.put(TASK_STATUS_WSC,"0");
			map.put(TASK_STATUS_YSX,"0");
			map.put(TASK_STATUS_YWC,"0");
			map.put(TASK_STATUS_YQX,"0");
		}
		return Result.OK(map);
	}

	/**
	 * 取消计划方法
	 * @param id 计划id
	 * @param cancelNum 取消数量
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计划管理-取消计划")
	@ApiOperation(value="计划管理-取消计划", notes="计划管理-取消计划")
	@GetMapping(value = "/cancelPlan")
	public Result<?> cancelPlan(@RequestParam(name="id") String id,
								   @RequestParam(name="cancelNum",required = false) Integer cancelNum,
								   HttpServletRequest req) {
		LambdaUpdateWrapper<BusiPlan> upPlan = new LambdaUpdateWrapper<>();
		upPlan.eq(BusiPlan::getId,id);
		upPlan.eq(BusiPlan::getStatus,"未上线");
		upPlan.set(BusiPlan::getStatus,TASK_DAYPLAN_STATUS_YQX);
		boolean flag = busiPlanService.update(upPlan);
		if (flag) {
			return Result.OK();
		}
		return Result.error("C099(01):计划管理-取消计划,[id:%s]操作失败",id);
	}
	/**
	 *   添加
	 *
	 * @param busiPlan
	 * @return
	 */
	@AutoLog(value = "计划管理-添加")
	@ApiOperation(value="计划管理-添加", notes="计划管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiPlan busiPlan) {
		String omNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_PLAN,busiPlan.getPlanType());
		busiPlan.setPlanNo(omNo);
		busiPlan.setStatus("未上线");
		busiPlanService.save(busiPlan);

		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiPlan
	 * @return
	 */
	@AutoLog(value = "计划管理-编辑")
	@ApiOperation(value="计划管理-编辑", notes="计划管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiPlan busiPlan) {
		String status = busiPlan.getStatus();

		String warehouseCode = busiPlan.getWarehouseCode();
		ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(warehouseCode);

		String msg = "";

//		if (BUSI_STATUS_ONE.equals(whControl.getIsActSps())){
//			Page<BusiMesJoinEpc> page = new Page<>(1,busiPlan.getTheNum().intValue());
//			LambdaQueryWrapper<BusiMesJoinEpc> qwPlanInfo = new LambdaQueryWrapper<>();
//			qwPlanInfo.eq(BusiMesJoinEpc::getAttr5,BUSI_PLAN_STATUS_WSC);
//			qwPlanInfo.eq(BusiMesJoinEpc::getMesNo,busiPlan.getMesNo());
//			qwPlanInfo.orderByAsc(BusiMesJoinEpc::getVin);
//			List<BusiMesJoinEpc> records = joinEpcService.page(page, qwPlanInfo).getRecords();
//
//			if (CollectionUtils.isEmpty(records) || records.size() < busiPlan.getTheNum().intValue()){
//				msg =  "请添加VIN";
//			}
//			if (StringUtils.isNotBlank(msg)){
//				return Result.error(msg);
//			}
//		}

		if (PLAN_STATUS_YSX.equals(status)){
			Date planTime = busiPlan.getPlanTime();
			LambdaUpdateWrapper<BusiTaskIm> upTask = new LambdaUpdateWrapper<>();
			upTask.eq(BusiTaskIm::getLinkId,busiPlan.getMesNo());
			upTask.eq(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
			upTask.set(BusiTaskIm::getWorkClassDate,planTime);
			taskImService.update(upTask);
			busiPlan.setTheNum(BigDecimal.ZERO);
		}else if (PLAN_STATUS_WSX.equals(status)){
			busiPlan.setPlanTime(new Date());
			busiPlan.setStatus(PLAN_STATUS_YSX);
			busiPlan.setAttr5(busiPlan.getTheNum().intValue()+"");

			int theNum = busiPlan.getTheNum().intValue();
//			if (BUSI_STATUS_ONE.equals(whControl.getIsActSps())){
//				spsGenerateUtil.generateOmByMesNo(busiPlan.getMesNo(), theNum);
//			}
		}else if (TASK_DAYPLAN_STATUS_YWC.equals(status)){
			busiPlan.setPlanTime(new Date());
			busiPlan.setStatus(PLAN_STATUS_YSX);

			int theNum = busiPlan.getTheNum().intValue();
//			if (BUSI_STATUS_ONE.equals(whControl.getIsActSps())){
//				spsGenerateUtil.generateOmByMesNo(busiPlan.getMesNo(), theNum);
//			}
		}

		busiPlanService.updateById(busiPlan);

		return Result.OK("编辑成功!");
	}


	/**
	 * 确认下线
	 * @param id 计划id
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计划管理-确认下线")
	@ApiOperation(value="计划管理-确认下线", notes="计划管理-确认下线")
	@GetMapping(value = "/confirmPlan")
	public Result<?> confirmPlan(@RequestParam(name="id") String id,
								HttpServletRequest req) {
		LambdaUpdateWrapper<BusiPlan> upPlan = new LambdaUpdateWrapper<>();
		upPlan.eq(BusiPlan::getId,id);
		upPlan.set(BusiPlan::getStatus,TASK_DAYPLAN_STATUS_YWC);
		boolean flag = busiPlanService.update(upPlan);
		if (flag) {
			return Result.OK();
		}
		return Result.error("C099(02):计划管理-确认下线,[id:%s]操作失败",id);
	}
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计划管理-通过id删除")
	@ApiOperation(value="计划管理-通过id删除", notes="计划管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiPlanService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "计划管理-批量删除")
	@ApiOperation(value="计划管理-批量删除", notes="计划管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计划管理-通过id查询")
	@ApiOperation(value="计划管理-通过id查询", notes="计划管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiPlan busiPlan = busiPlanService.getById(id);
		if(busiPlan==null) {
			return Result.error("C099(03):计划管理-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiPlan
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiPlan busiPlan) {
        return super.exportXls(request, busiPlan, BusiPlan.class, "计划管理");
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
//        return super.importExcel(request, response, BusiPlan.class);


		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiPlanImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiPlanImportPage.class, params);
				List<BusiPlan> listsave = new ArrayList<>();
				long start = System.currentTimeMillis();
				for (BusiPlanImportPage baseBinImportPage : list) {
					BusiPlan save = new BusiPlan();
					BeanUtils.copyProperties(baseBinImportPage,save);
					listsave.add(save);

				}
				busiPlanService.saveBatch(listsave);
				log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				return Result.ok("文件导入成功！数据行数：" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C099(04):文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C099(05):文件导入失败！");

    }

}
