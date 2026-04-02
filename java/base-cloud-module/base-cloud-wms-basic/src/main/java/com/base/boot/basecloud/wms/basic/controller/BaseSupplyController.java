package com.base.boot.basecloud.wms.basic.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.feign.CfcaFeign;
import com.base.boot.basecloud.wms.basic.entity.BaseSupply;
import com.base.boot.basecloud.wms.basic.entity.BaseSupplyFile;
import com.base.boot.basecloud.wms.basic.service.IBaseSupplyFileService;
import com.base.boot.basecloud.wms.basic.service.IBaseSupplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import org.jeecg.modules.activiti.service.IActBusinessService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 供应商主表
 * @Author: base-boot
 * @Date: 2022-05-14
 * @Version: V1.0
 */
@Api(tags = "供应商主表")
@RestController
@RequestMapping("/base/baseSupply")
@Slf4j
public class BaseSupplyController extends BaseController<BaseSupply, IBaseSupplyService> {

    @Autowired
    private IBaseSupplyService baseSupplyService;

    @Autowired
    private IBaseSupplyFileService baseSupplyFileService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IActBusinessService actBusinessService;

// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private CfcaFeign cfcaFeign;
    /*---------------------------------主表处理-begin-------------------------------------*/

    /**
     * 分页列表查询
     *
     * @param baseSupply
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "供应商主表-分页列表查询")
    @ApiOperation(value = "供应商主表-分页列表查询", notes = "供应商主表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BaseSupply baseSupply,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        //是否开户
        String isCfcaAttr2 = null;
        if (StringUtil.isNotEmpty(baseSupply.getAttr2())){
            isCfcaAttr2 = baseSupply.getAttr2().replaceAll("\\*", "");
            baseSupply.setAttr2("");
        }
        QueryWrapper<BaseSupply> queryWrapper = QueryGenerator.initQueryWrapper(baseSupply, req.getParameterMap());
        if ("1".equals(isCfcaAttr2)){
            queryWrapper.lambda().isNotNull(BaseSupply::getAttr2);
            queryWrapper.lambda().isNotNull(BaseSupply::getAttr3);
        }else if ("2".equals(isCfcaAttr2)){
            queryWrapper.lambda().isNull(BaseSupply::getAttr2).or().eq(BaseSupply::getAttr2,"");
            queryWrapper.lambda().isNull(BaseSupply::getAttr3).or().eq(BaseSupply::getAttr3,"");
        }
        Page<BaseSupply> page = new Page<BaseSupply>(pageNo, pageSize);
        IPage<BaseSupply> pageList = baseSupplyService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * oms根据编号查找供应商
     *
     * @param supplyNo
     * @return
     */
    @GetMapping(value = "/listBaseSupply")
    public Result<?> listBaseSupply(@RequestParam(name = "supplyNo", defaultValue = "1") String supplyNo) {
        List<BaseSupply> list = baseSupplyService.lambdaQuery().eq(BaseSupply::getSupplyNo, supplyNo).list();
        Assert.notEmpty(list, "查无此供应商");
        return Result.OK(list.get(0));
    }

    /**
     * 添加
     *
     * @param baseSupply
     * @return
     */
    @AutoLog(value = "供应商主表-添加")
    @ApiOperation(value = "供应商主表-添加", notes = "供应商主表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BaseSupply baseSupply) {
        baseSupplyService.save(baseSupply);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param baseSupply
     * @return
     */
    @AutoLog(value = "供应商主表-编辑")
    @ApiOperation(value = "供应商主表-编辑", notes = "供应商主表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BaseSupply baseSupply) {
        String userid = "";
        try {
            if (StringUtil.isEmpty(baseSupply.getAttr2())) {
                // TODO: 2023/7/26  缺失的值设置为默认       ok
                Result<?> result = cfcaFeign.cfca3002(baseSupply.getSupplyZhName(), "8", "110101200101010018", baseSupply.getEmail(),
                        baseSupply.getPhoneNum1(),
                        baseSupply.getPhoneNum1(), "公安部", "李某");
                if (result.getCode() == 200) {
                    // TODO: 2023/7/25 获取userid     ok
//                    userid = result.getResult().toString();
                    System.out.println(JSON.toJSONString(result));
                    String s = result.getResult().toString();
                    JSONObject jsonObject = JSONObject.parseObject(s);
                    String userId = jsonObject.getJSONObject("enterprise").getString("userId");
                    System.out.println(userId);
                    userid = userId;
                }
            }
            if(StringUtil.isNotEmpty(baseSupply.getAttr2())&&StringUtil.isNotEmpty(baseSupply.getAttr4())){
                Result<?> result = cfcaFeign.cfca3102(baseSupply.getAttr2(), baseSupply.getAttr3(),baseSupply.getAttr4());
            }
        } catch (Exception e) {
        }
        baseSupply.setAttr2(userid);
        baseSupplyService.updateById(baseSupply);
        return Result.OK("编辑成功!");
    }

//    /**
//     * 企业开户
//     * 去掉这个方法
//     * @param
//     * @return
//     */
//    @AutoLog(value = "供应商-企业开户")
//    @ApiOperation(value = "供应商-企业开户", notes = "供应商-企业开户")
//    @GetMapping(value = "/cfca3002")
//    public Result<?> cfca3002(@RequestParam(name = "enterpriseName", required = false) String enterpriseName,
//                              @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
//                              @RequestParam(name = "identNo", required = false) String identNo,
//                              @RequestParam(name = "email", required = false) String email,
//                              @RequestParam(name = "landlinePhone", required = false) String landlinePhone,
//                              @RequestParam(name = "mobilePhone", required = false) String mobilePhone,
//                              @RequestParam(name = "authenticationMode", required = false) String authenticationMode,
//                              @RequestParam(name = "transactorName", required = false) String transactorName) {
//        try {
//            Result<?> result = cfcaFeign.cfca3002(enterpriseName, identTypeCode, identNo, email, landlinePhone, mobilePhone, authenticationMode, transactorName);
//            if (result.getCode() == 200) {
//                return Result.OK("成功");
//            }
//        } catch (Exception e) {
//        }
//        return Result.OK("开户成功!");
//    }
//
//    /**
//     * 个人开户
//     *
//     * @param
//     * @return
//     */
//    @AutoLog(value = "供应商-个人开户")
//    @ApiOperation(value = "供应商-个人开户", notes = "供应商-个人开户")
//    @GetMapping(value = "/cfca3001")
//    public Result cfca3001(@RequestParam(name = "personName", required = false) String personName,
//                           @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
//                           @RequestParam(name = "identNo", required = false) String identNo,
//                           @RequestParam(name = "mobilePhone", required = false) String mobilePhone,
//                           @RequestParam(name = "email", required = false) String email,
//                           @RequestParam(name = "authenticationMode", required = false) String authenticationMode) {
//        try {
//            Result<?> result = cfcaFeign.cfca3001(personName, identTypeCode, identNo, email, mobilePhone, authenticationMode);
//            if (result.getCode() == 200) {
//                return Result.OK("成功");
//            }
//        } catch (Exception e) {
//        }
//        return Result.OK("开户成功!");
//    }

    @AutoLog(value = "供应商-发送验证码")
    @ApiOperation(value = "供应商-发送验证码", notes = "供应商-发送验证码")
    @GetMapping("/cfca3101")
    public Result cfca3101(@RequestParam(name = "str", required = false) String str) {
        System.out.println(" str = " + str);
        try {
            // TODO: 2023/7/26
            BaseSupply byId = baseSupplyService.getById(str);
            String userId1 = byId.getAttr2();
            String projectCode1 = byId.getAttr3();
            Result<?> result = cfcaFeign.cfca3101(userId1, projectCode1);
            if (result.getCode() == 200) {
                return Result.OK("成功");
            }
        } catch (Exception e) {
        }
        return Result.OK("发送成功!");
    }

//    /**
//     *
//     * @param userId
//     * @param projectCode
//     * @param checkCode
//     * @return
//     */
//    @AutoApiLog(value = "cfca3102")
//    @ApiOperation(value = "cfca3102", notes = "cfca3102")
//    @GetMapping("/cfca3102")
//    public Result cfca3102(@RequestParam(name = "userId", required = false) String userId,
//                            @RequestParam(name = "projectCode", required = false) String projectCode,
//                            @RequestParam(name = "checkCode", required = false) String checkCode
//    ) {
//        try {
//            // TODO: 2023/7/26 这边读取供应商主数据的     checkcode 前台输入
//            Result<?> result = cfcaFeign.cfca3102(userId, projectCode,checkCode);
//            if (result.getCode() == 200) {
//                return Result.OK("成功");
//            }
//        } catch (Exception e) {
//        }
//        return Result.OK("成功!");
//    }


    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "供应商主表-通过id删除")
    @ApiOperation(value = "供应商主表-通过id删除", notes = "供应商主表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        baseSupplyService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "供应商主表-批量删除")
    @ApiOperation(value = "供应商主表-批量删除", notes = "供应商主表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.baseSupplyService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 导出
     *
     * @return
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BaseSupply baseSupply) {
        return super.exportXls(request, baseSupply, BaseSupply.class, "供应商主表");
    }

    /**
     * 导入
     *
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, BaseSupply.class);
    }
    /*---------------------------------主表处理-end-------------------------------------*/


    /*--------------------------------子表处理-供应商附件-begin----------------------------------------------*/

    /**
     * 通过主表ID查询
     *
     * @return
     */
    @AutoLog(value = "供应商附件-通过主表ID查询")
    @ApiOperation(value = "供应商附件-通过主表ID查询", notes = "供应商附件-通过主表ID查询")
    @GetMapping(value = "/listBaseSupplyFileByMainId")
    public Result<?> listBaseSupplyFileByMainId(BaseSupplyFile baseSupplyFile,
                                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                HttpServletRequest req) {
        QueryWrapper<BaseSupplyFile> queryWrapper = QueryGenerator.initQueryWrapper(baseSupplyFile, req.getParameterMap());
        Page<BaseSupplyFile> page = new Page<BaseSupplyFile>(pageNo, pageSize);
        IPage<BaseSupplyFile> pageList = baseSupplyFileService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param baseSupplyFile
     * @return
     */
    @AutoLog(value = "供应商附件-添加")
    @ApiOperation(value = "供应商附件-添加", notes = "供应商附件-添加")
    @PostMapping(value = "/addBaseSupplyFile")
    public Result<?> addBaseSupplyFile(@RequestBody BaseSupplyFile baseSupplyFile) {
        String supplyNo = baseSupplyFile.getSupplyNo();
        BaseSupply supply = baseSupplyService.getOne(Wrappers.<BaseSupply>lambdaQuery()
                .eq(BaseSupply::getSupplyNo, supplyNo));

        baseSupplyFile.setSupplierName(supply.getSupplyZhName());

        baseSupplyFileService.save(baseSupplyFile);


        actBusinessService.startAct(CommonConstant.ACT_LC_KEY_GYSFJ, CommonConstant.TABLE_NAME_BASE_SUPPLY_FILE, baseSupplyFile.getId(), 0, null);

        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param baseSupplyFile
     * @return
     */
    @AutoLog(value = "供应商附件-编辑")
    @ApiOperation(value = "供应商附件-编辑", notes = "供应商附件-编辑")
    @PutMapping(value = "/editBaseSupplyFile")
    public Result<?> editBaseSupplyFile(@RequestBody BaseSupplyFile baseSupplyFile) {
        baseSupplyFileService.updateById(baseSupplyFile);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "供应商附件-通过id删除")
    @ApiOperation(value = "供应商附件-通过id删除", notes = "供应商附件-通过id删除")
    @DeleteMapping(value = "/deleteBaseSupplyFile")
    public Result<?> deleteBaseSupplyFile(@RequestParam(name = "id", required = true) String id) {
        baseSupplyFileService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "供应商附件-批量删除")
    @ApiOperation(value = "供应商附件-批量删除", notes = "供应商附件-批量删除")
    @DeleteMapping(value = "/deleteBatchBaseSupplyFile")
    public Result<?> deleteBatchBaseSupplyFile(@RequestParam(name = "ids", required = true) String ids) {
        this.baseSupplyFileService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 导出
     *
     * @return
     */
    @RequestMapping(value = "/exportBaseSupplyFile")
    public ModelAndView exportBaseSupplyFile(HttpServletRequest request, BaseSupplyFile baseSupplyFile) {
        // Step.1 组装查询条件
        QueryWrapper<BaseSupplyFile> queryWrapper = QueryGenerator.initQueryWrapper(baseSupplyFile, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // Step.2 获取导出数据
        List<BaseSupplyFile> pageList = baseSupplyFileService.list(queryWrapper);
        List<BaseSupplyFile> exportList = null;

        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
            exportList = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        } else {
            exportList = pageList;
        }

        // Step.3 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "供应商附件"); //此处设置的filename无效 ,前端会重更新设置一下
        mv.addObject(NormalExcelConstants.CLASS, BaseSupplyFile.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("供应商附件报表", "导出人:" + sysUser.getRealname(), "供应商附件"));
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }

    /**
     * 导入
     *
     * @return
     */
    @RequestMapping(value = "/importBaseSupplyFile/{mainId}")
    public Result<?> importBaseSupplyFile(HttpServletRequest request, HttpServletResponse response, @PathVariable("mainId") String mainId) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<BaseSupplyFile> list = ExcelImportUtil.importExcel(file.getInputStream(), BaseSupplyFile.class, params);
                for (BaseSupplyFile temp : list) {
                    temp.setSupplyNo(mainId);
                }
                long start = System.currentTimeMillis();
                baseSupplyFileService.saveBatch(list);
                log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
                return Result.OK("文件导入成功！数据行数：" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C070(01):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C070(02):文件导入失败！");
    }

    /*--------------------------------子表处理-供应商附件-end----------------------------------------------*/


}
