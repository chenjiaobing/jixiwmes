package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.entity.BusiResourseUse;
import com.base.modules.wms.busi.service.IBusiResourseUseService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import com.base.common.system.base.controller.BaseController;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

 /**
 * @Description: 资源使用表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="资源使用表")
@RestController
@RequestMapping("/busi/busiResourseUse")
@Slf4j
public class BusiResourseUseController extends BaseController<BusiResourseUse, IBusiResourseUseService> {
	@Autowired
	private IBusiResourseUseService busiResourseUseService;
	@Autowired
	private IBaseContainerTypeService containerTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param busiResourseUse
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "资源使用表-分页列表查询")
	@ApiOperation(value="资源使用表-分页列表查询", notes="资源使用表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiResourseUse busiResourseUse,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiResourseUse> queryWrapper = QueryGenerator.initQueryWrapper(busiResourseUse, req.getParameterMap());
		Page<BusiResourseUse> page = new Page<BusiResourseUse>(pageNo, pageSize);
		IPage<BusiResourseUse> pageList = busiResourseUseService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	/**
	 * 检查登录用户是否有收取盛具
	 * @param req
	 * @return
	 */
	@AutoLog(value = "资源使用表-分页列表查询")
	@ApiOperation(value="资源使用表-分页列表查询", notes="资源使用表-分页列表查询")
	@GetMapping(value = "/checkResourseUse")
	public Result<?> checkResourseUse(@RequestParam(name="linkNo") String linkNo,
								   HttpServletRequest req) {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		LambdaQueryWrapper<BusiResourseUse> qwUse = new LambdaQueryWrapper<>();
		qwUse.eq(BusiResourseUse::getLinkNo,linkNo);
		qwUse.isNull(BusiResourseUse::getLinkLineItemNo);
		qwUse.eq(BusiResourseUse::getAttr1,login.getWorkNo());
		int count = busiResourseUseService.count(qwUse);
		if (count > 0) {
			return Result.OK();
		}
		return Result.error("C102(01):资源使用表-分页列表查询,请先收取盛具！");
	}

	/**
	 *   添加
	 *
	 * @param busiResourseUse
	 * @return
	 */
	@AutoLog(value = "资源使用表-添加")
	@ApiOperation(value="资源使用表-添加", notes="资源使用表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiResourseUse busiResourseUse) {
		busiResourseUseService.save(busiResourseUse);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiResourseUse
	 * @return
	 */
	@AutoLog(value = "资源使用表-编辑")
	@ApiOperation(value="资源使用表-编辑", notes="资源使用表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiResourseUse busiResourseUse) {
		busiResourseUseService.updateById(busiResourseUse);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资源使用表-通过id删除")
	@ApiOperation(value="资源使用表-通过id删除", notes="资源使用表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		BusiResourseUse byId = busiResourseUseService.getById(id);
		if (byId != null){
			String resourseNo = byId.getResourseNo();
			BaseContainerType containerType = containerTypeService.getByStackNo(resourseNo);
			if (containerType != null){
				containerType.setIsUse("0");
				containerType.setNowAddr("");
				containerTypeService.updateById(containerType);
			}else{
				return Result.error("C102(02):资源使用表-通过id删除,[id:%s]未找到可释放资源!",id);
			}
		}
		busiResourseUseService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "资源使用表-批量删除")
	@ApiOperation(value="资源使用表-批量删除", notes="资源使用表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiResourseUseService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资源使用表-通过id查询")
	@ApiOperation(value="资源使用表-通过id查询", notes="资源使用表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiResourseUse busiResourseUse = busiResourseUseService.getById(id);
		if(busiResourseUse==null) {
			return Result.error("C102(03):资源使用表-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiResourseUse);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiResourseUse
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiResourseUse busiResourseUse) {
        return super.exportXls(request, busiResourseUse, BusiResourseUse.class, "资源使用表");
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
        return super.importExcel(request, response, BusiResourseUse.class);
    }

}
