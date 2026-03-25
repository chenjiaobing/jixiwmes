package com.base.modules.wms.busi.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.oConvertUtils;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.entity.BusiTaskPandianHis;
import com.base.modules.wms.busi.service.IBusiTaskPandianHisService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.BUSI_STATUS_ONE;

/**
 * @Description: 历史任务-盘点
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="历史任务-盘点")
@RestController
@RequestMapping("/busi/busiTaskPandianHis")
@Slf4j
public class BusiTaskPandianHisController extends BaseController<BusiTaskPandianHis, IBusiTaskPandianHisService> {
	@Autowired
	private IBusiTaskPandianHisService busiTaskPandianHisService;

	@Autowired
	private IBusiImBoxService iBusiImBoxService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskPandianHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-分页列表查询")
	@ApiOperation(value="历史任务-盘点-分页列表查询", notes="历史任务-盘点-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskPandianHis busiTaskPandianHis,
								   @RequestParam(name="pageNo", defaultValue=BUSI_STATUS_ONE) Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String attr1 = busiTaskPandianHis.getAttr1();
		busiTaskPandianHis.setAttr1(null);
		QueryWrapper<BusiTaskPandianHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskPandianHis, req.getParameterMap());
		Page<BusiTaskPandianHis> page = new Page<BusiTaskPandianHis>(pageNo, pageSize);
		if (BUSI_STATUS_ONE.equals(attr1)) {
			queryWrapper.apply("task_num > complete_num");
		}
		IPage<BusiTaskPandianHis> pageList = busiTaskPandianHisService.page(page, queryWrapper);

        if (CollectionUtils.isNotEmpty(pageList.getRecords())){
			pageList.getRecords().stream().forEach(item->{
				if(StringUtils.isNotBlank(item.getStackNo())){
					LambdaQueryWrapper<BusiImBox> w = new LambdaQueryWrapper<>();
					w.isNotNull(BusiImBox::getAttr3);
					w.ne(BusiImBox::getAttr3,"");
					w.eq(BusiImBox::getBoxNo,item.getStackNo());
					List<BusiImBox> list = iBusiImBoxService.list(w);
					if (CollectionUtils.isNotEmpty(list)){
						item.setUseType(list.get(0).getAttr3());
					}
				}
			});
		}
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskPandianHis
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-添加")
	@ApiOperation(value="历史任务-盘点-添加", notes="历史任务-盘点-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskPandianHis busiTaskPandianHis) {
		busiTaskPandianHisService.save(busiTaskPandianHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskPandianHis
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-编辑")
	@ApiOperation(value="历史任务-盘点-编辑", notes="历史任务-盘点-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskPandianHis busiTaskPandianHis) {
		busiTaskPandianHisService.updateById(busiTaskPandianHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-通过id删除")
	@ApiOperation(value="历史任务-盘点-通过id删除", notes="历史任务-盘点-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskPandianHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-批量删除")
	@ApiOperation(value="历史任务-盘点-批量删除", notes="历史任务-盘点-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskPandianHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "历史任务-盘点-通过id查询")
	@ApiOperation(value="历史任务-盘点-通过id查询", notes="历史任务-盘点-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskPandianHis busiTaskPandianHis = busiTaskPandianHisService.getById(id);
		if(busiTaskPandianHis==null) {
			return Result.error("C128(01):历史任务-盘点-通过id查询,[id:%s]未找到对应数据未找到对应数据",id);
		}
		return Result.OK(busiTaskPandianHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskPandianHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskPandianHis busiTaskPandianHis) {
		// Step.1 组装查询条件
		QueryWrapper<BusiTaskPandianHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskPandianHis, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		List<BusiTaskPandianHis> queryList = busiTaskPandianHisService.list(queryWrapper);
		String selections=request.getParameter("selections");
		List<BusiTaskPandianHis> busiTaskPandianHisList = new ArrayList<BusiTaskPandianHis>();
		if (oConvertUtils.isEmpty(selections)) {
			busiTaskPandianHisList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiTaskPandianHisList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}

		ExportParams exportParams = new ExportParams("盘点历史任务", "导出人:" + sysUser.getRealname(), "盘点历史任务");
		exportParams.setType(ExcelType.XSSF);
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.FILE_NAME, "盘点历史任务");
		mv.addObject(NormalExcelConstants.CLASS, BusiTaskPandianHis.class);
		mv.addObject(NormalExcelConstants.DATA_LIST, busiTaskPandianHisList);
		return mv;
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
        return super.importExcel(request, response, BusiTaskPandianHis.class);
    }

}
