package com.base.modules.wms.busi.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.entity.BusiTaskYiku;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;
import com.base.modules.wms.busi.service.IBusiTaskYikuService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.MyBeanUtils;
import com.base.modules.wms.util.WmsStockUtil;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import com.base.modules.wms.busi.entity.BusiTaskYikuHis;
import com.base.modules.wms.busi.service.IBusiTaskYikuHisService;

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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 移库历史任务
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Api(tags="移库历史任务")
@RestController
@RequestMapping("/busi/busiTaskYikuHis")
@Slf4j
public class BusiTaskYikuHisController extends BaseController<BusiTaskYikuHis, IBusiTaskYikuHisService> {
	@Autowired
	private IBusiTaskYikuHisService busiTaskYikuHisService;
	 @Autowired
	 private ISysDictService sysDictService;
	 @Autowired
	 private IBusiTaskYikuService busiTaskYikuService;

	 @Autowired
	 private IBusiStockWvService busiStockWvService;

	 @Autowired
	 private IBusiStockFreezeService busiStockFreezeService;

	 @Autowired
	 private ILWWmsPdaService ilwWmsPdaService;

	 @Autowired
	 private IBaseBinService binService;
	/**
	 * 分页列表查询
	 *
	 * @param busiTaskYikuHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "移库历史任务-分页列表查询")
	@ApiOperation(value="移库历史任务-分页列表查询", notes="移库历史任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskYikuHis busiTaskYikuHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		BusiTaskYikuHis busiTaskYikuHis1 = new BusiTaskYikuHis();
		BeanUtils.copyProperties(busiTaskYikuHis,busiTaskYikuHis1);
		busiTaskYikuHis.setDealStatus("");
		QueryWrapper<BusiTaskYikuHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskYikuHis, req.getParameterMap());
		Page<BusiTaskYikuHis> page = new Page<BusiTaskYikuHis>(pageNo, pageSize);
		if ("1".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.ne("service_code", "");
			queryWrapper.isNotNull("service_code");
		}else if("0".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.and(q -> {
				q.eq("service_code", "").or().isNull("service_code");
			});
			List<DictModel> taskTypeByruleNO = sysDictService.getDictItems("linkTypetosap");
			List<String> tasktype =  new ArrayList<>();
			for (DictModel dictModel : taskTypeByruleNO) {
				tasktype.add(dictModel.getText());
			}
			queryWrapper.in("link_type", tasktype);
		}
		IPage<BusiTaskYikuHis> pageList = busiTaskYikuHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskYikuHis
	 * @return
	 */
	@AutoLog(value = "移库历史任务-添加")
	@ApiOperation(value="移库历史任务-添加", notes="移库历史任务-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskYikuHis busiTaskYikuHis) {
		busiTaskYikuHisService.save(busiTaskYikuHis);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskYikuHis
	 * @return
	 */
	@AutoLog(value = "移库历史任务-编辑")
	@ApiOperation(value="移库历史任务-编辑", notes="移库历史任务-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskYikuHis busiTaskYikuHis) {
		busiTaskYikuHisService.updateById(busiTaskYikuHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "移库历史任务-通过id删除")
	@ApiOperation(value="移库历史任务-通过id删除", notes="移库历史任务-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskYikuHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "移库历史任务-批量删除")
	@ApiOperation(value="移库历史任务-批量删除", notes="移库历史任务-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskYikuHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "移库历史任务-通过id查询")
	@ApiOperation(value="移库历史任务-通过id查询", notes="移库历史任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskYikuHis busiTaskYikuHis = busiTaskYikuHisService.getById(id);
		if(busiTaskYikuHis==null) {
			return Result.error("C134(01):移库历史任务-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskYikuHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskYikuHis
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskYikuHis busiTaskYikuHis) {

		BusiTaskYikuHis busiTaskYikuHis1 = new BusiTaskYikuHis();
		BeanUtils.copyProperties(busiTaskYikuHis,busiTaskYikuHis1);
		busiTaskYikuHis.setDealStatus("");
		// Step.1 组装查询条件查询数据
		QueryWrapper<BusiTaskYikuHis> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskYikuHis, request.getParameterMap());
		if ("1".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.ne("service_code", "");
			queryWrapper.isNotNull("service_code");
		}else if("0".equals(busiTaskYikuHis1.getDealStatus())){
			queryWrapper.and(q -> {
				q.eq("service_code", "").or().isNull("service_code");
			});
			List<DictModel> taskTypeByruleNO = sysDictService.getDictItems("linkTypetosap");
			List<String> tasktype =  new ArrayList<>();
			for (DictModel dictModel : taskTypeByruleNO) {
				tasktype.add(dictModel.getText());
			}
			queryWrapper.in("link_type", tasktype);
		}

		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		//Step.2 获取导出数据
		List<BusiTaskYikuHis> queryList = busiTaskYikuHisService.list(queryWrapper);
		// 过滤选中数据
		String selections = request.getParameter("selections");
		List<BusiTaskYikuHis> busiTaskImHisList = new ArrayList<BusiTaskYikuHis>();
		if (oConvertUtils.isEmpty(selections)) {
			busiTaskImHisList = queryList;
		} else {
			List<String> selectionList = Arrays.asList(selections.split(","));
			busiTaskImHisList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
		}

		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		ExportParams exportParams =new ExportParams("移库历史任务", "导出人:" + sysUser.getRealname(), "移库历史任务");
		exportParams.setType(ExcelType.XSSF);
		mv.addObject(NormalExcelConstants.FILE_NAME, "移库历史任务");
		mv.addObject(NormalExcelConstants.CLASS, BusiTaskYikuHis.class);
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		mv.addObject(NormalExcelConstants.DATA_LIST, busiTaskImHisList);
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
				List<BusiTaskYikuHis> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiTaskYikuHis.class, params);
				List<BusiTaskYiku> list1 = new ArrayList<>();
				for (BusiTaskYikuHis busiTaskYikuHis : list) {
					LambdaQueryWrapper<BusiStockWv> busiStockWvLambdaQueryWrapper = new LambdaQueryWrapper<>();
					busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStackNo,busiTaskYikuHis.getStackNo());
					busiStockWvLambdaQueryWrapper.isNotNull(BusiStockWv::getStorTypeNo);
					busiStockWvLambdaQueryWrapper.isNotNull(BusiStockWv::getStorageCode);
					busiStockWvLambdaQueryWrapper.gt(BusiStockWv::getStockNum, 0);
					busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStorageType, "lp");
					List<BusiStockWv> list2 = busiStockWvService.list(busiStockWvLambdaQueryWrapper);
					if (CollectionUtil.isEmpty(list2)){
						return Result.error(String.format("C134(04):%s未找到对应库存",busiTaskYikuHis.getStackNo()));
					}else {
						if (busiTaskYikuHis.getTarStorage()!=null){
							if (busiTaskYikuHis.getTarStorage().equals(list2.get(0).getStorageCode())){
								return Result.error(String.format("C134(07):%s,%s相同储位不允许移库",list2.get(0).getStorageCode(),list2.get(0).getStackNo()));
							}
						}
					}
					LambdaQueryWrapper<BusiStockFreeze> busiStockFreezeLambdaQueryWrapper = new LambdaQueryWrapper<>();
					busiStockFreezeLambdaQueryWrapper.eq(BusiStockFreeze::getStackNo,busiTaskYikuHis.getStackNo());
					busiStockFreezeLambdaQueryWrapper.eq(BusiStockFreeze::getFreezeStatus,"0");
					List<BusiStockFreeze> list3 = busiStockFreezeService.list(busiStockFreezeLambdaQueryWrapper);
					if (CollectionUtil.isNotEmpty(list3)){
						return Result.error(String.format("C134(05):%s该箱码已被冻结不允许移库",busiTaskYikuHis.getStackNo()));
					}
					LambdaQueryWrapper<BaseBin> baseBinLambdaQueryWrapper = new LambdaQueryWrapper<>();
					baseBinLambdaQueryWrapper.eq(BaseBin::getBinNo,busiTaskYikuHis.getTarStorage());
					baseBinLambdaQueryWrapper.eq(BaseBin::getStopUsing,"0");
					List<BaseBin> list4 = binService.list(baseBinLambdaQueryWrapper);
					if (CollectionUtil.isEmpty(list4)){
						return Result.error(String.format("C134(06):%s请检查该仓位是否存在或是否启用！",busiTaskYikuHis.getTarStorage()));
					}

				}

				for (BusiTaskYikuHis busiTaskYikuHis : list) {
					LambdaQueryWrapper<BusiStockWv> busiStockWvLambdaQueryWrapper = new LambdaQueryWrapper<>();
					busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStackNo,busiTaskYikuHis.getStackNo());
					busiStockWvLambdaQueryWrapper.isNotNull(BusiStockWv::getStorTypeNo);
					busiStockWvLambdaQueryWrapper.isNotNull(BusiStockWv::getStorageCode);
					busiStockWvLambdaQueryWrapper.gt(BusiStockWv::getStockNum, 0);
					busiStockWvLambdaQueryWrapper.eq(BusiStockWv::getStorageType, "lp");
					List<BusiStockWv> list6 = busiStockWvService.list(busiStockWvLambdaQueryWrapper);
					ApiEntity apiEntity = new ApiEntity();
					apiEntity.setListType("yiku");
					apiEntity.setQuery01("移库");
					//扫描数量
					apiEntity.setQuery02(String.valueOf(list6.size()));
					apiEntity.setQuery04("");
					//库存数量
					apiEntity.setQuery03(String.valueOf(busiTaskYikuHis.getTaskNum()));
					//库位编码
					apiEntity.setQuery05(busiTaskYikuHis.getTarStorage());
					apiEntity.setQuery06("");
					//箱码
					apiEntity.setQuery27(busiTaskYikuHis.getStackNo());
					String uniqueNo = WmsStockUtil.getUniqueNo(list6.get(0));
					//库存唯一标识
					apiEntity.setQuery28(uniqueNo);
					apiEntity.setQuery30("确认");
					Result<?> updaeTaskType01 = ilwWmsPdaService.updaeTaskType01(apiEntity);
					log.info("移库:"+ JSON.toJSONString(updaeTaskType01));
				}

//				busiTaskYikuHisService.saveBatch(list);
//				busiTaskYikuService.saveBatch(list1);
				return Result.OK("文件导入成功！数据行数:" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(),e);
				return Result.error("C134(02):文件导入失败:%s",e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C134(03):文件导入失败！");
	}


 }
