package com.base.modules.jeewl.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.Ckis;
import com.base.modules.jeewl.service.ICkisService;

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
 * @Description: ckis
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Api(tags="ckis")
@RestController
@RequestMapping("/jeewl/ckis")
@Slf4j
public class CkisController extends BaseController<Ckis, ICkisService> {
	@Autowired
	private ICkisService ckisService;

	/**
	 * 分页列表查询
	 *
	 * @param ckis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "ckis-分页列表查询")
	@ApiOperation(value="ckis-分页列表查询", notes="ckis-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Ckis ckis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Ckis> queryWrapper = QueryGenerator.initQueryWrapper(ckis, req.getParameterMap());
		Page<Ckis> page = new Page<Ckis>(pageNo, pageSize);
		IPage<Ckis> pageList = ckisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ckis
	 * @return
	 */
	@AutoLog(value = "ckis-添加")
	@ApiOperation(value="ckis-添加", notes="ckis-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Ckis ckis) {
		ckisService.save(ckis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ckis
	 * @return
	 */
	@AutoLog(value = "ckis-编辑")
	@ApiOperation(value="ckis-编辑", notes="ckis-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Ckis ckis) {
		ckisService.updateById(ckis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ckis-通过id删除")
	@ApiOperation(value="ckis-通过id删除", notes="ckis-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		ckisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "ckis-批量删除")
	@ApiOperation(value="ckis-批量删除", notes="ckis-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ckisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ckis-通过id查询")
	@ApiOperation(value="ckis-通过id查询", notes="ckis-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Ckis ckis = ckisService.getById(id);
		if(ckis==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ckis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ckis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Ckis ckis) {
        return super.exportXls(request, ckis, Ckis.class, "ckis");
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
        return super.importExcel(request, response, Ckis.class);
    }

	 /**
	  * 同步ITCKIS
	  */
	 @GetMapping(value = "/getItCKIS/{budat}")
	 public Result<?> getItCKIS(@PathVariable("budat") String budat) {
		 String res = "操作成功";
		 try {

			 return Result.ok(res);
		 } catch (Exception e) {
			 res = "操作失败";
			 return Result.error(res);
		 }

	 }

}
