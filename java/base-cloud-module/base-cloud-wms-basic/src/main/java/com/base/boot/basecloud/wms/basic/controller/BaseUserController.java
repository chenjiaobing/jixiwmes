package com.base.boot.basecloud.wms.basic.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.RedisKeyConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.PasswordUtil;
import com.base.common.util.RedisUtil;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.service.ISysUserService;
import com.base.boot.basecloud.wms.basic.entity.BaseUser;
import com.base.boot.basecloud.wms.basic.entity.BaseUserConf;
import com.base.boot.basecloud.wms.basic.service.IBaseUserConfService;
import com.base.boot.basecloud.wms.basic.service.IBaseUserService;
import com.base.boot.basecloud.wms.basic.vo.BaseUserPage;
import com.base.boot.basecloud.wms.basic.util.MyBeanUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

 /**
 * @Description: 人员管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="人员管理(主)")
@RestController
@RequestMapping("/base/baseUser")
@Slf4j
public class BaseUserController {
	@Autowired
	private IBaseUserService baseUserService;
	@Autowired
	private IBaseUserConfService baseUserConfService;
	 @Autowired
	 private ISysUserService sysUserService;

	/**
	 * 分页列表查询
	 *
	 * @param baseUser
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-分页列表查询")
	@ApiOperation(value="人员管理(主)-分页列表查询", notes="人员管理(主)-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(BaseUser baseUser,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<BaseUser> queryWrapper = QueryGenerator.initQueryWrapper(baseUser, req.getParameterMap());
		Page<BaseUser> page = new Page<BaseUser>(pageNo, pageSize);
		IPage<BaseUser> pageList = baseUserService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param baseUserPage
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-添加")
	@ApiOperation(value="人员管理(主)-添加", notes="人员管理(主)-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody BaseUserPage baseUserPage) {
		BaseUser baseUser = new BaseUser();
		BeanUtils.copyProperties(baseUserPage, baseUser);
		baseUserService.saveMain(baseUser, baseUserPage.getBaseUserConfList());
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param baseUserPage
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-编辑")
	@ApiOperation(value="人员管理(主)-编辑", notes="人员管理(主)-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody BaseUserPage baseUserPage) {
		BaseUser baseUser = new BaseUser();
		BeanUtils.copyProperties(baseUserPage, baseUser);
		BaseUser baseUserEntity = baseUserService.getById(baseUser.getId());
		if(baseUserEntity==null) {
			return Result.error("C073(01):[id:%s]人员管理(主)-编辑,未找到对应数据",baseUser.getId());
		}
		baseUserService.updateMain(baseUser, baseUserPage.getBaseUserConfList());
		return Result.OK("编辑成功!");
	}

	 @AutoLog(value = "人员管理(主)-编辑系统语言")
	 @ApiOperation(value="人员管理(主)-编辑系统语言", notes="人员管理(主)-编辑系统语言")
	 @PostMapping(value = "/editInterExp")
	 public Result<?> editInterExp(@RequestBody BaseUserPage baseUserPage) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 if(Objects.isNull(sysUser)) {
			 return Result.error("C073(06):编辑系统语言失败,未获取到系统当前登录用户信息!");
		 }
		 try {
			 LambdaUpdateWrapper<BaseUser> wrapper = new LambdaUpdateWrapper<>();
			 wrapper.eq(BaseUser::getUserName,sysUser.getUsername());
			 wrapper.set(BaseUser::getAttr1,baseUserPage.getAttr1());
			 boolean update = baseUserService.update(wrapper);
			 if (update){
				 RedisUtil redisUtil = SpringContextUtils.getApplicationContext().getBean(RedisUtil.class);
				 redisUtil.del(RedisKeyConstant.USER_INTER_EXP_PREFIX + sysUser.getUsername());
				 String s = baseUserPage.getAttr1();
				 if (s.equals("en")){
					 s = "EN";
				 }else{
					 s = "CN";
				 }
				 boolean en = redisUtil.set(RedisKeyConstant.USER_INTER_EXP_PREFIX + sysUser.getUsername(), s);
				 if (!en){
					 return Result.error("C073(07):编辑系统语言失败,存入缓存中失败!");
				 }else {
					 return Result.OK("编辑系统语言成功!");
				 }
			 }
		 }catch (Exception e){
			 e.printStackTrace();
			 log.info("语言类型存入缓存失败！");
		 }
		 return Result.error("C073(08):编辑系统语言失败!");
	 }

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-通过id删除")
	@ApiOperation(value="人员管理(主)-通过id删除", notes="人员管理(主)-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		baseUserService.delMain(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-批量删除")
	@ApiOperation(value="人员管理(主)-批量删除", notes="人员管理(主)-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.baseUserService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "人员管理(主)-通过id查询")
	@ApiOperation(value="人员管理(主)-通过id查询", notes="人员管理(主)-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		BaseUser baseUser = baseUserService.getById(id);
		if(baseUser==null) {
			return Result.error("C073(02):[id:%s]人员管理(主)-通过id查询,未找到对应数据",id);
		}
		return Result.OK(baseUser);

	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "人员配置(子)-通过主表ID查询")
	@ApiOperation(value="人员配置(子)-通过主表ID查询", notes="人员配置(子)-通过主表ID查询")
	@GetMapping(value = "/queryBaseUserConfByMainId")
	public Result<?> queryBaseUserConfListByMainId(@RequestParam(name="id",required=true) String id) {
		List<BaseUserConf> baseUserConfList = baseUserConfService.selectByMainId(id);
		IPage <BaseUserConf> page = new Page<>();
		page.setRecords(baseUserConfList);
		page.setTotal(baseUserConfList.size());
		return Result.OK(page);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param baseUser
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseUser baseUser) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<BaseUser> queryWrapper = QueryGenerator.initQueryWrapper(baseUser, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<BaseUser> queryList = baseUserService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<BaseUser> baseUserList = new ArrayList<BaseUser>();
      if(oConvertUtils.isEmpty(selections)) {
          baseUserList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          baseUserList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<BaseUserPage> pageList = new ArrayList<BaseUserPage>();
      for (BaseUser main : baseUserList) {
          BaseUserPage vo = new BaseUserPage();
          BeanUtils.copyProperties(main, vo);
          List<BaseUserConf> baseUserConfList = baseUserConfService.selectByMainId(main.getUserNo());
          vo.setBaseUserConfList(baseUserConfList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "人员管理(主)列表");
      mv.addObject(NormalExcelConstants.CLASS, BaseUserPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("人员管理(主)数据", "导出人:"+sysUser.getRealname(), "人员管理(主)"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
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
              List<BaseUserPage> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseUserPage.class, params);
			  List<BaseUser> list1 = new ArrayList<>();
			  List<BaseUserConf> list2 = new ArrayList<>();
              for (BaseUserPage page : list) {
				  LambdaQueryWrapper<BaseUser> eq = new LambdaQueryWrapper<>();
				  eq.eq(BaseUser::getUserNo,page.getUserNo());
				  BaseUser one = baseUserService.getOne(eq,false);
				  if (one!=null){
					  MyBeanUtils.copyBeanNotNull2Bean(page, one);
					  baseUserService.updateById(one);
				  }else{
					  BaseUser po = new BaseUser();
					  BeanUtils.copyProperties(page, po);
					  list1.add(po);
				  }
				  List<BaseUserConf> baseUserConfList = page.getBaseUserConfList();
				  for (BaseUserConf userConf : baseUserConfList) {
					  LambdaQueryWrapper<BaseUserConf> eqConf = new LambdaQueryWrapper<>();
					  eqConf.eq(BaseUserConf::getUserNo,userConf.getUserNo());
					  eqConf.eq(BaseUserConf::getConfNo,userConf.getConfNo());
					  BaseUserConf conf = baseUserConfService.getOne(eqConf,false);
					  if (conf != null) {
						  MyBeanUtils.copyBeanNotNull2Bean(userConf, conf);
						  baseUserConfService.updateById(conf);
					  }else{
						  list2.add(userConf);
					  }
				  }
			  }
			  for (BaseUser baseUser : list1) {
				  try {
					  // TODO: 2022/8/18 通过手机号 判读用户是否存在
					  SysUser userold = this.sysUserService.getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, baseUser.getUserNo()));
					  if (userold == null) {
						  SysUser user = new SysUser();
						  user.setUsername(baseUser.getUserNo());
						  user.setPassword("123456");
						  user.setWorkNo(baseUser.getUserNo());
						  user.setRealname(baseUser.getUserName());
						  user.setPhone(baseUser.getPhoneNum());
						  user.setCreateTime(new Date());//设置创建时间
						  String salt = com.base.common.util.oConvertUtils.randomGen(8);
						  user.setSalt(salt);
						  String passwordEncode = PasswordUtil.encrypt(user.getUsername(), user.getPassword(), salt);
						  user.setPassword(passwordEncode);
						  user.setStatus(1);
						  user.setDelFlag(CommonConstant.DEL_FLAG_0);
						  user.setRelTenantIds(baseUser.getRelTenantIds());
						  // 保存用户走一个service 保证事务
						  sysUserService.saveUser(user, baseUser.getSelectedRole(), null);
					  }
				  } catch (Exception e) {
					  log.error(e.getMessage(), e);
				  }
			  }
			  baseUserService.saveBatch(list1);
			  baseUserConfService.saveBatch(list2);
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("C073(03):文件导入失败:%s",e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("C073(04):文件导入失败！");
    }


	 @AutoLog(value = "供应商查询")
	 @ApiOperation(value="供应商查询", notes="供应商查询")
	 @GetMapping(value = "/listBaseUserConf")
	 public Result<?> listBaseUserConf(@RequestParam(name="workNo") String workNo,
									   @RequestParam(name="confItemType") String confItemType) {
		 BaseUserConf dataisolation = baseUserConfService.dataisolation(workNo,confItemType);
		 if (dataisolation != null) {
			 return Result.OK(dataisolation);
		 }
		 return Result.error("C073(05):[workNo:%s,confItemType:%s]查无此供应商",workNo,confItemType);
	 }

	 /**
	  *  编辑
	  *
	  * @param baseUserConf
	  * @return
	  */
	 @AutoLog(value = "base_user_conf-编辑")
	 @ApiOperation(value="base_user_conf-编辑", notes="base_user_conf-编辑")
	 @PutMapping(value = "/userconfedit")
	 public Result<?> userconfedit(@RequestBody BaseUserConf baseUserConf) {
		 QueryWrapper<BaseUserConf> baseUserConfQueryWrapper = new QueryWrapper<>();
		 baseUserConfQueryWrapper.lambda().eq(BaseUserConf::getUserNo,baseUserConf.getUserNo());
		 baseUserConfQueryWrapper.lambda().eq(BaseUserConf::getConfItem,baseUserConf.getConfItem());
		 baseUserConfQueryWrapper.lambda().eq(BaseUserConf::getConfNo,baseUserConf.getConfNo());
		 BaseUserConf one = baseUserConfService.getOne(baseUserConfQueryWrapper);
		 if(one == null){
			 baseUserConfService.save(baseUserConf);
		 }else {
			 try{
				 MyBeanUtils.copyBeanNotNull2Bean(baseUserConf,one);
				 baseUserConfService.updateById(one);
			 }catch (Exception e){
				 e.printStackTrace();
			 }
		 }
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
	 @DeleteMapping(value = "/userconfdelete")
	 public Result<?> userconfdelete(@RequestParam(name="id",required=true) String id) {
		 baseUserConfService.removeById(id);
		 return Result.OK("删除成功!");
	 }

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
	 @GetMapping(value = "/userconflist")
	 public Result<?> userconfqueryPageList(BaseUserConf baseUserConf,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="100") Integer pageSize,
									HttpServletRequest req) {
		 QueryWrapper<BaseUserConf> queryWrapper = QueryGenerator.initQueryWrapper(baseUserConf, req.getParameterMap());
		 Page<BaseUserConf> page = new Page<BaseUserConf>(pageNo, pageSize);
		 IPage<BaseUserConf> pageList = baseUserConfService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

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
	 @GetMapping(value = "/userconfdellist")
	 public Result<?> userconfdellist(BaseUserConf baseUserConf,
											@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
											@RequestParam(name="pageSize", defaultValue="100") Integer pageSize,
											HttpServletRequest req) {
		 QueryWrapper<BaseUserConf> queryWrapper = QueryGenerator.initQueryWrapper(baseUserConf, req.getParameterMap());
		 Page<BaseUserConf> page = new Page<BaseUserConf>(pageNo, pageSize);
		 IPage<BaseUserConf> pageList = baseUserConfService.page(page, queryWrapper);
		 List<BaseUserConf> records = pageList.getRecords();
		 for (BaseUserConf record : records) {
			 baseUserConfService.removeById(record.getId());
		 }
		 return Result.OK("删除成功");
	 }
}
