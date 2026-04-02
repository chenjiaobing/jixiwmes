package com.base.boot.basecloud.wms.basic.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.boot.basecloud.wms.basic.entity.BaseMultilingual;
import com.base.boot.basecloud.wms.basic.service.IBaseMultilingualService;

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
 * @Description: base_multilingual
 * @Author: base-boot
 * @Date:   2022-07-14
 * @Version: V1.0
 */
@Api(tags="base_multilingual")
@RestController
@RequestMapping("/base/baseMultilingual")
@Slf4j
public class BaseMultilingualController extends BaseController<BaseMultilingual, IBaseMultilingualService> {
	@Autowired
	private IBaseMultilingualService baseMultilingualService;
	@Autowired
	private RedisUtil redisUtil;

	/**
	 * 分页列表查询
	 *
	 * @param baseMultilingual
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "base_multilingual-分页列表查询")
	@ApiOperation(value="base_multilingual-分页列表查询", notes="base_multilingual-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseMultilingual baseMultilingual,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseMultilingual> queryWrapper = QueryGenerator.initQueryWrapper(baseMultilingual, req.getParameterMap());
		Page<BaseMultilingual> page = new Page<BaseMultilingual>(pageNo, pageSize);
		IPage<BaseMultilingual> pageList = baseMultilingualService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseMultilingual
	 * @return
	 */
	@AutoLog(value = "base_multilingual-添加")
	@ApiOperation(value="base_multilingual-添加", notes="base_multilingual-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseMultilingual baseMultilingual) {
		baseMultilingualService.save(baseMultilingual);
		redisUtil.del(CommonConstant.REDIS_MULTILING_ALL);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseMultilingual
	 * @return
	 */
	@AutoLog(value = "base_multilingual-编辑")
	@ApiOperation(value="base_multilingual-编辑", notes="base_multilingual-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseMultilingual baseMultilingual) {
		baseMultilingualService.updateById(baseMultilingual);
		redisUtil.del(CommonConstant.REDIS_MULTILING_ALL);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_multilingual-通过id删除")
	@ApiOperation(value="base_multilingual-通过id删除", notes="base_multilingual-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseMultilingualService.removeById(id);
		redisUtil.del(CommonConstant.REDIS_MULTILING_ALL);
		return Result.OK("删除成功!");
	}


	 /**
	  * 查询所有数据
	  * @return
	  */
	 @AutoLog(value = "base_multilingual-查询所有数据")
	 @ApiOperation(value="base_multilingual-查询所有数据", notes="base_multilingual-查询所有数据")
	 @GetMapping(value = "/listAll")
	 public Result<?> queryPageListAll() {

		 HashMap<String, HashMap> zui = new HashMap<>();
		 if (redisUtil.hasKey(CommonConstant.REDIS_MULTILING_ALL)){
			 return Result.OK(redisUtil.get(CommonConstant.REDIS_MULTILING_ALL));
		 }else{
			 List<BaseMultilingual> list = baseMultilingualService.lambdaQuery().select().list();
			 List<BaseMultilingual> listgroupBy = baseMultilingualService.listType();
			 for (BaseMultilingual wmsMultilinguals : listgroupBy) {
				 HashMap<String,String> map2 = new HashMap<>();
				 for (BaseMultilingual wmsMultilingual : list) {
					 if(wmsMultilinguals.getMuType().equals(wmsMultilingual.getMuType())){
						 map2.put(wmsMultilingual.getMuKey(),wmsMultilingual.getMuValue());
					 }
				 }
				 zui.put(wmsMultilinguals.getMuType(),map2);
			 }

			 redisUtil.set(CommonConstant.REDIS_MULTILING_ALL,zui,CommonConstant.REDIS_TIME_SECONDS_20);
			 return Result.OK(zui);
		 }
	 }

	/**
	 *  批量删除
	 *
	 * @param ids/wms/api/sBoxNoApi
	 * @return
	 */
	@AutoLog(value = "base_multilingual-批量删除")
	@ApiOperation(value="base_multilingual-批量删除", notes="base_multilingual-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseMultilingualService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_multilingual-通过id查询")
	@ApiOperation(value="base_multilingual-通过id查询", notes="base_multilingual-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseMultilingual baseMultilingual = baseMultilingualService.getById(id);
		if(baseMultilingual==null) {
			return Result.error("C066(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(baseMultilingual);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseMultilingual
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseMultilingual baseMultilingual) {
        return super.exportXls(request, baseMultilingual, BaseMultilingual.class, "base_multilingual");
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
        return super.importExcel(request, response, BaseMultilingual.class);
    }

}
