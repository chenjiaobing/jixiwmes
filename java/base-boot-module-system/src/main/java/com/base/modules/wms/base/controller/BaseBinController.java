package com.base.modules.wms.base.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.vo.KwPicDataDTO;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.util.MyBeanUtils;
import com.base.modules.wms.util.WmsStockUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="仓位定义")
@RestController
@RequestMapping("/base/baseBin")
@Slf4j
public class BaseBinController extends BaseController<BaseBin, IBaseBinService> {
	@Autowired
	private IBaseBinService baseBinService;
    @Autowired
	private WmsStockUtil wmsStockUtil;
	/**
	 * 分页列表查询
	 *
	 * @param baseBin
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "仓位定义-分页列表查询")
	@ApiOperation(value="仓位定义-分页列表查询", notes="仓位定义-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseBin baseBin,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseBin> queryWrapper = QueryGenerator.initQueryWrapper(baseBin, req.getParameterMap());
		Page<BaseBin> page = new Page<BaseBin>(pageNo, pageSize);
		IPage<BaseBin> pageList = baseBinService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 @AutoLog(value = "获取仓位图数据")
	 @ApiOperation(value = "获取仓位图数据", notes = "获取仓位图数据")
	 @GetMapping(value = "/getKwPicData")
	 public Result<?> getKwPicData(KwPicDataDTO param) {
		 QueryWrapper<BaseBin> queryWrapper = new QueryWrapper<>();
		 if(!StringUtils.isEmpty(param.getStoreCode())){
			 queryWrapper.eq("warehouse_code",param.getStoreCode());
		 }
		 if(!StringUtils.isEmpty(param.getKwCode())){
			 queryWrapper.like("bin_No",param.getKwCode());
		 }
		 List<BaseBin> list = baseBinService.list(queryWrapper);
		 JSONArray jsonArray = new JSONArray();
			 for (BaseBin datum : list) {
				 JSONObject jsonObject = new JSONObject();
				 jsonObject.put("bin_store", datum.getWarehouseCode());
				 jsonObject.put("binid", datum.getBinNo());
				 List<BusiStockWv> stock = wmsStockUtil.getStock(datum.getWarehouseCode(), datum.getBinNo());
				String desc = "";
				 // TODO: 2022/4/15 需读取库存数据

				 if(CollectionUtil.isNotEmpty(stock)){
					 jsonObject.put("tincount", stock.size());
					 for (BusiStockWv busiStockWv : stock) {
						 if(StringUtils.isEmpty(desc)){
							 desc =  busiStockWv.getMaterialCode()+","+busiStockWv.getMaterialName()+","+busiStockWv.getStockNum();
						 }else {
							 desc = desc+";"+ busiStockWv.getMaterialCode()+","+busiStockWv.getMaterialName()+","+busiStockWv.getStockNum();

						 }
					 }
				 }else{
					 jsonObject.put("tincount", "0");
				 }
				 jsonObject.put("des", desc);

				 try{
					 if("1".equals(param.getType())){//反向排列
						 try{
							 int hangshuint = Integer.parseInt(param.getRowNum());
							 int xnode =  Integer.parseInt(datum.getAxisX());

							 jsonObject.put("xnode", hangshuint+1-xnode);
						 }catch (Exception e){
						 }
					 }else{
						 jsonObject.put("xnode", datum.getAxisX());
					 }
					 jsonObject.put("ynode", datum.getAxisY());
					 jsonObject.put("znode", datum.getAxisZ());
					 jsonObject.put("colour", "red");
					 // TODO: 2022/4/15
				 }catch (Exception e){
					 throw new JeecgBootException("请输入数字!");
				 }
				 jsonArray.add(jsonObject);
			 }
		 Map<String,Object> resultMap = new HashMap<>();
		 resultMap.put("dataList",jsonArray);
		 resultMap.put("size",jsonArray.size());
		 return Result.ok(resultMap.toString());
	 }
	/**
	 *   添加
	 *
	 * @param baseBin
	 * @return
	 */
	@AutoLog(value = "仓位定义-添加")
	@ApiOperation(value="仓位定义-添加", notes="仓位定义-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseBin baseBin) {
		baseBinService.save(baseBin);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseBin
	 * @return
	 */
	@AutoLog(value = "仓位定义-编辑")
	@ApiOperation(value="仓位定义-编辑", notes="仓位定义-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseBin baseBin) {
		baseBinService.updateById(baseBin);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓位定义-通过id删除")
	@ApiOperation(value="仓位定义-通过id删除", notes="仓位定义-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseBinService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "仓位定义-批量删除")
	@ApiOperation(value="仓位定义-批量删除", notes="仓位定义-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseBinService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓位定义-通过id查询")
	@ApiOperation(value="仓位定义-通过id查询", notes="仓位定义-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseBin baseBin = baseBinService.getById(id);
		if(baseBin==null) {
			return Result.error("C055(01):仓位定义-通过id查询,未找到对应数据");
		}
		return Result.OK(baseBin);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseBin
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseBin baseBin) {
        return super.exportXls(request, baseBin, BaseBin.class, "仓位定义");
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
//        return super.importExcel(request, response, BaseBin.class);
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BaseBin> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseBin.class, params);
				List<BaseBin> listsave = new ArrayList<>();
				long start = System.currentTimeMillis();
				int i =0;
				for (BaseBin baseBin : list) {
					if(StringUtils.isEmpty(baseBin.getBinNo())||StringUtils.isEmpty(baseBin.getBinBarCode())){
						continue;
					}
					LambdaQueryWrapper<BaseBin> queryWrapper = new LambdaQueryWrapper<>();
					queryWrapper.eq(BaseBin::getBinNo,baseBin.getBinNo());
					queryWrapper.eq(BaseBin::getWarehouseCode,baseBin.getWarehouseCode());
					BaseBin one = baseBinService.getOne(queryWrapper,false);
					if(one!=null){
						i++;
						MyBeanUtils.copyBeanNotNull2Bean(baseBin,one);
						baseBinService.updateById(one);
					}else{
						BaseBin save = new BaseBin();
						BeanUtils.copyProperties(baseBin,save);
						listsave.add(save);
					}
				}
				baseBinService.saveBatch(listsave);
				log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
				return Result.ok("文件导入成功！新增数据行数：" + list.size()+"修改数据行数：" + i);
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C055(02):文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.error("C055(03):文件导入失败！");
    }
}
