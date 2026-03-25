package com.base.modules.wms.comconf.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.modules.wms.comconf.VO.workPlatFormDTO;
import com.base.modules.wms.comconf.entity.ComconfModfun;
import com.base.modules.wms.comconf.service.IComconfModfunService;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import com.base.modules.wms.comconf.entity.ComconfModfunAs;
import com.base.modules.wms.comconf.service.IComconfModfunAsService;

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
 * @Description: 模块功能分配
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Api(tags="模块功能分配")
@RestController
@RequestMapping("/comconf/comconfModfunAs")
@Slf4j
public class ComconfModfunAsController extends BaseController<ComconfModfunAs, IComconfModfunAsService> {
	@Autowired
	private IComconfModfunAsService comconfModfunAsService;
	 @Autowired
	 private IComconfModfunService comconfModfunService;
	/**
	 * 分页列表查询
	 *
	 * @param comconfModfunAs
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "模块功能分配-分页列表查询")
	@ApiOperation(value="模块功能分配-分页列表查询", notes="模块功能分配-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ComconfModfunAs comconfModfunAs,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ComconfModfunAs> queryWrapper = QueryGenerator.initQueryWrapper(comconfModfunAs, req.getParameterMap());
		Page<ComconfModfunAs> page = new Page<ComconfModfunAs>(pageNo, pageSize);
		IPage<ComconfModfunAs> pageList = comconfModfunAsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 分页列表查询
	  *
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "获取用户工作台")
	 @ApiOperation(value="获取用户工作台", notes="获取用户工作台")
	 @GetMapping(value = "/getusermodulelist")
	 public Result<?> getusermodulelist(
									HttpServletRequest req) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

		 QueryWrapper<ComconfModfunAs> queryWrapper = new QueryWrapper<>();
		 queryWrapper.eq("user_Name",sysUser.getUsername());
		 List<ComconfModfunAs> list = comconfModfunAsService.list();
		 List<workPlatFormDTO> listres = new ArrayList<>();
		 for (ComconfModfunAs comconfModfunAs : list) {
//			 功能类型 tongji;anniu,lianjie
			 String para = comconfModfunAs.getParaValue();

			 QueryWrapper<ComconfModfun> eq = new QueryWrapper<ComconfModfun>();
			 eq.eq("fun_no",comconfModfunAs.getFunNo());
			 ComconfModfun one = comconfModfunService.getOne(eq, false);
			 workPlatFormDTO workPlatFormDTO = new workPlatFormDTO();
			 workPlatFormDTO.setMoudleNo(comconfModfunAs.getModuleNo());//模块编号
			 workPlatFormDTO.setMoudleName(comconfModfunAs.getModuleName());//模块名称
			 workPlatFormDTO.setFunType(comconfModfunAs.getFunType());//功能类型
			 workPlatFormDTO.setFunNo(comconfModfunAs.getFunNo());//功能编号

			 workPlatFormDTO.setFunName(comconfModfunAs.getFunName());//功能名称
			 workPlatFormDTO.setQuery01(one.getIconUrl());//图标地址
			 workPlatFormDTO.setQuery02(one.getForwardType());//跳转类型
			 workPlatFormDTO.setQuery03(one.getForwardUrl());//跳转路径
			 try{
				 String sql = one.getDataApiSql();
				 if(StringUtils.isNotEmpty(sql)){//如果SQL不为空，则取输入参数的值
					 System.out.println("sql="+sql);
					 String zxsql = sql;
					 if(StringUtils.isNotEmpty(one.getInputPara())){
						 zxsql = sql +para;
						 zxsql = StringUtils.replace(zxsql,"{username}",sysUser.getUsername());
						 zxsql = StringUtils.replace(zxsql,"{sysorgcode}",sysUser.getOrgCode());
					 }
					 List<Map<String, Object>>  aa =   comconfModfunAsService.executeSelect(zxsql);
					 try{
						 String res = aa.get(0).get("query01").toString();
						 workPlatFormDTO.setQuery01(res);//
						  res = aa.get(0).get("query02").toString();
						 workPlatFormDTO.setQuery02(res);//
						  res = aa.get(0).get("query03").toString();
						 workPlatFormDTO.setQuery03(res);//
						  res = aa.get(0).get("query04").toString();
						 workPlatFormDTO.setQuery04(res);//

					 }catch (Exception e){
					 }
				 }else{
                     String[] paras = para.split(",");
                     int i = 1;
					 for (String s : paras) {
					 	if(i==1){
							workPlatFormDTO.setQuery01(s);//
						}else
						 if(i==2){
							 workPlatFormDTO.setQuery02(s);//
						 }else
						 if(i==3){
							 workPlatFormDTO.setQuery03(s);//
						 }else
						 if(i==4){
							 workPlatFormDTO.setQuery04(s);//
						 }
						 i++;
					 }

				 }
			 }catch (Exception e){
			 }
			 listres.add(workPlatFormDTO);
		 }
		 return Result.OK(listres);
	 }









	/**
	 *   添加
	 *
	 * @param comconfModfunAs
	 * @return
	 */
	@AutoLog(value = "模块功能分配-添加")
	@ApiOperation(value="模块功能分配-添加", notes="模块功能分配-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ComconfModfunAs comconfModfunAs) {
		comconfModfunAsService.save(comconfModfunAs);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param comconfModfunAs
	 * @return
	 */
	@AutoLog(value = "模块功能分配-编辑")
	@ApiOperation(value="模块功能分配-编辑", notes="模块功能分配-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ComconfModfunAs comconfModfunAs) {
		comconfModfunAsService.updateById(comconfModfunAs);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "模块功能分配-通过id删除")
	@ApiOperation(value="模块功能分配-通过id删除", notes="模块功能分配-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		comconfModfunAsService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "模块功能分配-批量删除")
	@ApiOperation(value="模块功能分配-批量删除", notes="模块功能分配-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.comconfModfunAsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "模块功能分配-通过id查询")
	@ApiOperation(value="模块功能分配-通过id查询", notes="模块功能分配-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ComconfModfunAs comconfModfunAs = comconfModfunAsService.getById(id);
		if(comconfModfunAs==null) {
			return Result.error("C146(01):[id:%s]未找到对应数据",id);
		}
		return Result.OK(comconfModfunAs);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param comconfModfunAs
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ComconfModfunAs comconfModfunAs) {
        return super.exportXls(request, comconfModfunAs, ComconfModfunAs.class, "模块功能分配");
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
        return super.importExcel(request, response, ComconfModfunAs.class);
    }

}
