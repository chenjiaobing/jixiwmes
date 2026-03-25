package com.base.modules.jeewl.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.Makt;
import com.base.modules.jeewl.service.IMaktService;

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
 * @Description: makt
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Api(tags="makt")
@RestController
@RequestMapping("/jeewl/makt")
@Slf4j
public class MaktController extends BaseController<Makt, IMaktService> {
	@Autowired
	private IMaktService maktService;

	/**
	 * 分页列表查询
	 *
	 * @param makt
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "makt-分页列表查询")
	@ApiOperation(value="makt-分页列表查询", notes="makt-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Makt makt,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Makt> queryWrapper = QueryGenerator.initQueryWrapper(makt, req.getParameterMap());
		Page<Makt> page = new Page<Makt>(pageNo, pageSize);
		IPage<Makt> pageList = maktService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param makt
	 * @return
	 */
	@AutoLog(value = "makt-添加")
	@ApiOperation(value="makt-添加", notes="makt-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Makt makt) {
		maktService.save(makt);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param makt
	 * @return
	 */
	@AutoLog(value = "makt-编辑")
	@ApiOperation(value="makt-编辑", notes="makt-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Makt makt) {
		maktService.updateById(makt);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "makt-通过id删除")
	@ApiOperation(value="makt-通过id删除", notes="makt-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		maktService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "makt-批量删除")
	@ApiOperation(value="makt-批量删除", notes="makt-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.maktService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "makt-通过id查询")
	@ApiOperation(value="makt-通过id查询", notes="makt-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Makt makt = maktService.getById(id);
		if(makt==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(makt);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param makt
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Makt makt) {
        return super.exportXls(request, makt, Makt.class, "makt");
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
        return super.importExcel(request, response, Makt.class);
    }

	 /**
	  * 同步ItmAKT
	  */
	 @GetMapping(value = "/getItmAKT/{budat}")
	 public Result<?> getItmAKT(@PathVariable("budat") String budat) {
		 String res = "操作成功";
		 try {

			 return Result.ok(res);
		 } catch (Exception e) {
			 res = "操作失败";
			 return Result.error(res);
		 }

	 }

}
