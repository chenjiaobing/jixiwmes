package com.base.modules.wms.busi.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.BusiScanGoods;
import com.base.modules.wms.busi.service.IBusiScanGoodsService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 物料扫描表
 * @Author: base-boot
 * @Date:   2022-11-30
 * @Version: V1.0
 */
@Api(tags="物料扫描表")
@RestController
@RequestMapping("/busi/busiScanGoods")
@Slf4j
public class BusiScanGoodsController extends BaseController<BusiScanGoods, IBusiScanGoodsService> {
	@Autowired
	private IBusiScanGoodsService busiScanGoodsService;
	@Autowired
	private ISysDictService sysDictService;
	@Autowired
	private WmsGenerateCodeUtil generateCodeUtil;

	/**
	 * 分页列表查询
	 *
	 * @param busiScanGoods
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "物料扫描表-分页列表查询")
	@ApiOperation(value="物料扫描表-分页列表查询", notes="物料扫描表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiScanGoods busiScanGoods,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiScanGoods> queryWrapper = QueryGenerator.initQueryWrapper(busiScanGoods, req.getParameterMap());
		Page<BusiScanGoods> page = new Page<BusiScanGoods>(pageNo, pageSize);
		IPage<BusiScanGoods> pageList = busiScanGoodsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiScanGoods
	 * @return
	 */
	@AutoLog(value = "物料扫描表-添加")
	@ApiOperation(value="物料扫描表-添加", notes="物料扫描表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiScanGoods busiScanGoods) {
		busiScanGoodsService.save(busiScanGoods);
		return Result.OK("添加成功！");
	}

	/**
	 *   添加
	 *
	 * @param busiScanGoodsVo
	 * @return
	 */
	@AutoLog(value = "物料扫描表-添加")
	@ApiOperation(value="物料扫描表-添加", notes="物料扫描表-添加")
	@PostMapping(value = "/addCommon")
	public Result<?> addCommon(@RequestBody BusiScanGoods busiScanGoodsVo) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String MaterialType = "";
		String pagePath = busiScanGoodsVo.getPath();//页面路径 也是数据字典
		String jsonContent = busiScanGoodsVo.getJsonContent();//获取JSON内容
		JSONObject jsonObject =  null;
		try{
			jsonObject =  JSON.parseObject(jsonContent);
		}catch (Exception e){
			e.printStackTrace();
		}
		//根据数据字典获取类型
		LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
		// 构造查询条件
		query.eq(true, SysDict::getDictCode, pagePath);
		List<SysDict> list = sysDictService.list(query);
		if(!CollectionUtils.isEmpty(list)) {
			SysDict sysDict = list.get(0);
			MaterialType  = sysDict.getDictName();
			String dictCode = sysDict.getDictCode();
			List<DictModel> ls = sysDictService.getDictItems(dictCode);
			for (DictModel l : ls) {
				// 字典文本 获取实体的值
				String jsonkey = l.getValue();
				//反射的实体属性方法
				String entity = l.getTitle();
				String jsonvalue =  jsonObject.getString(jsonkey);
				try{

				}catch (Exception e){
					e.printStackTrace();
				}
				WmsUtil.setEntityValue("busiScanGoods",busiScanGoodsVo,entity,jsonvalue);
			}
			String description = sysDict.getDescription();

			//根据类型获取字典列表
			busiScanGoodsVo.setScanType(MaterialType);
			if (login != null) {
				busiScanGoodsVo.setUserNo(login.getWorkNo());
			}
			String scanBatchNo = WmsGoodsUtil.getGoodsScanBatchNo(busiScanGoodsVo);
			busiScanGoodsVo.setScanBatchNo(scanBatchNo);
			busiScanGoodsVo.setCountStatus(CommonConstant.BUSI_SCAN_GOODS_COUNT_STATUS_WTJ);
			BusiScanGoods busiScanGoods = busiScanGoodsService.getByMarkNo(busiScanGoodsVo.getMarkNo());
			if (busiScanGoods == null || CommonConstant.BUSI_SCAN_GOODS_CF.equals(description)) {
				busiScanGoodsService.save(busiScanGoodsVo);
			}
			int count = busiScanGoodsService.countByScanBatchNo(scanBatchNo,CommonConstant.BUSI_SCAN_GOODS_COUNT_STATUS_WTJ);
			Map<String,Object> map = new HashMap<>();
			map.put("scanBatchNo",scanBatchNo);
			map.put("count",count);
			return Result.OK(map);
		}
		return Result.error("C104(01):物料扫描表-添加,配置错误");
	}

	/**
	 *  编辑
	 *
	 * @param busiScanGoods
	 * @return
	 */
	@AutoLog(value = "物料扫描表-编辑")
	@ApiOperation(value="物料扫描表-编辑", notes="物料扫描表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiScanGoods busiScanGoods) {
		busiScanGoodsService.updateById(busiScanGoods);
		return Result.OK("编辑成功!");
	}

	/**
	 *  获取统计数量并更新统计状态
	 *
	 * @param scanBatchNo
	 * @return
	 */
	@AutoLog(value = "物料扫描表-获取统计数量并更新统计状态")
	@ApiOperation(value="物料扫描表-获取统计数量并更新统计状态", notes="物料扫描表-获取统计数量并更新统计状态")
	@GetMapping(value = "/getCountByScanBatchNo")
	public Result<?> getCountByScanBatchNo(String scanBatchNo) {
		int count = 0;
		List<BusiScanGoods> list = busiScanGoodsService.getListByScanBatchNo(scanBatchNo,CommonConstant.BUSI_SCAN_GOODS_COUNT_STATUS_WTJ);
		if (!CollectionUtils.isEmpty(list)) {
			for (BusiScanGoods busiScanGoods : list) {
				busiScanGoods.setCountStatus(CommonConstant.BUSI_SCAN_GOODS_COUNT_STATUS_YTJ);
				busiScanGoodsService.updateById(busiScanGoods);
			}
			count = list.size();
		}
		return Result.OK(count);
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料扫描表-通过id删除")
	@ApiOperation(value="物料扫描表-通过id删除", notes="物料扫描表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiScanGoodsService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "物料扫描表-批量删除")
	@ApiOperation(value="物料扫描表-批量删除", notes="物料扫描表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiScanGoodsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "物料扫描表-通过id查询")
	@ApiOperation(value="物料扫描表-通过id查询", notes="物料扫描表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiScanGoods busiScanGoods = busiScanGoodsService.getById(id);
		if(busiScanGoods==null) {
			return Result.error("C104(02):物料扫描表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiScanGoods);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiScanGoods
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiScanGoods busiScanGoods) {
        return super.exportXls(request, busiScanGoods, BusiScanGoods.class, "物料扫描表");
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
        return super.importExcel(request, response, BusiScanGoods.class);
    }

}
