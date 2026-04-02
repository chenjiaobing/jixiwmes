package com.base.modules.wms.config.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.service.IConfWhService;
import com.base.modules.wms.util.GenerateCodeUtil;
import org.apache.commons.lang.StringUtils;
import com.base.modules.wms.config.entity.ConfWave;
import com.base.modules.wms.config.service.IConfWaveService;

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
 * @Description: 波次配置
 * @Author: base-boot
 * @Date:   2022-04-20
 * @Version: V1.0
 */
@Api(tags="波次配置")
@RestController
@RequestMapping("/wmsConfig/confWave")
@Slf4j
public class ConfWaveController extends BaseController<ConfWave, IConfWaveService> {
	@Autowired
	private IConfWaveService confWaveService;
	@Autowired
	private GenerateCodeUtil generateCodeUtil;
	@Autowired
	private IConfWhService whService;

	/**
	 * 分页列表查询
	 *
	 * @param confWave
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "波次配置-分页列表查询")
	@ApiOperation(value="波次配置-分页列表查询", notes="波次配置-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ConfWave confWave,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ConfWave> queryWrapper = QueryGenerator.initQueryWrapper(confWave, req.getParameterMap());
		Page<ConfWave> page = new Page<ConfWave>(pageNo, pageSize);
		IPage<ConfWave> pageList = confWaveService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param confWave
	 * @return
	 */
	@AutoLog(value = "波次配置-添加")
	@ApiOperation(value="波次配置-添加", notes="波次配置-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ConfWave confWave) {

		String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_CONF_WAVE, CommonConstant.CONF_WAVE_BC_TYPE);
		confWave.setIsDel("0");
		confWave.setBcNo(code);

		String warehouseCodes = confWave.getWarehouseCode();
		if (StringUtils.isNotBlank(warehouseCodes)){
			String[] split = warehouseCodes.split(",");
			LambdaQueryWrapper<ConfWh> qwWh = new LambdaQueryWrapper<>();
			qwWh.in(ConfWh::getWarehouseCode,Arrays.asList(split));
			List<ConfWh> confWhs = whService.list(qwWh);
			for (ConfWh confWh : confWhs) {
				if(confWh!=null){
					confWh.setBcNo(code);
					whService.updateById(confWh);
				}
			}
		}

		confWaveService.save(confWave);
		LambdaQueryWrapper<ConfWh> qwWh = new LambdaQueryWrapper<>();
		qwWh.eq(ConfWh::getBcNo,code);
		ConfWh confWhs = whService.getOne(qwWh);

		return Result.OK(confWhs.getId());
	}

	/**
	 *  编辑
	 *
	 * @param confWave
	 * @return
	 */
	@AutoLog(value = "波次配置-编辑")
	@ApiOperation(value="波次配置-编辑", notes="波次配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ConfWave confWave) {

		String warehouseCodes = confWave.getWarehouseCode();
		if (StringUtils.isNotBlank(warehouseCodes)){
			String[] split = warehouseCodes.split(",");

			LambdaQueryWrapper<ConfWh> qwWh = new LambdaQueryWrapper<>();
			qwWh.in(ConfWh::getWarehouseCode,Arrays.asList(split));
			List<ConfWh> confWhs = whService.list(qwWh);
			for (ConfWh confWh : confWhs) {
				if(confWh!=null){
					confWh.setBcNo(confWave.getBcNo());
					whService.updateById(confWh);
				}
			}
		}

		confWaveService.updateById(confWave);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "波次配置-通过id删除")
	@ApiOperation(value="波次配置-通过id删除", notes="波次配置-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		confWaveService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "波次配置-批量删除")
	@ApiOperation(value="波次配置-批量删除", notes="波次配置-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.confWaveService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "波次配置-通过id查询")
	@ApiOperation(value="波次配置-通过id查询", notes="波次配置-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ConfWave confWave = confWaveService.getById(id);
		if(confWave==null) {
			return Result.error("C168(01):波次配置,[id:%s]未找到对应数据",id);
		}
		return Result.OK(confWave);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param confWave
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ConfWave confWave) {
        return super.exportXls(request, confWave, ConfWave.class, "波次配置");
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
        return super.importExcel(request, response, ConfWave.class);
    }

}
