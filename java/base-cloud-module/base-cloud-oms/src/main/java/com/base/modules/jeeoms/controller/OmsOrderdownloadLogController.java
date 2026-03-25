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
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.auth2.Walmart.WalmartEnvironment;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import com.base.modules.jeeoms.util.SmsSendImpl;
import com.base.modules.jeeoms.util.orderPull.WalmartUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 订单下载历史
 * @Author: base-boot
 * @Date:   2022-06-21
 * @Version: V1.0
 */
@Api(tags="订单下载历史")
@RestController
@RequestMapping("/jeeoms/omsOrderdownloadLog")
@Slf4j
public class OmsOrderdownloadLogController extends BaseController<OmsOrderdownloadLog, IOmsOrderdownloadLogService> {

	@Autowired
	private IOmsOrderdownloadLogService omsOrderdownloadLogService;
	@Autowired
	private IBaseUserConfService baseUserConfService;

	@Autowired
	private IOmsEcommerceAccountService omsEcommerceAccountService;

	@Autowired
	private SmsSendImpl smsSend;
	@Autowired
	private WmsFeign wmsFeign;

	/**
	 * 分页列表查询
	 *
	 * @param omsOrderdownloadLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "订单下载历史-分页列表查询")
	@ApiOperation(value="订单下载历史-分页列表查询", notes="订单下载历史-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(OmsOrderdownloadLog omsOrderdownloadLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<OmsOrderdownloadLog> queryWrapper = QueryGenerator.initQueryWrapper(omsOrderdownloadLog, req.getParameterMap());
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
		Page<OmsOrderdownloadLog> page = new Page<OmsOrderdownloadLog>(pageNo, pageSize);
		IPage<OmsOrderdownloadLog> pageList = omsOrderdownloadLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param omsOrderdownloadLog
	 * @return
	 */
	@AutoLog(value = "订单下载历史-添加")
	@ApiOperation(value="订单下载历史-添加", notes="订单下载历史-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody OmsOrderdownloadLog omsOrderdownloadLog) {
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
			omsOrderdownloadLog.setOmsSuplyCode(dataisolation.getSupplyNo());
		}
		omsOrderdownloadLog.setOmsCovertStatus("NO");
		omsOrderdownloadLogService.save(omsOrderdownloadLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param omsOrderdownloadLog
	 * @return
	 */
	@AutoLog(value = "订单下载历史-编辑")
	@ApiOperation(value="订单下载历史-编辑", notes="订单下载历史-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody OmsOrderdownloadLog omsOrderdownloadLog) {
		omsOrderdownloadLogService.updateById(omsOrderdownloadLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单下载历史-通过id删除")
	@ApiOperation(value="订单下载历史-通过id删除", notes="订单下载历史-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		omsOrderdownloadLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "订单下载历史-批量删除")
	@ApiOperation(value="订单下载历史-批量删除", notes="订单下载历史-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.omsOrderdownloadLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单下载历史-通过id查询")
	@ApiOperation(value="订单下载历史-通过id查询", notes="订单下载历史-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		OmsOrderdownloadLog omsOrderdownloadLog = omsOrderdownloadLogService.getById(id);
		if(omsOrderdownloadLog==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(omsOrderdownloadLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param omsOrderdownloadLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsOrderdownloadLog omsOrderdownloadLog) {
        return super.exportXls(request, omsOrderdownloadLog, OmsOrderdownloadLog.class, "订单下载历史");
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
        return super.importExcel(request, response, OmsOrderdownloadLog.class);
    }


	/**
	 * 订单拉取
	 * @param type(eBay Newegg Walmart)
	 * @return
	 */
	@AutoLog(value = "订单拉取")
	@ApiOperation(value="订单拉取", notes="订单拉取")
	@GetMapping(value = "/pullOrder")
	public Result<?> pullOrder(@RequestParam(name="type",required=true) String type, @RequestParam(name="account", required = true) String account) {
		QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(OmsEcommerceAccount::getOmsEcommerceCode,account);
		List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
		OmsEcommerceAccount omsEcommerceAccount;
		if (CollectionUtil.isNotEmpty(list)){
			omsEcommerceAccount = list.get(0);
		}else {
			return Result.error(account+"暂不存在系统");
		}
		if (type.equals("EBay")){

		}else if (type.equals("Newegg")){

		}else if (type.equals("Walmart") && account.equals(omsEcommerceAccount.getOmsEcommerceCode())){
			WalmartEnvironment walmartEnvironment = new WalmartEnvironment();
			walmartEnvironment.setClientId(omsEcommerceAccount.getClientId());
			walmartEnvironment.setClientsecret(omsEcommerceAccount.getClientSecret());
			walmartEnvironment.setAccountname("walmart_sandbox");
			walmartEnvironment.setSellerID(omsEcommerceAccount.getSellerId());
			walmartEnvironment.setSvcName("Walmart Marketplace");
//			String clientSecret = "ALvGd1F6yofulAQe0wPjaENc6Gs_t4usbMiAcRbxtsoZw-sy6TWan9g3mAH8_Hu7Fa79hXr-RUv9IPTICyXw5ic";
//			String clientId = "c9757ba6-268d-4815-8b4a-53dccf0db955";
//			String accountname= "walmart_sandbox";
//			String sellerID= "megaautopartsonline";
			String serviceURL= "https://sandbox.walmartapis.com";
//			String svcName= "Walmart Marketplace";
			String tokenAPIURL= "https://sandbox.walmartapis.com/v3/token";
			String grantFeed= "grant_type=client_credentials&feedType=item";
			String orderAPIURL= "https://sandbox.walmartapis.com/v3/orders/released";

			String token = null;
			try {
				token = WalmartUtil.getToken(walmartEnvironment.getClientsecret(), walmartEnvironment.getClientId(), tokenAPIURL, walmartEnvironment.getSvcName(), grantFeed);
			} catch (IOException e) {
				e.printStackTrace();
			}
			if (StringUtil.isEmpty(token)){
				throw new JeecgBootException("token为空");
			}
			String placedOrders = null;
			try {
				placedOrders = WalmartUtil.getPlacedOrders(walmartEnvironment.getClientsecret(), walmartEnvironment.getClientId(), orderAPIURL, walmartEnvironment.getSvcName(), token);
			} catch (IOException e) {
				e.printStackTrace();
			}
			OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
			orderdownloadLog.setOmsPlatformType("Walmart");
			orderdownloadLog.setOmsPlatformCode("Walmart");
			orderdownloadLog.setOmsDownloadContent(placedOrders);
			orderdownloadLog.setOmsCovertStatus("NO");
			omsOrderdownloadLogService.save(orderdownloadLog);
		}
		return Result.OK("同步成功");
	}

}
