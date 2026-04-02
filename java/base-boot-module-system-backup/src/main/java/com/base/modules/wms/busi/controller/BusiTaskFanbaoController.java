package com.base.modules.wms.busi.controller;

import java.util.*;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.service.impl.SpsBindingAgvServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.busi.entity.BusiTaskFanbao;
import com.base.modules.wms.busi.service.IBusiTaskFanbaoService;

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

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 任务-翻包
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="任务-翻包")
@RestController
@RequestMapping("/busi/busiTaskFanbao")
@Slf4j
public class BusiTaskFanbaoController extends BaseController<BusiTaskFanbao, IBusiTaskFanbaoService> {
	@Autowired
	private IBusiTaskFanbaoService busiTaskFanbaoService;
	@Autowired
	private ISpsBindingAgvService spsBindingAgvService;
	@Autowired
	private ISpsDeviceService spsDeviceService;

	/**
	 * 分页列表查询
	 *
	 * @param busiTaskFanbao
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "任务-翻包-分页列表查询")
	@ApiOperation(value="任务-翻包-分页列表查询", notes="任务-翻包-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiTaskFanbao busiTaskFanbao,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String taskStatus = busiTaskFanbao.getTaskStatus();
		busiTaskFanbao.setTaskStatus(null);
		String attr1 = busiTaskFanbao.getAttr1();
		busiTaskFanbao.setAttr1(null);
		QueryWrapper<BusiTaskFanbao> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskFanbao, req.getParameterMap());
		if (TASK_STATUS_WWC.equals(taskStatus)){
			queryWrapper.eq("task_status",TASK_STATUS_WWC);
			queryWrapper.notExists("SELECT 1 FROM SPS_BINDING_AGV bu WHERE " +
					"busi_task_fanbao.link_no = bu.om_no");
		}
		String sql = "SELECT 1 FROM SPS_BINDING_AGV bu WHERE busi_task_fanbao.link_no = bu.om_no";
		if (StringUtils.isNotBlank(attr1)){
			sql = sql + " and bu.agv_code = '" + attr1 + "'";
		}
		if (SPS_OM_STATUS_FJZ.equals(taskStatus)){
			queryWrapper.eq("task_status",TASK_STATUS_WWC);
			queryWrapper.exists(sql);
		}
		if (TASK_STATUS_YWC.equals(taskStatus)){
			queryWrapper.eq("task_status",TASK_STATUS_YWC);
			queryWrapper.exists(sql);
		}
		Page<BusiTaskFanbao> page = new Page<BusiTaskFanbao>(pageNo, pageSize);
		IPage<BusiTaskFanbao> pageList = busiTaskFanbaoService.page(page, queryWrapper);
		List<BusiTaskFanbao> records = pageList.getRecords();
		for (BusiTaskFanbao record : records) {
			List<SpsBindingAgv> bindingByOmNo = spsBindingAgvService.getBindingByOmNo(record.getLinkNo());
			if (bindingByOmNo != null && !bindingByOmNo.isEmpty()){
				SpsBindingAgv bindingAgv = bindingByOmNo.get(0);
				record.setAttr1(bindingAgv.getAgvCode());
			}
			LambdaQueryWrapper<SpsDevice> qwdev = new LambdaQueryWrapper<>();
			qwdev.eq(SpsDevice::getStatus,"1");
			qwdev.like(SpsDevice::getAttr4,record.getId());
			List<SpsDevice> devices = spsDeviceService.list(qwdev);
			if (devices != null && !devices.isEmpty()){
				record.setAttr2("已点亮");
			}
		}
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiTaskFanbao
	 * @return
	 */
	@AutoLog(value = "任务-翻包-添加")
	@ApiOperation(value="任务-翻包-添加", notes="任务-翻包-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiTaskFanbao busiTaskFanbao) {
		busiTaskFanbaoService.save(busiTaskFanbao);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiTaskFanbao
	 * @return
	 */
	@AutoLog(value = "任务-翻包-编辑")
	@ApiOperation(value="任务-翻包-编辑", notes="任务-翻包-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiTaskFanbao busiTaskFanbao) {
		busiTaskFanbaoService.updateById(busiTaskFanbao);
		return Result.OK("编辑成功!");
	}

	/**
	 * 分页统计
	 *
	 * @return
	 */
	@AutoLog(value = "分拣任务-分页统计")
	@ApiOperation(value="分拣任务-分页统计", notes="分拣任务-分页统计")
	@GetMapping(value = "/getStatusTotal")
	public Result<?> getStatusTotal() {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		Map<String,String> map = new HashMap<>();

		QueryWrapper<BusiTaskFanbao> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("task_status",TASK_STATUS_YWC);
		int count = busiTaskFanbaoService.count(queryWrapper);
		map.put(TASK_STATUS_YWC,count+"");

		QueryWrapper<BusiTaskFanbao> queryWrapper1 = new QueryWrapper<>();
		queryWrapper1.eq("task_status",TASK_STATUS_WWC);
		queryWrapper1.notExists("SELECT 1 FROM SPS_BINDING_AGV bu WHERE " +
				"busi_task_fanbao.link_no = bu.om_no");
		int count1 = busiTaskFanbaoService.count(queryWrapper1);
		map.put(TASK_STATUS_WWC,count1+"");

		QueryWrapper<BusiTaskFanbao> queryWrapper2 = new QueryWrapper<>();
		queryWrapper2.eq("task_status",TASK_STATUS_WWC);
		queryWrapper2.exists("SELECT 1 FROM SPS_BINDING_AGV bu WHERE " +
				"busi_task_fanbao.link_no = bu.om_no");
		int count2 = busiTaskFanbaoService.count(queryWrapper2);
		map.put(SPS_OM_STATUS_FJZ,count2+"");

		return Result.OK(map);
	}
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-翻包-通过id删除")
	@ApiOperation(value="任务-翻包-通过id删除", notes="任务-翻包-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiTaskFanbaoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务-翻包-批量删除")
	@ApiOperation(value="任务-翻包-批量删除", notes="任务-翻包-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiTaskFanbaoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务-翻包-通过id查询")
	@ApiOperation(value="任务-翻包-通过id查询", notes="任务-翻包-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiTaskFanbao busiTaskFanbao = busiTaskFanbaoService.getById(id);
		if(busiTaskFanbao==null) {
			return Result.error("C113(01):任务-翻包-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiTaskFanbao);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiTaskFanbao
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiTaskFanbao busiTaskFanbao) {
        return super.exportXls(request, busiTaskFanbao, BusiTaskFanbao.class, "任务-翻包");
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
        return super.importExcel(request, response, BusiTaskFanbao.class);
    }

}
