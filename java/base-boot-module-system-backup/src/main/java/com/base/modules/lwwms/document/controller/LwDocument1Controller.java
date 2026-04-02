package com.base.modules.lwwms.document.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.base.common.system.query.QueryGenerator;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.lwwms.document.entity.LwDocument;
import com.base.modules.lwwms.document.entity.LwDocumentItem;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.document.service.ILwDocumentService;
import lombok.extern.slf4j.Slf4j;
import com.base.common.system.base.controller.BaseController;
import com.base.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.ModelAndView;
import java.util.Arrays;
import org.jeecg.common.util.oConvertUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

 /**
 * @Description: 单据表
 * @Author: base-boot
 * @Date:   2023-05-18
 * @Version: V1.0
 */
@Api(tags="单据表")
@RestController
@RequestMapping("/document1/lwDocument")
@Slf4j
public class LwDocument1Controller extends BaseController<LwDocument, ILwDocumentService> {

	@Autowired
	private ILwDocumentService lwDocumentService;

	@Autowired
	private ILwDocumentItemService lwDocumentItemService;



	/*---------------------------------主表处理-begin-------------------------------------*/

	/**
	 * 分页列表查询
	 * @param lwDocument
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "单据表-分页列表查询")
	@ApiOperation(value="单据表-分页列表查询", notes="单据表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LwDocument lwDocument,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LwDocument> queryWrapper = QueryGenerator.initQueryWrapper(lwDocument, req.getParameterMap());
		Page<LwDocument> page = new Page<LwDocument>(pageNo, pageSize);
		IPage<LwDocument> pageList = lwDocumentService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
     *   下达生产入库预预热单
     * @param lwDocument
     * @return
     */
    @AutoLog(value = "单据表-下达生产入库预预热单")
    @ApiOperation(value="单据表-下达生产入库预预热单", notes="单据表-下达生产入库预预热单")
    @PostMapping(value = "/distribute")
    public Result<?> distribute(@RequestBody LwDocument lwDocument) {
		String statusorder = lwDocument.getStatusorder();
		if ("已下发".equals(statusorder)){
			return Result.error("C016(01):无法进行重复下发");
		}
		String id = lwDocument.getId();
		UpdateWrapper<LwDocument> updateWrapper = new UpdateWrapper<>();
		updateWrapper.eq("id",id);
		updateWrapper.set("STATUSORDER","已下发");
		lwDocumentService.update(updateWrapper);
		List<LwDocumentItem> items = lwDocumentItemService.selectByMainId(id);
		lwDocument.setList(items);
//		sysRemoteApi.postBusiIm(lwDocument);
		return Result.OK("添加成功！");
    }

	 /**
	  *   添加
	  * @param lwDocument
	  * @return
	  */
	 @AutoLog(value = "单据表-添加")
	 @ApiOperation(value="单据表-添加", notes="单据表-添加")
	 @PostMapping(value = "/add")
	 public Result<?> add(@RequestBody LwDocument lwDocument) {
		 lwDocumentService.save(lwDocument);
		 return Result.OK("添加成功！");
	 }

    /**
     *  编辑
     * @param lwDocument
     * @return
     */
    @AutoLog(value = "单据表-编辑")
    @ApiOperation(value="单据表-编辑", notes="单据表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody LwDocument lwDocument) {
        lwDocumentService.updateById(lwDocument);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     * @param id
     * @return
     */
    @AutoLog(value = "单据表-通过id删除")
    @ApiOperation(value="单据表-通过id删除", notes="单据表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name="id",required=true) String id) {
        lwDocumentService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     * @param ids
     * @return
     */
    @AutoLog(value = "单据表-批量删除")
    @ApiOperation(value="单据表-批量删除", notes="单据表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
        this.lwDocumentService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 导出
     * @return
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LwDocument lwDocument) {
        return super.exportXls(request, lwDocument, LwDocument.class, "单据表");
    }

    /**
     * 导入
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, LwDocument.class);
    }
	/*---------------------------------主表处理-end-------------------------------------*/


    /*--------------------------------子表处理-lw_document_item-begin----------------------------------------------*/
	/**
	 * 通过主表ID查询
	 * @return
	 */
	@AutoLog(value = "lw_document_item-通过主表ID查询")
	@ApiOperation(value="lw_document_item-通过主表ID查询", notes="lw_document_item-通过主表ID查询")
	@GetMapping(value = "/listLwDocumentItemByMainId")
    public Result<?> listLwDocumentItemByMainId(LwDocumentItem lwDocumentItem,
												@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
												@RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
												HttpServletRequest req) {
        QueryWrapper<LwDocumentItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentItem, req.getParameterMap());
		queryWrapper.gt("WQMENGE",0);
        Page<LwDocumentItem> page = new Page<LwDocumentItem>(pageNo, pageSize);
        IPage<LwDocumentItem> pageList = lwDocumentItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

	/**
	 * 添加
	 * @param lwDocumentItem
	 * @return
	 */
	@AutoLog(value = "lw_document_item-添加")
	@ApiOperation(value="lw_document_item-添加", notes="lw_document_item-添加")
	@PostMapping(value = "/addLwDocumentItem")
	public Result<?> addLwDocumentItem(@RequestBody LwDocumentItem lwDocumentItem) {
		lwDocumentItemService.save(lwDocumentItem);
		return Result.OK("添加成功！");
	}

    /**
	 * 编辑
	 * @param lwDocumentItem
	 * @return
	 */
	@AutoLog(value = "lw_document_item-编辑")
	@ApiOperation(value="lw_document_item-编辑", notes="lw_document_item-编辑")
	@PutMapping(value = "/editLwDocumentItem")
	public Result<?> editLwDocumentItem(@RequestBody LwDocumentItem lwDocumentItem) {
		lwDocumentItemService.updateById(lwDocumentItem);
		return Result.OK("编辑成功!");
	}

	/**
	 * 通过id删除
	 * @param id
	 * @return
	 */
	@AutoLog(value = "lw_document_item-通过id删除")
	@ApiOperation(value="lw_document_item-通过id删除", notes="lw_document_item-通过id删除")
	@DeleteMapping(value = "/deleteLwDocumentItem")
	public Result<?> deleteLwDocumentItem(@RequestParam(name="id",required=true) String id) {
		lwDocumentItemService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 * 批量删除
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "lw_document_item-批量删除")
	@ApiOperation(value="lw_document_item-批量删除", notes="lw_document_item-批量删除")
	@DeleteMapping(value = "/deleteBatchLwDocumentItem")
	public Result<?> deleteBatchLwDocumentItem(@RequestParam(name="ids",required=true) String ids) {
	    this.lwDocumentItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

    /**
     * 导出
     * @return
     */
    @RequestMapping(value = "/exportLwDocumentItem")
    public ModelAndView exportLwDocumentItem(HttpServletRequest request, LwDocumentItem lwDocumentItem) {
		 // Step.1 组装查询条件
		 QueryWrapper<LwDocumentItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentItem, request.getParameterMap());
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 // Step.2 获取导出数据
		 List<LwDocumentItem> pageList = lwDocumentItemService.list(queryWrapper);
		 List<LwDocumentItem> exportList = null;

		 // 过滤选中数据
		 String selections = request.getParameter("selections");
		 if (oConvertUtils.isNotEmpty(selections)) {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 exportList = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		 } else {
			 exportList = pageList;
		 }

		 // Step.3 AutoPoi 导出Excel
		 ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		 mv.addObject(NormalExcelConstants.FILE_NAME, "lw_document_item"); //此处设置的filename无效 ,前端会重更新设置一下
		 mv.addObject(NormalExcelConstants.CLASS, LwDocumentItem.class);
		 mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("lw_document_item报表", "导出人:" + sysUser.getRealname(), "lw_document_item"));
		 mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
		 return mv;
    }

    /**
     * 导入
     * @return
     */
    @RequestMapping(value = "/importLwDocumentItem/{mainId}")
    public Result<?> importLwDocumentItem(HttpServletRequest request, HttpServletResponse response, @PathVariable("mainId") String mainId) {
		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		 for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			 MultipartFile file = entity.getValue();// 获取上传文件对象
			 ImportParams params = new ImportParams();
			 params.setTitleRows(2);
			 params.setHeadRows(1);
			 params.setNeedSave(true);
			 try {
				 List<LwDocumentItem> list = ExcelImportUtil.importExcel(file.getInputStream(), LwDocumentItem.class, params);
				 for (LwDocumentItem temp : list) {
                    temp.setOtid(mainId);
				 }
				 long start = System.currentTimeMillis();
				 lwDocumentItemService.saveBatch(list);
				 log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				 return Result.OK("文件导入成功！数据行数：" + list.size());
			 } catch (Exception e) {
				 log.error(e.getMessage(), e);
				 return Result.error("C016(02):文件导入失败:%s" + e.getMessage());
			 } finally {
				 try {
					 file.getInputStream().close();
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 return Result.error("C016(03):文件导入失败！");
    }

    /*--------------------------------子表处理-lw_document_item-end----------------------------------------------*/




}
