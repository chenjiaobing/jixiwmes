package com.base.modules.wms.busi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseYukuConf;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseYukuConfService;
import com.base.modules.wms.busi.entity.BusiCarSeq;
import com.base.modules.wms.busi.entity.BusiIm;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiCarSeqService;
import com.base.modules.wms.busi.service.IBusiImInfoService;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.util.WmsCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 车辆排队表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="车辆排队表")
@RestController
@RequestMapping("/busi/busiCarSeq")
@Slf4j
public class BusiCarSeqController extends BaseController<BusiCarSeq, IBusiCarSeqService> {
	@Autowired
	private IBusiCarSeqService busiCarSeqService;
	@Autowired
	private IBusiTaskImService taskImService;

	@Autowired
	private IBusiImService imService;
	@Autowired
	private IBusiImInfoService imInfoService;
	@Autowired
	private IBaseYukuConfService yukuConfService;

	@Autowired
	private IBaseBinService binService;

	@Autowired
	private WmsCheckUtil wmsCheckUtil;
	@Autowired
	private RedisUtil redisUtil;
	/**
	 * 分页列表查询
	 *
	 * @param busiCarSeq
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "车辆排队表-分页列表查询")
	@ApiOperation(value="车辆排队表-分页列表查询", notes="车辆排队表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiCarSeq busiCarSeq,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiCarSeq> queryWrapper = QueryGenerator.initQueryWrapper(busiCarSeq, req.getParameterMap());

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		//数据隔离 一对多  多供应商-多仓库

		if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
			queryWrapper.in("supplier_code", login.getSupplierCodes().split(","));
		}
//		queryWrapper.last("ORDER BY cast(priority as  DECIMAL (10, 0)) DESC");
		if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
				CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
		){
			queryWrapper.orderByDesc("right('0000'+priority,4)");
			queryWrapper.orderByAsc("ISNULL(CHECK_TIME,GETDATE())");
		}else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
			queryWrapper.orderByDesc("LPAD(priority,4,0)");
			queryWrapper.orderByAsc("IFNULL(CHECK_TIME,NOW())");

		}
		Page<BusiCarSeq> page = new Page<BusiCarSeq>(pageNo, pageSize);
		IPage<BusiCarSeq> pageList = busiCarSeqService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiCarSeq
	 * @return
	 */
	@AutoLog(value = "车辆排队表-添加")
	@ApiOperation(value="车辆排队表-添加", notes="车辆排队表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiCarSeq busiCarSeq) {
		busiCarSeqService.save(busiCarSeq);
		return Result.OK("添加成功！");
	}



	/**
	 * 车辆排队
	 *
	 * @return
	 */
	@AutoLog(value = "车辆排队-统计")
	@ApiOperation(value="车辆排队-统计", notes="车辆排队-统计")
	@GetMapping(value = "/getStatusTotal")
	public Result<?> getStatusTotal() {
		Map<String,String> map = busiCarSeqService.getStatusTotal();
		if (map == null) {
			map = new HashMap<>();
			map.put("zts","0");
			map.put("pdz","0");
			map.put("yrc","0");
			map.put("xhz","0");
			map.put("ylc","0");
		}
		return Result.OK(map);
	}

	/**
	 *  编辑
	 *
	 * @param busiCarSeq
	 * @return
	 */
	@AutoLog(value = "车辆排队表-编辑")
	@ApiOperation(value="车辆排队表-编辑", notes="车辆排队表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiCarSeq busiCarSeq) {
		busiCarSeqService.updateById(busiCarSeq);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "车辆排队表-通过id删除")
	@ApiOperation(value="车辆排队表-通过id删除", notes="车辆排队表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiCarSeqService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "车辆排队表-批量删除")
	@ApiOperation(value="车辆排队表-批量删除", notes="车辆排队表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiCarSeqService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "车辆排队表-通过id查询")
	@ApiOperation(value="车辆排队表-通过id查询", notes="车辆排队表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiCarSeq busiCarSeq = busiCarSeqService.getById(id);
		if(busiCarSeq==null) {
			return Result.error("C089(01):车辆排队表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiCarSeq);
	}

	 /**
	  * 通过id查询
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "更改车辆排队状态")
	 @ApiOperation(value="更改车辆排队状态", notes="更改车辆排队状态")
	 @GetMapping(value = "/changeStatusById")
	 public Result<?> changeStatusId(@RequestParam(name="id",required=true) String id,
									 @RequestParam(name="status",required=true) String status,
									 @RequestParam(name="binNo",required=false) String binNo,
									 @RequestParam(name="carNo",required=false) String carNo,
									 @RequestParam(name="driver",required=false) String driver,
									 @RequestParam(name="driverTel",required=false) String driverTel) {
		 BusiCarSeq busiCarSeq = busiCarSeqService.getById(id);
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 if(busiCarSeq==null) {
			 return Result.error("C089(02):更改车辆排队状态,[id:%s]未找到对应数据",id);
		 }

		 String key = "WMS:CARRC:"+id;
		 if (redisUtil.hasKey(key)){
			 return Result.error("C089(03):更改车辆排队状态,[id:%s]车辆状态更新中！",id);
		 }else{
			 redisUtil.set(key,"1",60*60);
		 }

		 try {
			 if (TASK_DAYPLAN_STATUS_YQX.equals(busiCarSeq.getOrderStatus())){
				 return Result.error("C089(04):更改车辆排队状态,[id:%s]入库预约已取消！",id);
			 }
			 if ("已离厂".equals(busiCarSeq.getOrderStatus())){
				 return Result.error("C089(05):更改车辆排队状态,[id:%s]入库预约已完成！",id);
			 }
			 busiCarSeq.setOrderStatus(status);
//		 排队中	排队中	编辑删除
//		 已入厂	已入厂	编辑删除
//		 在途	在途	编辑删除
//		 卸货中	卸货中	编辑删除
//		 已离厂	已离厂	编辑删除
			 // 更新入库表
			 String linkNo = busiCarSeq.getLinkNo();
			 BusiIm im = imService.getByImNo(linkNo);
			 if(BUSI_CAR_STATUS_PDZ.equals(status)){
				 busiCarSeq.setCheckUser(login.getWorkNo());
				 busiCarSeq.setCheckTime(now());
				 busiCarSeq.setCarNo(carNo);
				 busiCarSeq.setDriver(driver);
				 busiCarSeq.setDriverTel(driverTel);
				 im.setActTime(new Date());
				 im.setCarNo(carNo);
				 im.setDriver(driver);
				 im.setDriverTel(driverTel);
				 imService.updateById(im);

				 LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
				 qwImInfo.eq(BusiImInfo::getImNo,im.getImNo());
				 List<BusiImInfo> imInfos = imInfoService.list(qwImInfo);

				 if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())) {
					 for (BusiImInfo imInfo : imInfos) {
						 BigDecimal planNum = imInfo.getPlanNum();
						 // 车辆入场更新越库任务优先级
						 // 根据当前任务的目标存储类型查找越库任务
						 List<BusiTaskIm> taskYuekus = taskImService.getYuekuListByGoodsNo(imInfo.getMaterialCode(),imInfo.getSupplierCode(), im.getWarehouseCode());
						 for (BusiTaskIm yueku : taskYuekus) {
							 BaseYukuConf yukuConf = null;
							 try{
								 yukuConf = yukuConfService.getYukuConf(yueku.getLinkNo());
							 }catch (Exception e){
								 e.printStackTrace();
							 }

							 if (yukuConf == null) {
								 return Result.error("C089(06):更改车辆排队状态,未找到越库任务配置");
							 }
							 String priority = StringUtils.isNotBlank(yukuConf.getPriority()) ? yukuConf.getPriority() : "0";
							 String priority1 = StringUtils.isNotBlank(yueku.getPriority()) ? yueku.getPriority() : "0";

							 if (Integer.parseInt(priority) > Integer.parseInt(priority1)){
								 busiCarSeq.setPriority(priority);
								 yueku.setPriority(yukuConf.getPriority());
								 taskImService.updateById(yueku);
							 }else{
								 busiCarSeq.setPriority(priority1);
							 }

							 BigDecimal yksl = yueku.getTaskNum().subtract(yueku.getCompleteNum());
							 if (planNum.compareTo(yksl) > 0){
								 planNum = planNum.subtract(yksl);
							 }else{
								 break;
							 }
						 }
					 }
				 }
			 }
			 if(BUSI_CAR_STATUS_YRC.equals(status)){
				 BaseBin bin = binService.getByBinNoOrRfid(binNo);
				 if (bin == null) {
					 throw new JeecgBootException("月台不存在!");
				 }
				 im.setPlatformCode(bin.getGoodsStorTypeNo());
				 im.setStatus("卸货中");
				 im.setRcTime(new Date());
				 imService.updateById(im);
				 // 车辆入厂同时生成收货任务
				 if (!BUSI_DEFAULT_STATUS_1.equals(im.getIsGenerate()) && !TASK_DAYPLAN_STATUS_YQX.equals(im.getStatus())){
					 long millis_begin = DateUtils.getMillis();
					 log.info(String.format(" 开始生成收货任务  时间:%s  单号:%s", millis_begin,im.getImNo()));
					 imService.genall(im.getImNo());
					 long millis_end = DateUtils.getMillis();
					 log.info(String.format(" 生成收货任务结束  耗时:%s  单号:%s", millis_begin,im.getImNo()));
				 }

				 try {
					 long millis_begin = DateUtils.getMillis();
					 log.info(String.format(" 开始生成理货任务  时间:%s", millis_begin));
					 // 收货前生成理货任务
	//				 yikuService.generateTaskYikuByImNo(linkNo);
					 long millis_end = DateUtils.getMillis();
					 log.info(String.format(" 生成收货理货结束  耗时:%s", millis_end-millis_begin));
				 } catch (Exception e) {
					 e.printStackTrace();
				 }
				 // 入厂后更新任务状态
				 LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
				 qwTask.eq(BusiTaskIm::getLinkNo,linkNo);
				 qwTask.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
				 qwTask.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_NARU);
				 List<BusiTaskIm> taskIms = taskImService.list(qwTask);

				 if (taskIms == null || taskIms.size() == 0) {
					 return Result.error("C089(07):更改车辆排队状态,[linkNo:%s]未找到收货任务",linkNo);
				 }

				 // 车辆入场更新越库任务优先级
				 for (BusiTaskIm taskIm : taskIms) {
					 taskIm.setImDate(DateUtils.getDate("yyyy-MM-dd"));
					 taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YRC);

					 // 更新收货任务的目标储位和源储位
					 taskIm.setTarType(bin.getGoodsStorTypeNo());
					 taskIm.setTarStorage(bin.getBinNo());
					 taskImService.updateById(taskIm);

				 }

				 busiCarSeq.setPlatformCode(bin.getGoodsStorTypeNo());
				 busiCarSeq.setPlatform(bin.getBinNo());
				 imInfoService.updateImSta(im.getImNo(),"Y");//状态改为Y理货才有数据
				 //入厂状态回传OMS
				 imInfoService.updateState(busiCarSeq.getImNos());
				 imInfoService.saveState(busiCarSeq.getLinkNo(),busiCarSeq.getImNos());
			 }
			 if(BUSI_CAR_STATUS_YLC.equals(status)){
				 busiCarSeq.setActLeaveTime(now());
			 }
			 busiCarSeqService.updateById(busiCarSeq);
		 } catch (Exception e) {
			 throw new RuntimeException(e);
		 } finally {
			 redisUtil.del(key);
		 }
		 return Result.OK(busiCarSeq);
	 }



    /**
    * 导出excel
    *
    * @param request
    * @param busiCarSeq
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiCarSeq busiCarSeq) {
        return super.exportXls(request, busiCarSeq, BusiCarSeq.class, "车辆排队表");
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
        return super.importExcel(request, response, BusiCarSeq.class);
    }

}
