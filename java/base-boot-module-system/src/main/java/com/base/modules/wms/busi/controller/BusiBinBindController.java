package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.service.IWmsPdaService;
import org.apache.commons.lang.StringUtils;
import com.base.modules.wms.busi.entity.BusiBinBind;
import com.base.modules.wms.busi.service.IBusiBinBindService;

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
 * @Description: 仓位绑定
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
@Api(tags="仓位绑定")
@RestController
@RequestMapping("/busi/busiBinBind")
@Slf4j
public class BusiBinBindController extends BaseController<BusiBinBind, IBusiBinBindService> {
	@Autowired
	private IBusiBinBindService busiBinBindService;
	 @Autowired
	 private IBaseBinService baseBinService;
	 @Autowired
	 private IBaseContainerTypeService containerTypeService;
	 @Autowired
	 private IWmsPdaService wmsPdaService;
	/**
	 * 分页列表查询
	 *
	 * @param busiBinBind
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "仓位绑定-分页列表查询")
	@ApiOperation(value="仓位绑定-分页列表查询", notes="仓位绑定-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiBinBind busiBinBind,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiBinBind> queryWrapper = QueryGenerator.initQueryWrapper(busiBinBind, req.getParameterMap());
		Page<BusiBinBind> page = new Page<BusiBinBind>(pageNo, pageSize);
		IPage<BusiBinBind> pageList = busiBinBindService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param busiBinBind
	 * @return
	 */
	@AutoLog(value = "仓位绑定-添加")
	@ApiOperation(value="仓位绑定-添加", notes="仓位绑定-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiBinBind busiBinBind) {

		busiBinBindService.save(busiBinBind);
		try	{
			if (StringUtils.isNotBlank(busiBinBind.getBinRfid()) && StringUtils.isNotBlank(busiBinBind.getBinNo())){
				String binRfid = busiBinBind.getBinRfid();
				BaseBin bin = baseBinService.getByBinNoOrRfid(binRfid);

				if (bin != null) {
					return Result.error("C088(01):仓位绑定-添加,%s:rfid已重复",bin.getBinNo());
				}

				LambdaQueryWrapper<BaseBin> queryWrapper = new LambdaQueryWrapper<>();
				queryWrapper.eq(BaseBin::getBinBarCode,busiBinBind.getBinNo());
				BaseBin one = baseBinService.getByBinNoOrRfid(busiBinBind.getBinNo());
				if (one != null) {
					one.setRfid(busiBinBind.getBinRfid());
					one.setGpsId(busiBinBind.getGpsId());
					baseBinService.updateById(one);
				}else{
					return Result.error("C088(02):仓位绑定-添加,%s:未找到储位！",busiBinBind.getBinNo());
				}
			}
			if (StringUtils.isNotBlank(busiBinBind.getStackNo()) && StringUtils.isNotBlank(busiBinBind.getStackRfid())){
				BaseContainerType byStackNo = containerTypeService.getByStackNo(busiBinBind.getStackRfid());
				if (byStackNo != null) {
					return Result.error("C088(03):%s:rfid已重复！",byStackNo.getContainerNo());
				}
				BaseContainerType stackNo = containerTypeService.getByStackNo(busiBinBind.getStackNo());
				if (stackNo != null) {
					stackNo.setRfid(busiBinBind.getStackRfid());
					containerTypeService.updateById(stackNo);
				}else{
					return Result.error("C088(04):%s:未找到盛具！",busiBinBind.getStackNo());
				}
			}
			if (StringUtils.isBlank(busiBinBind.getStackNo()) && StringUtils.isNotBlank(busiBinBind.getStackRfid())){
				wmsPdaService.checkByStackNoOrSave(busiBinBind.getStackRfid(),"",null);
			}
		}catch (Exception e){
			e.printStackTrace();
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiBinBind
	 * @return
	 */
	@AutoLog(value = "仓位绑定-编辑")
	@ApiOperation(value="仓位绑定-编辑", notes="仓位绑定-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiBinBind busiBinBind) {
		busiBinBindService.updateById(busiBinBind);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓位绑定-通过id删除")
	@ApiOperation(value="仓位绑定-通过id删除", notes="仓位绑定-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiBinBindService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "仓位绑定-批量删除")
	@ApiOperation(value="仓位绑定-批量删除", notes="仓位绑定-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiBinBindService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓位绑定-通过id查询")
	@ApiOperation(value="仓位绑定-通过id查询", notes="仓位绑定-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiBinBind busiBinBind = busiBinBindService.getById(id);
		if(busiBinBind==null) {
			return Result.error("C088(05):仓位绑定-通过id查询,%s:未找到对应数据",id);
		}
		return Result.OK(busiBinBind);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiBinBind
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiBinBind busiBinBind) {
        return super.exportXls(request, busiBinBind, BusiBinBind.class, "仓位绑定");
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
        return super.importExcel(request, response, BusiBinBind.class);
    }

}
