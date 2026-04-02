package com.base.modules.wms.sps.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsDeviceService;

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
 * @Description: sps设备管理表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Api(tags="sps设备管理表")
@RestController
@RequestMapping("/sps/spsDevice")
@Slf4j
public class SpsDeviceController extends BaseController<SpsDevice, ISpsDeviceService> {
	@Autowired
	private ISpsDeviceService spsDeviceService;
	@Autowired
	private SpsToAgvUtil spsToAgvUtil;

	/**
	 * 分页列表查询
	 *
	 * @param spsDevice
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-分页列表查询")
	@ApiOperation(value="sps设备管理表-分页列表查询", notes="sps设备管理表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SpsDevice spsDevice,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SpsDevice> queryWrapper = QueryGenerator.initQueryWrapper(spsDevice, req.getParameterMap());
		Page<SpsDevice> page = new Page<SpsDevice>(pageNo, pageSize);
		IPage<SpsDevice> pageList = spsDeviceService.page(page, queryWrapper);
		List<SpsDevice> records = pageList.getRecords();
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param spsDevice
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-添加")
	@ApiOperation(value="sps设备管理表-添加", notes="sps设备管理表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody SpsDevice spsDevice) {
		spsDeviceService.save(spsDevice);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param spsDevice
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-编辑")
	@ApiOperation(value="sps设备管理表-编辑", notes="sps设备管理表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody SpsDevice spsDevice) {
		spsDeviceService.updateById(spsDevice);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-通过id删除")
	@ApiOperation(value="sps设备管理表-通过id删除", notes="sps设备管理表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		spsDeviceService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-批量删除")
	@ApiOperation(value="sps设备管理表-批量删除", notes="sps设备管理表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.spsDeviceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "sps设备管理表-通过id查询")
	@ApiOperation(value="sps设备管理表-通过id查询", notes="sps设备管理表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SpsDevice spsDevice = spsDeviceService.getById(id);
		if(spsDevice==null) {
			return Result.error("C205(01):sps设备管理表,[id:%s]未找到对应数据",id);
		}
		return Result.OK(spsDevice);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param spsDevice
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SpsDevice spsDevice) {
        return super.exportXls(request, spsDevice, SpsDevice.class, "sps设备管理表");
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
        return super.importExcel(request, response, SpsDevice.class);
    }

}
