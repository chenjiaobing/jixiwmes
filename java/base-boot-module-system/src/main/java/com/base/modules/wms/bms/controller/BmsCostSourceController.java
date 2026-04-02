package com.base.modules.wms.bms.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant2022;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.bms.entity.BmsCostSource;
import com.base.modules.wms.bms.service.IBmsCostSourceService;
import com.base.modules.wms.busi.entity.BusiAttch;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiTaskYiku;
import com.base.modules.wms.busi.service.IBusiAttchService;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskYikuService;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.base.common.constant.CommonConstantBDT.ACCEPTCOMMANDRESULT_URL;


/**
 * @Description: 计费来源
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Api(tags="计费来源")
@RestController
@RequestMapping("/bms/bmsCostSource")
@Slf4j
public class BmsCostSourceController extends BaseController<BmsCostSource, IBmsCostSourceService> {
	ExecutorService executor = Executors.newFixedThreadPool(8);
	@Autowired
	private IBmsCostSourceService bmsCostSourceService;
	@Autowired
	private IBusiAttchService busiAttchService;
	@Autowired
	private BmsApiController bmsApiController;
	@Autowired
	private IBaseGoodsService baseGoodsService;
	@Autowired
	private IBusiOmService busiOmService;
	@Autowired
	private IBusiOmInfoService busiOmInfoService;
	@Autowired
	private IBusiTaskYikuService busiTaskYikuService;
	 @Autowired
	 private BdtPushInterface bdtPushInterface;
	/**
	 * 分页列表查询
	 *
	 * @param bmsCostSource
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "计费来源-分页列表查询")
	@ApiOperation(value="计费来源-分页列表查询", notes="计费来源-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BmsCostSource bmsCostSource,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BmsCostSource> queryWrapper = QueryGenerator.initQueryWrapper(bmsCostSource, req.getParameterMap());
		Page<BmsCostSource> page = new Page<BmsCostSource>(pageNo, pageSize);
		IPage<BmsCostSource> pageList = bmsCostSourceService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param bmsCostSource
	 * @return
	 */
	@AutoLog(value = "计费来源-添加")
	@ApiOperation(value="计费来源-添加", notes="计费来源-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BmsCostSource bmsCostSource) {
		bmsCostSourceService.save(bmsCostSource);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param bmsCostSource
	 * @return
	 */
	@AutoLog(value = "计费来源-编辑")
	@ApiOperation(value="计费来源-编辑", notes="计费来源-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BmsCostSource bmsCostSource) {
		bmsCostSourceService.updateById(bmsCostSource);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计费来源-通过id删除")
	@ApiOperation(value="计费来源-通过id删除", notes="计费来源-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		bmsCostSourceService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "计费来源-批量删除")
	@ApiOperation(value="计费来源-批量删除", notes="计费来源-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.bmsCostSourceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "计费来源-通过id查询")
	@ApiOperation(value="计费来源-通过id查询", notes="计费来源-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BmsCostSource bmsCostSource = bmsCostSourceService.getById(id);
		if(bmsCostSource==null) {
			return Result.error("C080(01):[id:%s]计费来源-通过id查询,未找到对应数据",id);
		}
		return Result.OK(bmsCostSource);
	}


	 /**
	  * PDA 下增值服务
	  *
	  * @return
	  */
	 @AutoLog(value = "PDA 下增值服务")
	 @ApiOperation(value="PDA 下增值服务", notes="PDA 下增值服务")
	 @PostMapping(value = "/queryByIdpl")
	 public Result<?> queryByIdpl(@RequestBody BmsCostSource bmsCostSource
								  ){
		 LambdaQueryWrapper<BmsCostSource> qw = new LambdaQueryWrapper<>();
		 qw.in(BmsCostSource::getId,bmsCostSource.getId());
		 BmsCostSource bmsCostSource1 = bmsCostSourceService.getOne(qw, false);
		 bmsCostSource1.setStatus("未计算");
		 bmsCostSource1.setCostSoSum(bmsCostSource.getCostSoSum());
		 bmsCostSourceService.updateById(bmsCostSource1);
		 //计算费用
		 bmsApiController.bmsrun(bmsCostSource1.getCostSNo(),null,null);
		 BusiAttch busiAttch = new BusiAttch();
		 //关联单号
		 busiAttch.setLinkNo(bmsCostSource1.getCostSNo());
		 //关联类型
		 busiAttch.setLinkType("增值服务");
		 //文件路径
		 busiAttch.setFileAddr(bmsCostSource.getAttr4());
		 //文件备注
		 busiAttch.setAttr1(bmsCostSource.getAttr1());
		 busiAttchService.save(busiAttch);
		 if(StringUtils.isNotEmpty(bmsCostSource1.getServiceCode())){
			 executor.execute(new Runnable() {
				 @Override
				 public void run() {
					 Map mapdate = new LinkedHashMap();
					 Map map = new LinkedHashMap();
					 List<Map> listMap = new ArrayList<>();
					 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
					 if(bmsCostSource1.getCostSDesc().equals(CommonConstant2022.ZZFW_LIHUO) ||
							 bmsCostSource1.getCostSDesc().equals(CommonConstant2022.ZZFW_QINGDIAN) ||
							 bmsCostSource1.getCostSDesc().equals(CommonConstant2022.ZZFW_PAIZHAO) ){
						 //增值服务指令回推
						 //查询物料
						 LambdaQueryWrapper<BaseGoods> baseGoodqw = new LambdaQueryWrapper<>();
						 baseGoodqw.eq(BaseGoods::getMaterialCode,bmsCostSource1.getCostSoName());
						 BaseGoods baseGoods = baseGoodsService.getOne(baseGoodqw, false);
						 Map map2 = new LinkedHashMap();
						 map2.put("goodsCode",bmsCostSource1.getCostSoName());
						 map2.put("goodsId",bmsCostSource1.getCostSoName());
						 if(baseGoods != null){
							 map2.put("materialName",baseGoods.getMaterialName());
						 }else {
							 map2.put("materialName","");
						 }
						 map2.put("imgUrl",bmsCostSource.getAttr4());
						 map2.put("opDate",new Date());
						 map.put("opMan",login.getRealname());
						 map.put("opManCode",login.getUsername());
						 map.put("palletCode","");
						 map.put("productionBatch","");
						 map.put("quantity",bmsCostSource.getCostSoSum());
						 map.put("opSite","");
						 map.put("opSiteCode","");
						 map.put("serviceCode",bmsCostSource1.getServiceCode());
						 map.put("status",1);
						 map.put("reason","");
						 map.put("remark","");
						 map.put("serviceType",bmsCostSource1.getCostSDesc());
						 listMap.add(map2);
						 map.put("details",listMap);
						 mapdate.put("date",map);

				     //预包装
					 }else if(bmsCostSource1.getCostSDesc().equals(CommonConstant2022.ZZFW_YBZ)){
						 //增值服务指令回推
 						 //按照增值服务号查询出库单
						 LambdaQueryWrapper<BusiOm> busiOmqw = new LambdaQueryWrapper<>();
						 busiOmqw.eq(BusiOm::getRemark,bmsCostSource1.getServiceCode());
						 BusiOm busiOm = busiOmService.getOne(busiOmqw, false);
						 //查询出库子表
						 LambdaQueryWrapper<BusiOmInfo> busiOmInfoqw = new LambdaQueryWrapper<>();
						 busiOmInfoqw.eq(BusiOmInfo::getOmNo,busiOm.getOmNo());
						 List<BusiOmInfo> list = busiOmInfoService.list(busiOmInfoqw);
						 BigDecimal omquantity = new BigDecimal(busiOm.getNumberOfPrepackages());
						 for (BusiOmInfo busiOmInfo : list) {
							 Map map2 = new LinkedHashMap();
							 map2.put("goodsCode",busiOmInfo.getMaterialCode());
							 map2.put("goodsId",busiOmInfo.getMaterialCode());
							 map2.put("materialName",busiOmInfo.getMaterialName());
							 map2.put("imgUrl",bmsCostSource.getAttr4());
							 map2.put("opDate",new Date());
							 map2.put("quantity",busiOmInfo.getPlanNum().multiply(omquantity));
							 listMap.add(map2);
						 }
						 map.put("opMan",login.getRealname());
						 map.put("opManCode",login.getUsername());
						 map.put("palletCode","");
						 map.put("productionBatch","");
						 map.put("quantity",bmsCostSource.getCostSoSum());
						 map.put("opSite","");
						 map.put("opSiteCode","");
						 map.put("serviceCode",bmsCostSource1.getServiceCode());
						 map.put("status",1);
						 map.put("reason","");
						 map.put("remark","");
						 map.put("serviceType",bmsCostSource1.getCostSDesc());
						 map.put("details",listMap);
						 mapdate.put("date",map);


					 }else if(bmsCostSource1.getCostSDesc().equals(CommonConstant2022.ZZFW_YIKU)){
						 //增值服务指令回推
						 //查询增值服务
						 LambdaQueryWrapper<BusiTaskYiku> busiTaskYikuqw = new LambdaQueryWrapper();
						 busiTaskYikuqw.eq(BusiTaskYiku::getServiceCode,bmsCostSource1.getServiceCode());
						 List<BusiTaskYiku> BusiTaskYikulist = busiTaskYikuService.list(busiTaskYikuqw);
						 for (BusiTaskYiku busiTaskYiku : BusiTaskYikulist) {
							 Map map2 = new LinkedHashMap();
							 map2.put("goodsCode",busiTaskYiku.getMaterialCode());
							 map2.put("goodsId",busiTaskYiku.getMaterialCode());
							 map2.put("materialName",busiTaskYiku.getMaterialName());
							 map2.put("imgUrl",bmsCostSource.getAttr4());
							 map2.put("opDate",new Date());
							 map2.put("quantity",busiTaskYiku.getCompleteNum());
							 map2.put("locationCode",busiTaskYiku.getTarStorage());
							 map2.put("palletCode",busiTaskYiku.getTarStackNo());
							 map2.put("unit",busiTaskYiku.getTaskUnit());
							 listMap.add(map2);
						 }
						 map.put("opMan",login.getRealname());
						 map.put("opManCode",login.getUsername());
						 map.put("palletCode","");
						 map.put("productionBatch","");
						 map.put("quantity",bmsCostSource.getCostSoSum());
						 map.put("opSite","");
						 map.put("opSiteCode","");
						 map.put("serviceCode",bmsCostSource1.getServiceCode());
						 map.put("status",1);
						 map.put("reason","");
						 map.put("remark","");
						 map.put("serviceType",bmsCostSource1.getCostSDesc());
						 map.put("details",listMap);
						 mapdate.put("date",map);
					 }
					 JSONObject json = new JSONObject(mapdate);
					 bdtPushInterface.createPostJson(ACCEPTCOMMANDRESULT_URL,json);
				 }
			 });
		 }

		 return Result.OK("ok");
	 }
    /**
    * 导出excel
    *
    * @param request
    * @param bmsCostSource
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BmsCostSource bmsCostSource) {
        return super.exportXls(request, bmsCostSource, BmsCostSource.class, "计费来源");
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
        return super.importExcel(request, response, BmsCostSource.class);
    }

}
