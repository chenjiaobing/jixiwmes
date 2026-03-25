package com.base.modules.wms.busi.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.oConvertUtils;
import com.base.modules.wms.base.entity.BaseUser;
import com.base.modules.wms.base.service.IBaseUserService;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.entity.BusiTaskPandian;
import com.base.modules.wms.busi.service.IBusiTaskPandianService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

/**
 * @Description: 任务-盘点
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-盘点")
@RestController
@RequestMapping("/busi/busiTaskPandian")
@Slf4j
public class BusiTaskPandianController extends BaseController<BusiTaskPandian, IBusiTaskPandianService> {
	@Autowired
	private IBusiTaskPandianService busiTaskPandianService;
	 @Autowired
	 private IBaseUserService userService;
@Autowired
private com.base.modules.wms.busi.webapi.webApiPostControler webApiPostControler;

	@Autowired
	private IBusiImBoxService iBusiImBoxService;

	 /**
	  * 任务批量分配
	  *
	  * @param taskIds
	  * @param userId
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "任务-入库-任务批量分配")
	 @ApiOperation(value="任务-入库-任务批量分配", notes="任务-入库-任务批量分配")
	 @GetMapping(value = "/pickTask")
	 public Result<?> pickTask(@RequestParam(name="taskIds") String taskIds,
							   @RequestParam(name="userId") String userId,
							   HttpServletRequest req) {
		 BaseUser user = userService.getById(userId);
		 String userNo = user.getUserNo();
		 LambdaQueryWrapper<BusiTaskPandian> qwIm = new LambdaQueryWrapper<>();
		 qwIm.in(BusiTaskPandian::getId,Arrays.asList(taskIds.split(",")));
		 List<BusiTaskPandian> taskIms = busiTaskPandianService.list(qwIm);
		 for (BusiTaskPandian taskIm : taskIms) {
			 taskIm.setOperUser(userNo);
			 busiTaskPandianService.updateById(taskIm);
		 }
		 return Result.OK();
	 }

	 /**
	 * 分页列表查询
	 *
	 * @param busiTaskPandian
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-盘点-分页列表查询")
	@ApiOperation(value="任务-盘点-分页列表查询", notes="任务-盘点-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskPandian busiTaskPandian,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiTaskPandian> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskPandian, req.getParameterMap());
		Page<BusiTaskPandian> page = new Page<BusiTaskPandian>(pageNo, pageSize);
		IPage<BusiTaskPandian> pageList = busiTaskPandianService.page(page, queryWrapper);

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
	 * @param busiTaskPandian
	 * @return
	 */
	@AutoLog(value = "任务-盘点-添加")
	@ApiOperation(value="任务-盘点-添加", notes="任务-盘点-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskPandian busiTaskPandian) {
		busiTaskPandianService.save(busiTaskPandian);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskPandian
	 * @return
	 */
	@AutoLog(value = "任务-盘点-编辑")
	@ApiOperation(value="任务-盘点-编辑", notes="任务-盘点-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskPandian busiTaskPandian) {
		busiTaskPandianService.updateById(busiTaskPandian);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-盘点-通过id删除")
	@ApiOperation(value="任务-盘点-通过id删除", notes="任务-盘点-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskPandianService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-盘点-批量删除")
	@ApiOperation(value="任务-盘点-批量删除", notes="任务-盘点-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskPandianService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-盘点-通过id查询")
	@ApiOperation(value="任务-盘点-通过id查询", notes="任务-盘点-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskPandian busiTaskPandian = busiTaskPandianService.getById(id);
		if(busiTaskPandian==null) {
			return Result.error("C127(01):任务-盘点-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskPandian);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskPandian
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskPandian busiTaskPandian) {
		// Step.1 组装查询条件
		busiTaskPandian.setTaskStatus("wwc");
		QueryWrapper<BusiTaskPandian> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskPandian, request.getParameterMap());
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		List<BusiTaskPandian> queryList = busiTaskPandianService.list(queryWrapper);
		String selections=request.getParameter("selections");
		List<BusiTaskPandian> busiTaskPandianList = new ArrayList<BusiTaskPandian>();
		if (oConvertUtils.isEmpty(selections)) {
			busiTaskPandianList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiTaskPandianList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}
		ExportParams exportParams = new ExportParams("盘点在线任务", "导出人:" + sysUser.getRealname(), "盘点在线任务");
		exportParams.setType(ExcelType.XSSF);
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.FILE_NAME, "盘点在线任务");
		mv.addObject(NormalExcelConstants.CLASS, BusiTaskPandian.class);
 		mv.addObject(NormalExcelConstants.DATA_LIST, busiTaskPandianList);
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
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiTaskPandian> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiTaskPandian.class, params);
 				for (BusiTaskPandian page : list) {
					BusiTaskPandian byId = busiTaskPandianService.getById(page.getId());
 					webApiPostControler.pdFinish(byId,request);
 				}
 				return Result.OK("文件导入成功！数据行数:" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(),e);
				return Result.error("C127(02):文件导入失败:%s",e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C127(03):文件导入失败！");

    }

}
