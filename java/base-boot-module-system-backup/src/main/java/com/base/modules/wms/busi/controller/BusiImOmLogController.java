package com.base.modules.wms.busi.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import org.jeecg.common.exception.JeecgBootException;
import com.base.modules.wms.busi.entity.BusiImOmLog;
import com.base.modules.wms.busi.service.IBusiImOmLogService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import com.base.common.system.base.controller.BaseController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import com.base.common.aspect.annotation.AutoLog;

import static com.base.common.constant.CommonConstant.BUSI_OUTOM;

/**
 * @Description: busi_im_om_log
 * @Author: base-boot
 * @Date:   2022-12-20
 * @Version: V1.0
 */
@Api(tags="busi_im_om_log")
@RestController
@RequestMapping("/busi/busiImOmLog")
@Slf4j
public class BusiImOmLogController extends BaseController<BusiImOmLog, IBusiImOmLogService> {
	@Autowired
	private IBusiImOmLogService busiImOmLogService;
	@Autowired
	private RedisUtil redisUtil;

	/**
	 * 分页列表查询
	 *
	 * @param busiImOmLog
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-分页列表查询")
	@ApiOperation(value="busi_im_om_log-分页列表查询", notes="busi_im_om_log-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BusiImOmLog busiImOmLog,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BusiImOmLog> queryWrapper = QueryGenerator.initQueryWrapper(busiImOmLog, req.getParameterMap());
		Page<BusiImOmLog> page = new Page<BusiImOmLog>(pageNo, pageSize);
		IPage<BusiImOmLog> pageList = busiImOmLogService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *
	 * @param req
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-分页列表查询")
	@ApiOperation(value="busi_im_om_log-分页列表查询", notes="busi_im_om_log-分页列表查询")
	@GetMapping(value = "/jpck")
	public Result<?> jpck(@RequestParam(name = "isFz",required = false) String isFz,
						  @RequestParam(name = "storTypeNo",required = false) String storTypeNo,
								   HttpServletRequest req) {
		if (redisUtil.hasKey(BUSI_OUTOM)) {
			return Result.error("C094(01):busi_im_om_log-分页列表查询,出库执行中");
		}else{
			redisUtil.set(BUSI_OUTOM,BUSI_OUTOM);
		}
		busiImOmLogService.jpck(isFz,storTypeNo);
		redisUtil.del(BUSI_OUTOM);
		return Result.OK();
	}

	/**
	 *   添加
	 *
	 * @param busiImOmLog
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-添加")
	@ApiOperation(value="busi_im_om_log-添加", notes="busi_im_om_log-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BusiImOmLog busiImOmLog) {
		busiImOmLogService.save(busiImOmLog);
		busiImOmLogService.updateStock(busiImOmLog);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param busiImOmLog
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-编辑")
	@ApiOperation(value="busi_im_om_log-编辑", notes="busi_im_om_log-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BusiImOmLog busiImOmLog) {
		busiImOmLogService.updateById(busiImOmLog);
		busiImOmLogService.updateStock(busiImOmLog);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-通过id删除")
	@ApiOperation(value="busi_im_om_log-通过id删除", notes="busi_im_om_log-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		busiImOmLogService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-批量删除")
	@ApiOperation(value="busi_im_om_log-批量删除", notes="busi_im_om_log-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.busiImOmLogService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "busi_im_om_log-通过id查询")
	@ApiOperation(value="busi_im_om_log-通过id查询", notes="busi_im_om_log-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BusiImOmLog busiImOmLog = busiImOmLogService.getById(id);
		if(busiImOmLog==null) {
			return Result.error("C094(02):busi_im_om_log-通过id查询,[id:%s]未找到对应数据",id);
		}
		return Result.OK(busiImOmLog);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param busiImOmLog
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiImOmLog busiImOmLog) {
        return super.exportXls(request, busiImOmLog, BusiImOmLog.class, "busi_im_om_log");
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
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
		for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
			MultipartFile file = entity.getValue();// 获取上传文件对象
			ImportParams params = new ImportParams();
			params.setTitleRows(2);
			params.setHeadRows(1);
			params.setNeedSave(true);
			try {
				List<BusiImOmLog> list = ExcelImportUtil.importExcel(file.getInputStream(), BusiImOmLog.class, params);
				for (BusiImOmLog page : list) {
					LambdaQueryWrapper<BusiImOmLog> qwLog = new LambdaQueryWrapper<>();
					qwLog.eq(BusiImOmLog::getOrderNo,page.getOrderNo());
					int count = busiImOmLogService.count(qwLog);
					if (count > 0){
						continue;
					}
					BusiImOmLog po = new BusiImOmLog();
					BeanUtils.copyProperties(page, po);
					try {
						busiImOmLogService.updateStock(page);
					} catch (Exception e) {
						throw new JeecgBootException(e.getMessage()+page.getOrderNo());
					}
				}
				return Result.OK("文件导入成功！数据行数:" + list.size());
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error("C094(03):通过excel导入数据,文件导入失败:%s" , e.getMessage());
			} finally {
				try {
					file.getInputStream().close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return Result.OK("C094(04):通过excel导入数据,文件导入失败！");
    }

}
