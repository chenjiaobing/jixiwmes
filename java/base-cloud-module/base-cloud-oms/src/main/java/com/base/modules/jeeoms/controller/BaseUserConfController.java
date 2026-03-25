package com.base.modules.jeeoms.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: base_user_conf
 * @Author: base-boot
 * @Date:   2022-07-28
 * @Version: V1.0
 */
@Api(tags="base_user_conf")
@RestController
@RequestMapping("/jeeoms/baseUserConf")
@Slf4j
public class BaseUserConfController extends BaseController<BaseUserConf, IBaseUserConfService> {
	@Autowired
	private IBaseUserConfService baseUserConfService;

	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param baseUserConf
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "base_user_conf-分页列表查询")
	@ApiOperation(value="base_user_conf-分页列表查询", notes="base_user_conf-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseUserConf baseUserConf,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseUserConf> queryWrapper = QueryGenerator.initQueryWrapper(baseUserConf, req.getParameterMap());
		Page<BaseUserConf> page = new Page<BaseUserConf>(pageNo, pageSize);
		IPage<BaseUserConf> pageList = baseUserConfService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseUserConf
	 * @return
	 */
	@AutoLog(value = "base_user_conf-添加")
	@ApiOperation(value="base_user_conf-添加", notes="base_user_conf-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseUserConf baseUserConf) {
		baseUserConfService.save(baseUserConf);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseUserConf
	 * @return
	 */
	@AutoLog(value = "base_user_conf-编辑")
	@ApiOperation(value="base_user_conf-编辑", notes="base_user_conf-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseUserConf baseUserConf) {
		baseUserConfService.updateById(baseUserConf);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_user_conf-通过id删除")
	@ApiOperation(value="base_user_conf-通过id删除", notes="base_user_conf-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseUserConfService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "base_user_conf-批量删除")
	@ApiOperation(value="base_user_conf-批量删除", notes="base_user_conf-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseUserConfService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "base_user_conf-通过id查询")
	@ApiOperation(value="base_user_conf-通过id查询", notes="base_user_conf-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseUserConf baseUserConf = baseUserConfService.getById(id);
		if(baseUserConf==null) {
			return Result.error("C211(01):base_user_conf-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(baseUserConf);
	}


	 /**
	  * 第三方供应商（数据隔离）
	  *
	  * @return
	  */
	 @AutoLog(value = "base_user_conf-通过id查询")
	 @ApiOperation(value="base_user_conf-通过id查询", notes="base_user_conf-通过id查询")
	 @GetMapping(value = "/queryByIds")
	 public Result<?> queryByIds() {
		 LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 String workNo = login.getWorkNo();
		 Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		 BaseUserConf dataisolation = new BaseUserConf();
		 if (result.getCode() == 200){
			 BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			 if (baseUserConf != null) {
				 dataisolation = baseUserConf;
			 }
		 }
		 if(dataisolation==null) {
			 return Result.error("C211(02):第三方供应商-通过id查询,[workNo:%s]未找到对应数据",workNo);
		 }
		 return Result.OK(dataisolation);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param baseUserConf
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseUserConf baseUserConf) {
        return super.exportXls(request, baseUserConf, BaseUserConf.class, "base_user_conf");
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
        return super.importExcel(request, response, BaseUserConf.class);
    }

}
