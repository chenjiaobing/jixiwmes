package com.base.modules.jeeoms.controller;

import cn.hutool.core.collection.CollectionUtil;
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
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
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
import java.util.List;

/**
 * @Description: 电商平台账号表
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Api(tags="电商平台账号表")
@RestController
@RequestMapping("/jeeoms/omsEcommerceAccount")
@Slf4j
public class OmsEcommerceAccountController extends BaseController<OmsEcommerceAccount, IOmsEcommerceAccountService> {
	@Autowired
	private IOmsEcommerceAccountService omsEcommerceAccountService;
	 @Autowired
	 private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsEcommerceAccount
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-分页列表查询")
	@ApiOperation(value="电商平台账号表-分页列表查询", notes="电商平台账号表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsEcommerceAccount omsEcommerceAccount,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsEcommerceAccount> queryWrapper = QueryGenerator.initQueryWrapper(omsEcommerceAccount, req.getParameterMap());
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
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			queryWrapper.in("oms_suply_code",dataisolation.getSupplyNos());
		}
		Page<OmsEcommerceAccount> page = new Page<OmsEcommerceAccount>(pageNo, pageSize);
		IPage<OmsEcommerceAccount> pageList = omsEcommerceAccountService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsEcommerceAccount
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-添加")
	@ApiOperation(value="电商平台账号表-添加", notes="电商平台账号表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsEcommerceAccount omsEcommerceAccount) {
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
		if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
			omsEcommerceAccount.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(OmsEcommerceAccount::getOmsEcommerceCode,omsEcommerceAccount.getOmsEcommerceCode());
		List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
		if(CollectionUtil.isEmpty(list)){
			omsEcommerceAccountService.save(omsEcommerceAccount);
			return Result.OK("添加成功！");
		}else {
			return Result.error("C214(01):该用户已经存在:%s",omsEcommerceAccount.getOmsEcommerceCode());
		}

	}

	/**
	 *  编辑
	 *
	 * @param omsEcommerceAccount
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-编辑")
	@ApiOperation(value="电商平台账号表-编辑", notes="电商平台账号表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsEcommerceAccount omsEcommerceAccount) {
		omsEcommerceAccountService.updateById(omsEcommerceAccount);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-通过id删除")
	@ApiOperation(value="电商平台账号表-通过id删除", notes="电商平台账号表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsEcommerceAccountService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-批量删除")
	@ApiOperation(value="电商平台账号表-批量删除", notes="电商平台账号表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsEcommerceAccountService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "电商平台账号表-通过id查询")
	@ApiOperation(value="电商平台账号表-通过id查询", notes="电商平台账号表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsEcommerceAccount omsEcommerceAccount = omsEcommerceAccountService.getById(id);
		if(omsEcommerceAccount==null) {
			return Result.error("C214(02):电商平台账号表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(omsEcommerceAccount);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsEcommerceAccount
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsEcommerceAccount omsEcommerceAccount) {
        return super.exportXls(request, omsEcommerceAccount, OmsEcommerceAccount.class, "电商平台账号表");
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
        return super.importExcel(request, response, OmsEcommerceAccount.class);
    }

}
