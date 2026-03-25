package com.base.modules.jeewl.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeewl.entity.Csku;
import com.base.modules.jeewl.service.ICskuService;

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
 * @Description: csku
 * @Author: base-boot
 * @Date:   2022-03-29
 * @Version: V1.0
 */
@Api(tags="csku")
@RestController
@RequestMapping("/jeewl/csku")
@Slf4j
public class CskuController extends BaseController<Csku, ICskuService> {
	@Autowired
	private ICskuService cskuService;

	/**
	 * 分页列表查询
	 *
	 * @param csku
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "csku-分页列表查询")
	@ApiOperation(value="csku-分页列表查询", notes="csku-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Csku csku,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Csku> queryWrapper = QueryGenerator.initQueryWrapper(csku, req.getParameterMap());
		Page<Csku> page = new Page<Csku>(pageNo, pageSize);
		IPage<Csku> pageList = cskuService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param csku
	 * @return
	 */
	@AutoLog(value = "csku-添加")
	@ApiOperation(value="csku-添加", notes="csku-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Csku csku) {
		cskuService.save(csku);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param csku
	 * @return
	 */
	@AutoLog(value = "csku-编辑")
	@ApiOperation(value="csku-编辑", notes="csku-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Csku csku) {
		cskuService.updateById(csku);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "csku-通过id删除")
	@ApiOperation(value="csku-通过id删除", notes="csku-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		cskuService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "csku-批量删除")
	@ApiOperation(value="csku-批量删除", notes="csku-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cskuService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "csku-通过id查询")
	@ApiOperation(value="csku-通过id查询", notes="csku-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Csku csku = cskuService.getById(id);
		if(csku==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(csku);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param csku
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Csku csku) {
        return super.exportXls(request, csku, Csku.class, "csku");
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
        return super.importExcel(request, response, Csku.class);
    }

	 /**
	  * 同步ItCSKU
	  */
	 @GetMapping(value = "/getItCSKU/{budat}")
	 public Result<?> getItCSKU(@PathVariable("budat") String budat) {
		 String res = "操作成功";
		 try {

			 return Result.ok(res);
		 } catch (Exception e) {
			 res = "操作失败";
			 return Result.error(res);
		 }

	 }

}
