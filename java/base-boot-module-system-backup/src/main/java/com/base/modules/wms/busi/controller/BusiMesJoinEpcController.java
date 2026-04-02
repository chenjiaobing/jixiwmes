package com.base.modules.wms.busi.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.service.IBaseBomService;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.base.modules.wms.busi.service.IBusiPlanService;
import com.base.modules.wms.util.WmsPrintUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.util.Assert;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.entity.BusiMesJoinEpc;
import com.base.modules.wms.busi.service.IBusiMesJoinEpcService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import com.base.common.system.base.controller.BaseController;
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
 * @Description: busi_mes_join_epc
 * @Author: base-boot
 * @Date:   2022-12-07
 * @Version: V1.0
 */
@Api(tags="busi_mes_join_epc")
@RestController
@RequestMapping("/busi/busiMesJoinEpc")
@Slf4j
public class BusiMesJoinEpcController extends BaseController<BusiMesJoinEpc, IBusiMesJoinEpcService> {
	@Autowired
	private IBusiMesJoinEpcService busiMesJoinEpcService;
	@Autowired
	private IBusiPlanService planService;
	@Autowired
	private WmsPrintUtil wmsPrintUtil;
	@Autowired
	private IBaseBomService bomService;

	/**
	 * 分页列表查询
	 *
	 * @return
	 */
	@AutoLog(value = "计划管理-分页列表查询")
	@ApiOperation(value="计划管理-分页列表查询", notes="计划管理-分页列表查询")
	@GetMapping(value = "/getVin")
	public Result<?> getPlan(@RequestParam(name="vin") String vin) {
		LambdaQueryWrapper<BusiMesJoinEpc> eqEpc = new LambdaQueryWrapper<>();
		eqEpc.eq(BusiMesJoinEpc::getVin,vin);
		List<BusiMesJoinEpc> epcs = busiMesJoinEpcService.list(eqEpc);
		if (epcs != null && !epcs.isEmpty()){
			BusiMesJoinEpc busiMesJoinEpc = epcs.get(0);
			if (StringUtils.isNotBlank(busiMesJoinEpc.getEpc())){
				return Result.error("C096(01):计划管理-分页列表查询,[vin:%s]VIN已绑定",busiMesJoinEpc.getEpc());
			}else{
				return Result.OK(busiMesJoinEpc);
			}
		}else{
			return Result.error("C096(02):计划管理-分页列表查询,[vin:%s]VIN不存在！",vin);
		}
	}
	/**
	 * 分页列表查询
	 *
	 * @param busiMesJoinEpc
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-分页列表查询")
	@ApiOperation(value="busi_mes_join_epc-分页列表查询", notes="busi_mes_join_epc-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiMesJoinEpc busiMesJoinEpc,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiMesJoinEpc> queryWrapper = QueryGenerator.initQueryWrapper(busiMesJoinEpc, req.getParameterMap());
		Page<BusiMesJoinEpc> page = new Page<BusiMesJoinEpc>(pageNo, pageSize);
		IPage<BusiMesJoinEpc> pageList = busiMesJoinEpcService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-调序停止操作")
	@ApiOperation(value="busi_mes_join_epc-调序停止操作", notes="busi_mes_join_epc-调序停止操作")
	@GetMapping(value = "/planStop")
	public Result<?> planStop(@RequestParam(name="id") String id,
							  @RequestParam(name="type") String type) {
		BusiMesJoinEpc byId = busiMesJoinEpcService.getById(id);
		if (byId == null) {
			return Result.error("C096(03):busi_mes_join_epc-调序停止操作,[id:%s]未找到数据",id);
		}
		if (BUSI_STATUS_ONE.equals(type)){
			// 停止
			if (!BUSI_PLAN_STATUS_WSC.equals(byId.getAttr5())){
				return Result.error("C096(04):busi_mes_join_epc-调序停止操作,vin已进站！");
			}
			byId.setAttr5(CommonConstant.TASK_STATUS_STOP);
		}else{
			// 启动
			byId.setAttr5(BUSI_PLAN_STATUS_WSC);
		}
		busiMesJoinEpcService.updateById(byId);
		return Result.OK();
	}
	 /**
	  * 根据mes号打印全部
	  *
	  * @return
	  */
	 @AutoLog(value = "根据mes号打印全部-获取打印数据")
	 @ApiOperation(value = "根据mes号打印全部-获取打印数据", notes = "根据mes号打印全部-获取打印数据")
	 @GetMapping(value = "/printAll")
	 public Result<?> getPrintData(@RequestParam(value = "mesNo", required = false) String mesNo,
								   @RequestParam(value = "tempNo",required = false) String tempNo,
								   HttpServletRequest req) {
		 log.info("获取打印数据；mesNo:{},req:{}", mesNo, req);
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<BusiMesJoinEpc> list = busiMesJoinEpcService.getListByMesNo(mesNo);
		 for (BusiMesJoinEpc mesJoinEpc : list) {
			 wmsPrintUtil.printByHttpOrTcp(sysUser.getUsername(),tempNo,mesJoinEpc.getId());
			 int printNum = mesJoinEpc.getPrintNum() != null ? mesJoinEpc.getPrintNum() : 0;
			 mesJoinEpc.setPrintNum(++printNum);
			 busiMesJoinEpcService.updateById(mesJoinEpc);
		 }
		 return Result.OK();
	 }

	 /**
	  * 更新打印次数
	  *
	  * @return
	  */
	 @AutoLog(value = "更新打印次数-更新打印次数")
	 @ApiOperation(value = "更新打印次数-更新打印次数", notes = "更新打印次数-更新打印次数")
	 @GetMapping(value = "/updatePrintNum")
	 public Result<?> updatePrintNum(@RequestParam(value = "dataId") String dataId,
								   HttpServletRequest req) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
		 qwEpc.in(BusiMesJoinEpc::getId,Arrays.asList(dataId.split(",")));
		 List<BusiMesJoinEpc> list = busiMesJoinEpcService.list(qwEpc);
		 for (BusiMesJoinEpc mesJoinEpc : list) {
			 int printNum = mesJoinEpc.getPrintNum() != null ? mesJoinEpc.getPrintNum() : 0;
			 mesJoinEpc.setPrintNum(++printNum);
			 busiMesJoinEpcService.updateById(mesJoinEpc);
		 }
		 return Result.OK();
	 }

	/**
	 *   添加
	 *
	 * @param busiMesJoinEpc
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-添加")
	@ApiOperation(value="busi_mes_join_epc-添加", notes="busi_mes_join_epc-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiMesJoinEpc busiMesJoinEpc) {
		String epc = busiMesJoinEpc.getEpc();
		String mesNo = busiMesJoinEpc.getMesNo();

		BusiPlan plan = planService.getByMesNo(mesNo);
		Assert.notNull(plan,"上线计划不存在");

		if (StringUtils.isNotBlank(epc) && epc.length() == 24){
			if (StringUtil.isHexStrValid(epc)){
				BusiMesJoinEpc one = busiMesJoinEpcService.getByEpc(epc);
				if (one != null) {
					busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
				}
			}else{
				busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
			}
		}else{
			String code = StringUtil.getUUID(null);
			busiMesJoinEpc.setEpc(code);
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
		qwEpc.eq(BusiMesJoinEpc::getMesNo,mesNo);
		int count = busiMesJoinEpcService.count(qwEpc);
		if (plan.getPlanNum().intValue() <= count){
			return Result.error("C096(05):busi_mes_join_epc-添加,打印数量不能大于上线计划数量");
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
		qwEpc1.eq(BusiMesJoinEpc::getVin,busiMesJoinEpc.getVin());
		int count1 = busiMesJoinEpcService.count(qwEpc1);
		if (count1 > 0){
			return Result.error("C096(06):busi_mes_join_epc-添加,[vin:%s]vin不能重复",busiMesJoinEpc.getVin());
		}
		busiMesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);
		busiMesJoinEpcService.save(busiMesJoinEpc);
		return Result.OK("添加成功！");
	}

	/**
	 *   添加
	 *
	 * @param busiMesJoinEpc
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-添加")
	@ApiOperation(value="busi_mes_join_epc-添加", notes="busi_mes_join_epc-添加")
	@PostMapping(value = "/add1")
	public Result<?> add1(@RequestBody BusiMesJoinEpc busiMesJoinEpc) {
		String epc = busiMesJoinEpc.getEpc();
		String mesNo = busiMesJoinEpc.getMesNo();

		BaseBom bom = bomService.getBySeq(mesNo);
		Assert.notNull(bom,"上线计划不存在");
		busiMesJoinEpc.setAttr1(bom.getMotherNo1());
		busiMesJoinEpc.setAttr4(bom.getWholeZhName());
		busiMesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);
		if (StringUtils.isNotBlank(epc) && epc.length() == 24){
			if (StringUtil.isHexStrValid(epc)){
				BusiMesJoinEpc one = busiMesJoinEpcService.getByEpc(epc);
				if (one != null) {
					busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
				}
			}else{
				busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
			}
		}else{
			String code = StringUtil.getUUID(null);
			busiMesJoinEpc.setEpc(code);
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
		qwEpc1.eq(BusiMesJoinEpc::getVin,busiMesJoinEpc.getVin());
		int count1 = busiMesJoinEpcService.count(qwEpc1);
		if (count1 > 0){
			return Result.error("C096(07):busi_mes_join_epc-添加，[vin:%s]vin不能重复",busiMesJoinEpc.getVin());
		}
		busiMesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);
		busiMesJoinEpcService.save(busiMesJoinEpc);
		return Result.OK("添加成功！");
	}
	/**
	 *   添加
	 *
	 * @param busiMesJoinEpc
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-添加")
	@ApiOperation(value="busi_mes_join_epc-添加", notes="busi_mes_join_epc-添加")
	@PostMapping(value = "/addBinding")
	public Result<?> addBinding(@RequestBody BusiMesJoinEpc busiMesJoinEpc) {
		String epc = busiMesJoinEpc.getEpc();
		String mesNo = busiMesJoinEpc.getMesNo();
		String vin = busiMesJoinEpc.getVin();

		BusiPlan plan = planService.getByMesNo(mesNo);
		Assert.notNull(plan,"上线计划不存在");

		if (StringUtils.isBlank(vin)) {
			return Result.error("C096(08):VIN不能为空");
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
		qwEpc1.eq(BusiMesJoinEpc::getEpc,epc);
		qwEpc1.in(BusiMesJoinEpc::getAttr5, BUSI_PLAN_STATUS_WSC,BUSI_PLAN_STATUS_YSC);
		int count1 = busiMesJoinEpcService.count(qwEpc1);
		if (count1 > 0){
			return Result.error("C096(09):RFID重复绑定");
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc2 = new LambdaQueryWrapper<>();
		qwEpc2.eq(BusiMesJoinEpc::getMesNo,mesNo);
		qwEpc2.eq(BusiMesJoinEpc::getVin,vin);
		BusiMesJoinEpc planInfo = busiMesJoinEpcService.getOne(qwEpc2, false);
		if (planInfo != null){
			planInfo.setEpc(epc);
			busiMesJoinEpcService.updateById(planInfo);
		}else{
			LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
			qwEpc.eq(BusiMesJoinEpc::getMesNo,mesNo);
			int count = busiMesJoinEpcService.count(qwEpc);
			if (plan.getPlanNum().intValue() <= count){
				return Result.error("C096(10):VIN不存在，保存VIN失败:VIN数量不能大于上线计划数量");
			}
			busiMesJoinEpc.setAttr2(plan.getNeedDate());
			busiMesJoinEpc.setAttr1(plan.getVsnCode());
			busiMesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);
			busiMesJoinEpcService.save(busiMesJoinEpc);
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiMesJoinEpc
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-编辑")
	@ApiOperation(value="busi_mes_join_epc-编辑", notes="busi_mes_join_epc-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiMesJoinEpc busiMesJoinEpc) {
		String epc = busiMesJoinEpc.getEpc();
		String mesNo = busiMesJoinEpc.getMesNo();

		BusiPlan plan = planService.getByMesNo(mesNo);
		Assert.notNull(plan,"上线计划不存在");

		if (StringUtils.isNotBlank(epc) && epc.length() == 24){
			if (StringUtil.isHexStrValid(epc)){
				BusiMesJoinEpc one = busiMesJoinEpcService.getByEpc(epc);
				if (one != null && !one.getId().equals(busiMesJoinEpc.getId())) {
					busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
				}
			}else{
				busiMesJoinEpc.setEpc(StringUtil.getUUID(null));
			}
		}else{
			String code = StringUtil.getUUID(null);
			busiMesJoinEpc.setEpc(code);
		}

		LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
		qwEpc1.eq(BusiMesJoinEpc::getVin,busiMesJoinEpc.getVin());
		qwEpc1.ne(BusiMesJoinEpc::getId,busiMesJoinEpc.getId());
		int count1 = busiMesJoinEpcService.count(qwEpc1);
		if (count1 > 0){
			return Result.error("C096(11):vin不能重复");
		}
		busiMesJoinEpcService.updateById(busiMesJoinEpc);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-通过id删除")
	@ApiOperation(value="busi_mes_join_epc-通过id删除", notes="busi_mes_join_epc-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		BusiMesJoinEpc byId = busiMesJoinEpcService.getById(id);
		if (!BUSI_PLAN_STATUS_WSC.equals(byId.getAttr5()) && !CommonConstant.TASK_STATUS_STOP.equals(byId.getAttr5())){
			return Result.error("C096(12):vin已进站");
		}
		busiMesJoinEpcService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-批量删除")
	@ApiOperation(value="busi_mes_join_epc-批量删除", notes="busi_mes_join_epc-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiMesJoinEpcService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_mes_join_epc-通过id查询")
	@ApiOperation(value="busi_mes_join_epc-通过id查询", notes="busi_mes_join_epc-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiMesJoinEpc busiMesJoinEpc = busiMesJoinEpcService.getById(id);
		if(busiMesJoinEpc==null) {
			return Result.error("C096(13):busi_mes_join_epc-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiMesJoinEpc);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiMesJoinEpc
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiMesJoinEpc busiMesJoinEpc) {
        return super.exportXls(request, busiMesJoinEpc, BusiMesJoinEpc.class, "busi_mes_join_epc");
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
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiMesJoinEpc> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiMesJoinEpc.class, params);
				//update-begin-author:taoyan date:20190528 for:批量插入数据
				long start = System.currentTimeMillis();
				Map<String, List<BusiMesJoinEpc>> listMap = list.stream().collect(Collectors.groupingBy(BusiMesJoinEpc::getMesNo, Collectors.toList()));


				int i = 0;
				int j = 0;
				for (Map.Entry<String, List<BusiMesJoinEpc>> entry : listMap.entrySet()) {
					List<BusiMesJoinEpc> saveList = new ArrayList<>();
					String mesNo = entry.getKey();
					List<BusiMesJoinEpc> mesJoinEpcs = entry.getValue();
					BusiPlan plan = planService.getByMesNo(mesNo);
					Assert.notNull(plan,String.format("上线排序计划不存在:%s",mesNo));
					int planNum = plan.getPlanNum().intValue();

					LambdaQueryWrapper<BusiMesJoinEpc> qwMes = new LambdaQueryWrapper<>();
					qwMes.eq(BusiMesJoinEpc::getMesNo,mesNo);
					int count = busiMesJoinEpcService.count(qwMes);

					for (BusiMesJoinEpc mesJoinEpc : mesJoinEpcs) {
						mesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);
						if (planNum > count){
							count ++;
							String epc = mesJoinEpc.getEpc();
							if (StringUtils.isBlank(epc) || epc.length() != 24){
								mesJoinEpc.setEpc(StringUtil.getUUID(null));
							}else{
								if (StringUtil.isHexStrValid(epc)){
									BusiMesJoinEpc one = busiMesJoinEpcService.getByEpc(epc);
									if (one != null) {
										mesJoinEpc.setEpc(StringUtil.getUUID(null));
									}
								}else{
									mesJoinEpc.setEpc(StringUtil.getUUID(null));
								}

							}

							LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
							qwEpc1.eq(BusiMesJoinEpc::getVin,mesJoinEpc.getVin());
							int count1 = busiMesJoinEpcService.count(qwEpc1);
							if (count1 == 0){
								saveList.add(mesJoinEpc);
								j++;
							}
						}else{
							i++;
						}
					}

					busiMesJoinEpcService.saveBatch(saveList);
				}

				//400条 saveBatch消耗时间1592毫秒  循环插入消耗时间1947毫秒
				//1200条  saveBatch消耗时间3687毫秒 循环插入消耗时间5212毫秒
				log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				//update-end-author:taoyan date:20190528 for:批量插入数据
				return Result.ok("文件导入成功！数据行数：" + j +" 超出计划未导入数量："+i);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C096(14):文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C096(15):文件导入失败！");
    }


	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value = "/importExcel1", method = RequestMethod.POST)
	public Result<?> importExcel1(HttpServletRequest request, HttpServletResponse response) {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiMesJoinEpc> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiMesJoinEpc.class, params);

				for (BusiMesJoinEpc joinEpc : list) {
					if (StringUtils.isBlank(joinEpc.getAttr2())){
						return Result.error("C096(16):通过excel导入数据,需求时间不能为空");
					}
					if (joinEpc.getSeq() == null || joinEpc.getSeq() == 0){
						return Result.error("C096(17):通过excel导入数据,排序不能为空");
					}
					if (StringUtils.isBlank(joinEpc.getMesNo())){
						return Result.error("C096(18):通过excel导入数据,MES计划号不能为空");
					}
					if (StringUtils.isBlank(joinEpc.getVin())){
						return Result.error("C096(19):通过excel导入数据,VIN不能为空");
					}
				}
				//update-begin-author:taoyan date:20190528 for:批量插入数据
				long start = System.currentTimeMillis();
				Map<String, List<BusiMesJoinEpc>> listMap = list.stream().collect(Collectors.groupingBy(BusiMesJoinEpc::getMesNo, Collectors.toList()));

				for (Map.Entry<String, List<BusiMesJoinEpc>> entry : listMap.entrySet()) {
					String mesNo = entry.getKey();
					BaseBom bom = bomService.getBySeq(mesNo);
					Assert.notNull(bom, String.format("上线排序计划不存在:%s", mesNo));
				}
				int i = 0;
				int j = 0;
				for (Map.Entry<String, List<BusiMesJoinEpc>> entry : listMap.entrySet()) {
					List<BusiMesJoinEpc> saveList = new ArrayList<>();
					String mesNo = entry.getKey();
					List<BusiMesJoinEpc> mesJoinEpcs = entry.getValue();
					BaseBom bom = bomService.getBySeq(mesNo);

					for (BusiMesJoinEpc mesJoinEpc : mesJoinEpcs) {
						mesJoinEpc.setAttr1(bom.getMotherNo1());
						mesJoinEpc.setAttr4(bom.getWholeZhName());
						mesJoinEpc.setAttr5(BUSI_PLAN_STATUS_WSC);

						String epc = mesJoinEpc.getEpc();
						if (StringUtils.isBlank(epc) || epc.length() != 24){
							mesJoinEpc.setEpc(StringUtil.getUUID(null));
						}else{
							if (StringUtil.isHexStrValid(epc)){
								BusiMesJoinEpc one = busiMesJoinEpcService.getByEpc(epc);
								if (one != null) {
									mesJoinEpc.setEpc(StringUtil.getUUID(null));
								}
							}else{
								mesJoinEpc.setEpc(StringUtil.getUUID(null));
							}

						}

						LambdaQueryWrapper<BusiMesJoinEpc> qwEpc1 = new LambdaQueryWrapper<>();
						qwEpc1.eq(BusiMesJoinEpc::getVin,mesJoinEpc.getVin());
						int count1 = busiMesJoinEpcService.count(qwEpc1);
						if (count1 == 0){
							saveList.add(mesJoinEpc);
							j++;
						}
					}

					busiMesJoinEpcService.saveBatch(saveList);
				}

				//400条 saveBatch消耗时间1592毫秒  循环插入消耗时间1947毫秒
				//1200条  saveBatch消耗时间3687毫秒 循环插入消耗时间5212毫秒
				log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				//update-end-author:taoyan date:20190528 for:批量插入数据
				return Result.ok("文件导入成功！数据行数：" + j);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C096(20):通过excel导入数据,文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C096(21):通过excel导入数据,文件导入失败！");
	}
}
