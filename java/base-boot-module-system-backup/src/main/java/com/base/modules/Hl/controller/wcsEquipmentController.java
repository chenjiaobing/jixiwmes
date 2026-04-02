package com.base.modules.Hl.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.Hl.entity.Bslchannel;
import com.base.modules.Hl.entity.Equipment;
import com.base.modules.Hl.service.impl.EquipmentServiceImpl;
import com.base.modules.wms.base.entity.BaseGoods;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.Hl.entity.WcsEquipment;
import com.base.modules.Hl.service.IwcsEquipmentService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 设备信息
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
@Api(tags="设备信息")
@RestController
@RequestMapping("/Hl/wcsEquipment")
@Slf4j
public class wcsEquipmentController extends BaseController<Equipment, EquipmentServiceImpl> {
	@Autowired
	private IwcsEquipmentService wcsEquipmentService;

	 @Autowired
	 private EquipmentServiceImpl equipmentService;

	/**
	 * 分页列表查询
	 *
	 * @param equipment
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "设备信息-分页列表查询")
	@ApiOperation(value="设备信息-分页列表查询", notes="设备信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Equipment equipment,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Equipment> queryWrapper = QueryGenerator.initQueryWrapper(equipment, req.getParameterMap());
		Page<Equipment> page = new Page<Equipment>(pageNo, pageSize);
		IPage<Equipment> pageList = equipmentService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param equipment
	 * @return
	 */
	@AutoLog(value = "设备信息-添加")
	@ApiOperation(value="设备信息-添加", notes="设备信息-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Equipment equipment) {
		equipmentService.saveOrUpdate(equipment);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param equipment
	 * @return
	 */
	@AutoLog(value = "设备信息-编辑")
	@ApiOperation(value="设备信息-编辑", notes="设备信息-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Equipment equipment) {
		equipmentService.updateById(equipment);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备信息-通过id删除")
	@ApiOperation(value="设备信息-通过id删除", notes="设备信息-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		equipmentService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备信息-批量删除")
	@ApiOperation(value="设备信息-批量删除", notes="设备信息-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.equipmentService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备信息-通过id查询")
	@ApiOperation(value="设备信息-通过id查询", notes="设备信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Equipment wcsEquipment = equipmentService.getById(id);
		if(wcsEquipment==null) {
			return Result.error("C015(01):未找到对应数据");
		}
		return Result.OK(wcsEquipment);
	}


}
