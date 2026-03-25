package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.busi.entity.BusiRfidIni;
import com.base.modules.wms.busi.service.IBusiRfidIniService;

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
 * @Description: RFID发卡
 * @Author: base-boot
 * @Date:   2022-12-08
 * @Version: V1.0
 */
@Api(tags="RFID发卡")
@RestController
@RequestMapping("/busi/busiRfidIni")
@Slf4j
public class BusiRfidIniController extends BaseController<BusiRfidIni, IBusiRfidIniService> {
	@Autowired
	private IBusiRfidIniService busiRfidIniService;

	/**
	 * 分页列表查询
	 *
	 * @param busiRfidIni
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "RFID发卡-分页列表查询")
	@ApiOperation(value="RFID发卡-分页列表查询", notes="RFID发卡-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiRfidIni busiRfidIni,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiRfidIni> queryWrapper = QueryGenerator.initQueryWrapper(busiRfidIni, req.getParameterMap());
		Page<BusiRfidIni> page = new Page<BusiRfidIni>(pageNo, pageSize);
		IPage<BusiRfidIni> pageList = busiRfidIniService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiRfidIni
	 * @return
	 */
	@AutoLog(value = "RFID发卡-添加")
	@ApiOperation(value="RFID发卡-添加", notes="RFID发卡-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiRfidIni busiRfidIni) {
		busiRfidIniService.save(busiRfidIni);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiRfidIni
	 * @return
	 */
	@AutoLog(value = "RFID发卡-编辑")
	@ApiOperation(value="RFID发卡-编辑", notes="RFID发卡-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiRfidIni busiRfidIni) {
		busiRfidIniService.updateById(busiRfidIni);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "RFID发卡-通过id删除")
	@ApiOperation(value="RFID发卡-通过id删除", notes="RFID发卡-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiRfidIniService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "RFID发卡-批量删除")
	@ApiOperation(value="RFID发卡-批量删除", notes="RFID发卡-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiRfidIniService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "RFID发卡-通过id查询")
	@ApiOperation(value="RFID发卡-通过id查询", notes="RFID发卡-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiRfidIni busiRfidIni = busiRfidIniService.getById(id);
		if(busiRfidIni==null) {
			return Result.error("C103(01):RFID发卡-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiRfidIni);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiRfidIni
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiRfidIni busiRfidIni) {
        return super.exportXls(request, busiRfidIni, BusiRfidIni.class, "RFID发卡");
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
        return super.importExcel(request, response, BusiRfidIni.class);
    }

}
