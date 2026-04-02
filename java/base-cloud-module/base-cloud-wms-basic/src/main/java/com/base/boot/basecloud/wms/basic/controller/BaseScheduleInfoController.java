package com.base.boot.basecloud.wms.basic.controller;

import java.util.*;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysUserService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.vo.SysUserDepVo;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.wms.comconf.entity.ComconfShift;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.wms.comconf.service.IComconfShiftService;
import com.base.boot.basecloud.wms.basic.util.DateUtil;
import com.base.boot.basecloud.wms.basic.util.WmsUtil;
import org.apache.commons.lang.StringUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseScheduleInfo;
import com.base.boot.basecloud.wms.basic.service.IBaseScheduleInfoService;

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

 /**
 * @Description: 工厂日历排班表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
@Api(tags="工厂日历排班表")
@RestController
@RequestMapping("/base/baseScheduleInfo")
@Slf4j
public class BaseScheduleInfoController extends BaseController<BaseScheduleInfo, IBaseScheduleInfoService> {
	@Autowired
	private IBaseScheduleInfoService baseScheduleInfoService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private ISysUserService userService;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	@Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
// 	private IComconfShiftService comconfShiftService;

	/**
	 * 分页列表查询
	 *
	 * @param baseScheduleInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-分页列表查询")
	@ApiOperation(value="工厂日历排班表-分页列表查询", notes="工厂日历排班表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseScheduleInfo baseScheduleInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseScheduleInfo> queryWrapper = QueryGenerator.initQueryWrapper(baseScheduleInfo, req.getParameterMap());
		Page<BaseScheduleInfo> page = new Page<BaseScheduleInfo>(pageNo, pageSize);
		IPage<BaseScheduleInfo> pageList = baseScheduleInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	/**
	 * 回显排班日历
	 *
	 * @param baseScheduleInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "回显排班日历-回显排班日历")
	@ApiOperation(value="回显排班日历-回显排班日历", notes="回显排班日历-回显排班日历")
	@GetMapping(value = "/echoList")
	public Result<?> echoList(BaseScheduleInfo baseScheduleInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		if (StringUtils.isBlank(baseScheduleInfo.getPlanDate())){
			baseScheduleInfo.setPlanDate(DateUtils.date2Str(new Date(),DateUtils.yyyyMM.get()));
		}
		List<SysUserDepVo> users = userService.getDepNamesByUser(baseScheduleInfo);
		LambdaQueryWrapper<BaseScheduleInfo> qwSch = new LambdaQueryWrapper<>();
		qwSch.likeRight(BaseScheduleInfo::getPlanDate,baseScheduleInfo.getPlanDate());
		List<BaseScheduleInfo> list = baseScheduleInfoService.list(qwSch);
		if (!CollectionUtils.isEmpty(list)) {
			Map<String, List<BaseScheduleInfo>> map = list.stream().collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getUserNo())?"":item.getUserNo(), Collectors.toList()));

			for (SysUserDepVo user : users) {
				List<BaseScheduleInfo> infos = map.get(user.getUserNo());
				user.setScheduleInfo(infos);
			}
		}

		return Result.OK(users);
	}


	 /**
	  * 复制指定月份排班
	  *
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "复制指定月份排班-复制指定月份排班")
	 @ApiOperation(value="复制指定月份排班-复制指定月份排班", notes="复制指定月份排班-复制指定月份排班")
	 @GetMapping(value = "/copyPb")
	 public Result<?> copyPb(@RequestParam(name="source",required = false) String source,
							 @RequestParam(name="target",required = false) String target,
							 @RequestParam(name="userName",required = false) String userName,
							   HttpServletRequest req) {
		 if (StringUtils.isBlank(source)){
			 source = DateUtils.date2Str(new Date(),DateUtils.yyyyMM.get());
		 }
		 if (StringUtils.isBlank(target)){
			 Date date = DateUtil.addMonths(new Date(), 1);
			 target = DateUtils.date2Str(date,DateUtils.yyyyMM.get());
		 }
		 LambdaQueryWrapper<BaseScheduleInfo> qwSch = new LambdaQueryWrapper<>();
		 qwSch.likeRight(BaseScheduleInfo::getPlanDate,source);
		 if (StringUtils.isNotBlank(userName)) {
			 qwSch.like(BaseScheduleInfo::getUserName,userName);
		 }
		 qwSch.orderByAsc(BaseScheduleInfo::getPlanDay);
		 List<BaseScheduleInfo> list = baseScheduleInfoService.list(qwSch);

		 // 先删除目标月的排班
		 baseScheduleInfoService.deleteByUserName(target,userName);

		 // 当月的天数
		 int days = DateUtil.getDaysOfMonth(DateUtils.str2Date(target,DateUtils.yyyyMM.get()));

		 BaseScheduleInfo info2 = new BaseScheduleInfo();
		 info2.setUserName(userName);
		 List<SysUserDepVo> users = userService.getDepNamesByUser(info2);

		 List<BaseScheduleInfo> list1 = new ArrayList<>();

		 if (!CollectionUtils.isEmpty(list)){
			 Map<String, List<BaseScheduleInfo>> map = list.stream().collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getUserNo())?"":item.getUserNo(), Collectors.toList()));
			 for (SysUserDepVo user : users) {
				 List<BaseScheduleInfo> infos = map.get(user.getUserNo());
				 if (infos != null) {
					 List<BaseScheduleInfo> newList = new ArrayList<>();
					 for (BaseScheduleInfo info : infos) {
						 BaseScheduleInfo newInfo = baseScheduleInfoService.generatePb(user,target);
//						 BaseScheduleInfo newInfo = (BaseScheduleInfo) WmsUtil.copyBean(info,BaseScheduleInfo.class);
						 if (newInfo != null) {
							 newInfo.setUserNo(user.getUserNo());
							 newInfo.setPbType(info.getPbType());
							 if (StringUtils.isBlank(newInfo.getPriority())){
								 newInfo.setPriority("0");
							 }
							 newInfo.setPlanDay(info.getPlanDay());
							 newInfo.setPlanDate(target);
							 newList.add(newInfo);
						 }
					 }

					 if (newList.size() != days) {
						 if (newList.size() > days) {
							 newList = newList.subList(0, days);
						 }else{
							 BaseScheduleInfo info = newList.get(0);
							 for (int i = newList.size(); i < days; i++){
								 BaseScheduleInfo newInfo = (BaseScheduleInfo) WmsUtil.copyBean(info,BaseScheduleInfo.class);
								 if (newInfo != null) {
									 newInfo.setUserNo(user.getUserNo());
									 newInfo.setPbType("0");
									 if (StringUtils.isBlank(newInfo.getPriority())){
										 newInfo.setPriority("0");
									 }
									 newInfo.setPlanDay(i+1);
									 newList.add(newInfo);
								 }
							 }
						 }
					 }
					 list1.addAll(newList);
				 }else{
					 BaseScheduleInfo info = baseScheduleInfoService.generatePb(user,target);
					 List<BaseScheduleInfo> newList = new ArrayList<>();
					 for (int i = 0; i < days; i++){
						 BaseScheduleInfo info1 = (BaseScheduleInfo) WmsUtil.copyBean(info,BaseScheduleInfo.class);
						 if (info1 != null) {
							 if (StringUtils.isBlank(info1.getPriority())){
								 info1.setPriority("0");
							 }
							 info1.setPlanDay(i+1);
							 newList.add(info1);
						 }
					 }
					 list1.addAll(newList);
				 }
			 }
		 }else{
			 for (SysUserDepVo user : users) {
				 BaseScheduleInfo info = baseScheduleInfoService.generatePb(user,target);
				 List<BaseScheduleInfo> newList = new ArrayList<>();
				 for (int i = 0; i < days; i++){
					 BaseScheduleInfo info1 = (BaseScheduleInfo) WmsUtil.copyBean(info,BaseScheduleInfo.class);
					 if (info1 != null) {
						 BeanUtils.copyProperties(info,info1);
						 if (StringUtils.isBlank(info1.getPriority())){
							 info1.setPriority("0");
						 }
						 info1.setPlanDay(i+1);
						 newList.add(info1);
					 }
				 }
				 list1.addAll(newList);
			 }
		 }

		 List<ComconfShift> shifts = comconfShiftService.list();
		 Map<String, List<ComconfShift>> mapShift = new HashMap<>();
		 if (!CollectionUtils.isEmpty(shifts)){
			 mapShift = shifts.stream().collect(Collectors.groupingBy(ComconfShift::getShiftCode, Collectors.toList()));
		 }

		 for (BaseScheduleInfo baseScheduleInfo : list1) {
			 // 根据排班类型计算工作时间
			 List<ComconfShift> comconfShifts = mapShift.get(baseScheduleInfo.getPbType());
			 if (!CollectionUtils.isEmpty(comconfShifts)){
				 ComconfShift shift = comconfShifts.get(0);
				 String shiftTime = StringUtils.isNotBlank(shift.getShiftTime()) ? shift.getShiftTime() : "0";
				 baseScheduleInfo.setFreeTime(Integer.parseInt(shiftTime)*60);
				 baseScheduleInfo.setOccupyTime(0);
			 }
		 }
		 baseScheduleInfoService.saveBatch(list1);

		 return Result.OK();
	 }

	/**
	 *   添加
	 *
	 * @param baseScheduleInfo
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-添加")
	@ApiOperation(value="工厂日历排班表-添加", notes="工厂日历排班表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseScheduleInfo baseScheduleInfo) {
		baseScheduleInfoService.save(baseScheduleInfo);
		return Result.OK("添加成功！");
	}


	 /**
	  *   添加
	  *
	  * @param baseScheduleInfos
	  * @return
	  */
	 @AutoLog(value = "工厂日历排班表-编辑")
	 @ApiOperation(value="工厂日历排班表-编辑", notes="工厂日历排班表-编辑")
	 @PostMapping(value = "/editSchedInfoList")
	 public Result<?> editSchedInfoList(@RequestBody List<BaseScheduleInfo> baseScheduleInfos) {
//		 baseScheduleInfoService.save(baseScheduleInfo);

		 List<ComconfShift> list = comconfShiftService.list();
		 Map<String, List<ComconfShift>> map = new HashMap<>();
		 if (!CollectionUtils.isEmpty(list)){
			 map = list.stream().collect(Collectors.groupingBy(ComconfShift::getShiftCode, Collectors.toList()));
		 }

		 if (!CollectionUtils.isEmpty(baseScheduleInfos)){
			 for (BaseScheduleInfo baseScheduleInfo : baseScheduleInfos) {
				 // 根据排班类型计算工作时间
				 List<ComconfShift> comconfShifts = map.get(baseScheduleInfo.getPbType());
				 if (!CollectionUtils.isEmpty(comconfShifts)){
					 ComconfShift shift = comconfShifts.get(0);
					 String shiftTime = StringUtils.isNotBlank(shift.getShiftTime()) ? shift.getShiftTime() : "0";
					 baseScheduleInfo.setFreeTime(Integer.parseInt(shiftTime)*60);
					 baseScheduleInfo.setOccupyTime(0);
				 }
				 baseScheduleInfoService.updateById(baseScheduleInfo);
			 }
		 }

		 return Result.OK("添加成功！");
	 }
	/**
	 *  编辑
	 *
	 * @param baseScheduleInfo
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-编辑")
	@ApiOperation(value="工厂日历排班表-编辑", notes="工厂日历排班表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseScheduleInfo baseScheduleInfo) {
		baseScheduleInfoService.updateById(baseScheduleInfo);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-通过id删除")
	@ApiOperation(value="工厂日历排班表-通过id删除", notes="工厂日历排班表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseScheduleInfoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-批量删除")
	@ApiOperation(value="工厂日历排班表-批量删除", notes="工厂日历排班表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseScheduleInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工厂日历排班表-通过id查询")
	@ApiOperation(value="工厂日历排班表-通过id查询", notes="工厂日历排班表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseScheduleInfo baseScheduleInfo = baseScheduleInfoService.getById(id);
		if(baseScheduleInfo==null) {
			return Result.error("C068(01):[id:%s]工厂日历排班表-通过id查询,未找到对应数据",id);
		}
		return Result.OK(baseScheduleInfo);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseScheduleInfo
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseScheduleInfo baseScheduleInfo) {
        return super.exportXls(request, baseScheduleInfo, BaseScheduleInfo.class, "工厂日历排班表");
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
        return super.importExcel(request, response, BaseScheduleInfo.class);
    }

}
