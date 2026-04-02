package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.BaseUnnormal;
import com.base.boot.basecloud.wms.basic.service.IBaseUnnormalService;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

import static com.base.common.constant.CommonConstant.BASE_DEFAULT_CODE_TYPE_10;

// @Deprecated - 缺失的依赖，待修复
// import com.base.modules.system.service.ISysDictService;

/**
 * @Description: base_unnormal
 * @Author: base-boot
 * @Date:   2022-04-14
 * @Version: V1.0
 */
@Api(tags="base_unnormal")
@RestController
@RequestMapping("/base/baseUnnormal")
@Slf4j
public class BaseUnnormalController extends BaseController<BaseUnnormal, IBaseUnnormalService> {
	@Autowired
	private IBaseUnnormalService baseUnnormalService;
	@Autowired
    WmsGenerateCodeUtil generateCodeUtil;
	@Autowired
// @Deprecated - 缺失的依赖，待修复
// 	private ISysDictService sysDictService;
	/**
	 * 分页列表查询
	 *
	 * @param baseUnnormal
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "base_unnormal-分页列表查询")
	@ApiOperation(value="base_unnormal-分页列表查询", notes="base_unnormal-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseUnnormal baseUnnormal,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseUnnormal> queryWrapper = QueryGenerator.initQueryWrapper(baseUnnormal, req.getParameterMap());
		Page<BaseUnnormal> page = new Page<BaseUnnormal>(pageNo, pageSize);
		IPage<BaseUnnormal> pageList = baseUnnormalService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 分页列表查询
	  *
	  * @param baseUnnormal
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "base_unnormal-分页列表查询")
	 @ApiOperation(value="base_unnormal-分页列表查询", notes="base_unnormal-分页列表查询")
	 @GetMapping(value = "/list1")
	 public Result<?> queryPageList1(BaseUnnormal baseUnnormal,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
		 if(StringUtils.isBlank(baseUnnormal.getTaskType())){
		 	String taskType = "";
		 	if(StringUtil.isNotEmpty(baseUnnormal.getAttr1())){
				LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
				// 构造查询条件
				query.eq(true, SysDict::getDescription, baseUnnormal.getAttr1());
				List<SysDict> list = SysDictService.list(query);
				if(!CollectionUtils.isEmpty(list)) {
					SysDict sysDict = list.get(0);
					taskType = sysDict.getDictCode();
				}
			}
		 	if(StringUtil.isEmpty(taskType)){
				baseUnnormal.setTaskType(BASE_DEFAULT_CODE_TYPE_10);
			}else {
				baseUnnormal.setTaskType(taskType);
			}
		 }
		 baseUnnormal.setAttr1("");
		 QueryWrapper<BaseUnnormal> queryWrapper = QueryGenerator.initQueryWrapper(baseUnnormal, req.getParameterMap());
		 Page<BaseUnnormal> page = new Page<BaseUnnormal>(pageNo, pageSize);
		 IPage<BaseUnnormal> pageList = baseUnnormalService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }
	/**
	 *   添加
	 *
	 * @param baseUnnormal
	 * @return
	 */
	@AutoLog(value = "base_unnormal-添加")
	@ApiOperation(value="base_unnormal-添加", notes="base_unnormal-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseUnnormal baseUnnormal) {
		String s = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BASE_UNNORMAL, "10");
		baseUnnormal.setUnnormalNo(s);
		baseUnnormalService.save(baseUnnormal);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseUnnormal
	 * @return
	 */
	@AutoLog(value = "base_unnormal-编辑")
	@ApiOperation(value="base_unnormal-编辑", notes="base_unnormal-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseUnnormal baseUnnormal) {
		baseUnnormalService.updateById(baseUnnormal);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_unnormal-通过id删除")
	@ApiOperation(value="base_unnormal-通过id删除", notes="base_unnormal-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseUnnormalService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "base_unnormal-批量删除")
	@ApiOperation(value="base_unnormal-批量删除", notes="base_unnormal-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseUnnormalService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_unnormal-通过id查询")
	@ApiOperation(value="base_unnormal-通过id查询", notes="base_unnormal-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseUnnormal baseUnnormal = baseUnnormalService.getById(id);
		if(baseUnnormal==null) {
			return Result.error("C072(01):[id:%s]base_unnormal-通过id查询,未找到对应数据");
		}
		return Result.OK(baseUnnormal);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseUnnormal
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseUnnormal baseUnnormal) {
        return super.exportXls(request, baseUnnormal, BaseUnnormal.class, "base_unnormal");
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
        return super.importExcel(request, response, BaseUnnormal.class);
    }

}

