package com.base.boot.basecloud.wms.inbound.controller;

import java.math.BigDecimal;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.boot.basecloud.wms.inbound.entity.BusiStock;
import com.base.boot.basecloud.wms.inbound.entity.BusiTaskIm;
import com.base.boot.basecloud.wms.inbound.service.IBusiStockService;
import com.base.boot.basecloud.wms.inbound.service.IBusiTaskImService;
import com.base.boot.basecloud.wms.inbound.service.IBusiUnnormalService;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsStockUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.boot.basecloud.wms.inbound.entity.BusiShouhuoConfirm;
import com.base.boot.basecloud.wms.inbound.service.IBusiShouhuoConfirmService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 收货确认表
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
@Api(tags="收货确认表")
@RestController
@RequestMapping("/busi/busiShouhuoConfirm")
@Slf4j
public class BusiShouhuoConfirmController extends BaseController<BusiShouhuoConfirm, IBusiShouhuoConfirmService> {
	@Autowired
	private IBusiShouhuoConfirmService busiShouhuoConfirmService;
	@Autowired
	private IBusiUnnormalService unnormalService;
	@Autowired
	private IBusiTaskImService busiTaskImService;
	@Autowired
	private IBusiStockWvService busiStockWvService;
	@Autowired
	private IBusiStockService busiStockService;
	@Autowired
	private RedisUtil redisUtil;

	/**
	 * 分页列表查询
	 *
	 * @param busiShouhuoConfirm
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "收货确认表-分页列表查询")
	@ApiOperation(value="收货确认表-分页列表查询", notes="收货确认表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiShouhuoConfirm busiShouhuoConfirm,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiShouhuoConfirm> queryWrapper = QueryGenerator.initQueryWrapper(busiShouhuoConfirm, req.getParameterMap());
		Page<BusiShouhuoConfirm> page = new Page<BusiShouhuoConfirm>(pageNo, pageSize);
		IPage<BusiShouhuoConfirm> pageList = busiShouhuoConfirmService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 分页列表查询
	  *
	  * @param busiShouhuoConfirm
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "收货确认表-分页列表查询")
	 @ApiOperation(value="收货确认表-分页列表查询", notes="收货确认表-分页列表查询")
	 @GetMapping(value = "/listPage")
	 public Result<?> listPage(BusiShouhuoConfirm busiShouhuoConfirm,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 String attr1 = busiShouhuoConfirm.getAttr1();
		 busiShouhuoConfirm.setAttr1(null);
		 QueryWrapper<BusiShouhuoConfirm> queryWrapper = QueryGenerator.initQueryWrapper(busiShouhuoConfirm, req.getParameterMap());
		 if (StringUtils.isNotBlank(attr1)) {
			 queryWrapper.like("tar_storage",attr1).or().like("stack_no",attr1)
					 .or().like("material_code",attr1);
		 }
		 queryWrapper.lambda().eq(BusiShouhuoConfirm::getOperUser,sysUser.getWorkNo());
		 Page<BusiShouhuoConfirm> page = new Page<BusiShouhuoConfirm>(pageNo, pageSize);
		 IPage<BusiShouhuoConfirm> pageList = busiShouhuoConfirmService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	 /**
	  * 交接单统计 已确认未确认
	  *
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "交接单统计-已确认未确认")
	 @ApiOperation(value="交接单统计-已确认未确认", notes="交接单统计-已确认未确认")
	 @GetMapping(value = "/getJjdTotalNum")
	 public Result<?> getJjdTotalNum(HttpServletRequest req) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 Map<String,String> map = busiShouhuoConfirmService.getJjdTotalNum(sysUser.getWorkNo());
		 if (CollectionUtils.isEmpty(map)){
			 map = new HashMap<>();
			 map.put("yqrNum","0");
			 map.put("wqrNum","0");
		 }
		 return Result.OK(map);
	 }
	/**
	 *   添加
	 *
	 * @param busiShouhuoConfirm
	 * @return
	 */
	@AutoLog(value = "收货确认表-添加")
	@ApiOperation(value="收货确认表-添加", notes="收货确认表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiShouhuoConfirm busiShouhuoConfirm) {
		busiShouhuoConfirmService.save(busiShouhuoConfirm);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiShouhuoConfirm
	 * @return
	 */
	@AutoLog(value = "收货确认表-编辑")
	@ApiOperation(value="收货确认表-编辑", notes="收货确认表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiShouhuoConfirm busiShouhuoConfirm) {
		busiShouhuoConfirmService.updateById(busiShouhuoConfirm);
		return Result.OK("编辑成功!");
	}


	 /**
	  *  编辑
	  *
	  * @param busiShouhuoConfirm
	  * @return
	  */
	 @AutoLog(value = "收货确认表-编辑")
	 @ApiOperation(value="收货确认表-编辑", notes="收货确认表-编辑")
	 @PutMapping(value = "/fulfil")
	 public Result<?> fulfil(@RequestBody BusiShouhuoConfirm busiShouhuoConfirm) {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 String workNo = login.getWorkNo();
		 if (redisUtil.hasKey(busiShouhuoConfirm.getLinkNo())){
			 return Result.OK("收货完成");
		 }
		 redisUtil.set(busiShouhuoConfirm.getLinkNo(),"1",10);

		 String attr2 = busiShouhuoConfirm.getAttr2();
		 if (BUSI_STATUS_ONE.equals(attr2)) {
			 String linkNo = busiShouhuoConfirm.getLinkNo();
			 String lineItemNo = busiShouhuoConfirm.getLinkLineItemNo();
			 LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
			 qwTaskIm.eq(BusiTaskIm::getLinkNo,linkNo);
			 qwTaskIm.eq(BusiTaskIm::getLinkLineItemNo,lineItemNo);
			 qwTaskIm.eq(BusiTaskIm::getTaskType,busiShouhuoConfirm.getAttr1());
			 List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);

			 List<String> stackNos = new ArrayList<>();
			 for (BusiTaskIm taskIm : list) {
				 String taskStatus = taskIm.getTaskStatus();
				 if (!TASK_STATUS_YWC.equals(taskStatus)){
					 return Result.error("C106(01):收货确认表-编辑,请等待出库完成！");
				 }
				 stackNos.add(taskIm.getStackNo());
			 }
			 if (stackNos.size() > 0) {
				 LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
				 qwStockWv.eq(BusiStockWv::getStorageType,STOCK_STATUS_ZY);
				 qwStockWv.gt(BusiStockWv::getStockNum,0);
				 qwStockWv.in(BusiStockWv::getStackNo,stackNos);
				 List<BusiStockWv> stockWvs = busiStockWvService.list(qwStockWv);
				 for (BusiStockWv stockWv : stockWvs) {
					 // 抵消库存
					 BusiStock fkc = new BusiStock();
					 BeanUtils.copyProperties(stockWv,fkc);
					 fkc.setStockNum(stockWv.getStockNum().negate());
					 fkc.setUseableNum(stockWv.getUseableNum().negate());
					 busiStockService.save(fkc);

					 // 下线库存
					 BusiStock xx = new BusiStock();
					 BeanUtils.copyProperties(stockWv,xx);
					 xx.setStockNum(stockWv.getStockNum());
					 xx.setUseableNum(BigDecimal.ZERO);
					 xx.setStorageCode(stockWv.getStorTypeNo());
					 xx.setStorageType(STOCK_STATUS_XX);
					 xx.setStackNo("xx00001");
					 xx.setStorTypeNo(stockWv.getStorTypeNo());
					 xx.setStackNo(null);
					 String stockNo = WmsStockUtil.getUniqueNo(xx);
					 xx.setUniqueNo(stockNo);
					 busiStockService.save(xx);
				 }
			 }
		 }


		 busiShouhuoConfirm.setOperUser(workNo);
		 busiShouhuoConfirm.setOperTime(Calendar.getInstance().getTime());
		 busiShouhuoConfirm.setStatus("已确认");
		 BigDecimal taskNum = busiShouhuoConfirm.getTaskNum() != null ? busiShouhuoConfirm.getTaskNum() : BigDecimal.ZERO;
		 BigDecimal shNum = busiShouhuoConfirm.getShNum() != null ? busiShouhuoConfirm.getShNum() : BigDecimal.ZERO;
		 if (taskNum.compareTo(shNum) != 0){
			 unnormalService.generateUnnormalslyc(busiShouhuoConfirm, CommonConstant.UNNORMAL_DESC_JJDQRSLBF,UNNORMAL_TYPE_FHSLBF);
		 }
		 busiShouhuoConfirmService.updateById(busiShouhuoConfirm);
		 redisUtil.del(busiShouhuoConfirm.getLinkNo());
		 return Result.OK("收货完成!");
	 }
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收货确认表-通过id删除")
	@ApiOperation(value="收货确认表-通过id删除", notes="收货确认表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiShouhuoConfirmService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "收货确认表-批量删除")
	@ApiOperation(value="收货确认表-批量删除", notes="收货确认表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiShouhuoConfirmService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收货确认表-通过id查询")
	@ApiOperation(value="收货确认表-通过id查询", notes="收货确认表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiShouhuoConfirm busiShouhuoConfirm = busiShouhuoConfirmService.getById(id);
		if(busiShouhuoConfirm==null) {
			return Result.error("C106(02):收货确认表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiShouhuoConfirm);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiShouhuoConfirm
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiShouhuoConfirm busiShouhuoConfirm) {
        return super.exportXls(request, busiShouhuoConfirm, BusiShouhuoConfirm.class, "收货确认表");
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
        return super.importExcel(request, response, BusiShouhuoConfirm.class);
    }

}
