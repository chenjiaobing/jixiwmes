package com.base.modules.jeewl.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.WlBrowsingRecord;
import com.base.modules.jeewl.service.IWlBrowsingRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Date;

 /**
 * @Description: 浏览记录表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Api(tags="浏览记录表")
@RestController
@RequestMapping("/jeewl/wlBrowsingRecord")
@Slf4j
public class WlBrowsingRecordController extends BaseController<WlBrowsingRecord, IWlBrowsingRecordService> {
	@Autowired
	private IWlBrowsingRecordService wlBrowsingRecordService;

	/**
	 * 分页列表查询
	 *
	 * @param wlBrowsingRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "浏览记录表-分页列表查询")
	@ApiOperation(value="浏览记录表-分页列表查询", notes="浏览记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WlBrowsingRecord wlBrowsingRecord,
								   @RequestParam(name = "date", required = false) String date,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WlBrowsingRecord> queryWrapper = QueryGenerator.initQueryWrapper(wlBrowsingRecord, req.getParameterMap());
		Page<WlBrowsingRecord> page = new Page<WlBrowsingRecord>(pageNo, pageSize);
		if (StringUtils.isNotEmpty(date) && !",".equals(date)) {
			String beginDates = date.split(",")[0];
			String endDates = date.split(",")[1];
			Date beginDate = DateUtil.parse(beginDates, "yyyy-MM-dd");
			Date endDate = DateUtil.parse(endDates, "yyyy-MM-dd");
			queryWrapper.lt("create_time", endDate);
			queryWrapper.gt("create_time", beginDate);
		}
		IPage<WlBrowsingRecord> pageList = wlBrowsingRecordService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param wlBrowsingRecord
	 * @return
	 */
	@AutoLog(value = "浏览记录表-添加")
	@ApiOperation(value="浏览记录表-添加", notes="浏览记录表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WlBrowsingRecord wlBrowsingRecord) {
		wlBrowsingRecordService.saveWlBrowsingRecord(wlBrowsingRecord);
		return Result.OK("添加成功！");
	}

	 /**
	  *   添加
	  *
	  * @param wlBrowsingRecord
	  * @return
	  */
	 @AutoLog(value = "浏览记录表-添加")
	 @ApiOperation(value="浏览记录表-添加", notes="浏览记录表-添加")
	 @PostMapping(value = "/addapp")
	 public Result<?> addapp(@RequestBody WlBrowsingRecord wlBrowsingRecord) {
		 wlBrowsingRecordService.saveWlBrowsingRecord(wlBrowsingRecord);
		 return Result.OK("添加成功！");
	 }

	/**
	 *  编辑
	 *
	 * @param wlBrowsingRecord
	 * @return
	 */
	@AutoLog(value = "浏览记录表-编辑")
	@ApiOperation(value="浏览记录表-编辑", notes="浏览记录表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WlBrowsingRecord wlBrowsingRecord) {
		wlBrowsingRecordService.updateById(wlBrowsingRecord);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "浏览记录表-通过id删除")
	@ApiOperation(value="浏览记录表-通过id删除", notes="浏览记录表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		wlBrowsingRecordService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "浏览记录表-批量删除")
	@ApiOperation(value="浏览记录表-批量删除", notes="浏览记录表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.wlBrowsingRecordService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "浏览记录表-通过id查询")
	@ApiOperation(value="浏览记录表-通过id查询", notes="浏览记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		WlBrowsingRecord wlBrowsingRecord = wlBrowsingRecordService.getById(id);
		if(wlBrowsingRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wlBrowsingRecord);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param wlBrowsingRecord
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, WlBrowsingRecord wlBrowsingRecord) {
        return super.exportXls(request, wlBrowsingRecord, WlBrowsingRecord.class, "浏览记录表");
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
        return super.importExcel(request, response, WlBrowsingRecord.class);
    }

}
