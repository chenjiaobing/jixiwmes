package com.base.boot.basecloud.wms.inventory.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockSeq;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockSeqService;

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
 * @Description: 库存排序表
 * @Author: base-boot
 * @Date:   2023-03-29
 * @Version: V1.0
 */
@Api(tags="库存排序表")
@RestController
@RequestMapping("/busi/busiStockSeq")
@Slf4j
public class BusiStockSeqController extends BaseController<BusiStockSeq, IBusiStockSeqService> {
	@Autowired
	private IBusiStockSeqService busiStockSeqService;

	/**
	 * 分页列表查询
	 *
	 * @param busiStockSeq
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "库存排序表-分页列表查询")
	@ApiOperation(value="库存排序表-分页列表查询", notes="库存排序表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiStockSeq busiStockSeq,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiStockSeq> queryWrapper = QueryGenerator.initQueryWrapper(busiStockSeq, req.getParameterMap());
		Page<BusiStockSeq> page = new Page<BusiStockSeq>(pageNo, pageSize);
		IPage<BusiStockSeq> pageList = busiStockSeqService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiStockSeq
	 * @return
	 */
	@AutoLog(value = "库存排序表-添加")
	@ApiOperation(value="库存排序表-添加", notes="库存排序表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiStockSeq busiStockSeq) {
		busiStockSeqService.save(busiStockSeq);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiStockSeq
	 * @return
	 */
	@AutoLog(value = "库存排序表-编辑")
	@ApiOperation(value="库存排序表-编辑", notes="库存排序表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiStockSeq busiStockSeq) {
		busiStockSeqService.updateById(busiStockSeq);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "库存排序表-通过id删除")
	@ApiOperation(value="库存排序表-通过id删除", notes="库存排序表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiStockSeqService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "库存排序表-批量删除")
	@ApiOperation(value="库存排序表-批量删除", notes="库存排序表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiStockSeqService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "库存排序表-通过id查询")
	@ApiOperation(value="库存排序表-通过id查询", notes="库存排序表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiStockSeq busiStockSeq = busiStockSeqService.getById(id);
		if(busiStockSeq==null) {
			return Result.error("C110(01):库存排序表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiStockSeq);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiStockSeq
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiStockSeq busiStockSeq) {
        return super.exportXls(request, busiStockSeq, BusiStockSeq.class, "库存排序表");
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
        return super.importExcel(request, response, BusiStockSeq.class);
    }

}
