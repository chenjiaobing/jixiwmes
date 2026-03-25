package com.base.modules.jeeoms.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.OmsFrontPage;
import com.base.modules.jeeoms.entity.OmsFrontPageDetail;
import com.base.modules.jeeoms.service.IOmsConfigService;
import com.base.modules.jeeoms.service.IOmsFrontPageDetailService;
import com.base.modules.jeeoms.service.IOmsFrontPageService;
import com.base.modules.jeeoms.upsEntity.vo.OmsFrontPagePage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: oms_front_page
 * @Author: base-boot
 * @Date: 2022-08-02
 * @Version: V1.0
 */
@Api(tags = "oms_front_page")
@RestController
@RequestMapping("/jeeoms/omsFrontPage")
@Slf4j
public class OmsFrontPageController {
    @Autowired
    private IOmsFrontPageService omsFrontPageService;
    @Autowired
    private IOmsFrontPageDetailService omsFrontPageDetailService;
    @Autowired
    private IOmsConfigService omsConfigService;

    /**
     * 分页列表查询
     *
     * @param omsFrontPage
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "oms_front_page-分页列表查询")
    @ApiOperation(value = "oms_front_page-分页列表查询", notes = "oms_front_page-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(OmsFrontPage omsFrontPage,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<OmsFrontPage> queryWrapper = QueryGenerator.initQueryWrapper(omsFrontPage, req.getParameterMap());
        Page<OmsFrontPage> page = new Page<OmsFrontPage>(pageNo, pageSize);
        IPage<OmsFrontPage> pageList = omsFrontPageService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param omsFrontPagePage
     * @return
     */
    @AutoLog(value = "oms_front_page-添加")
    @ApiOperation(value = "oms_front_page-添加", notes = "oms_front_page-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody OmsFrontPagePage omsFrontPagePage) {
        OmsFrontPage omsFrontPage = new OmsFrontPage();
        BeanUtils.copyProperties(omsFrontPagePage, omsFrontPage);
        omsFrontPageService.saveMain(omsFrontPage, omsFrontPagePage.getOmsFrontPageDetailList());
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param omsFrontPagePage
     * @return
     */
    @AutoLog(value = "oms_front_page-编辑")
    @ApiOperation(value = "oms_front_page-编辑", notes = "oms_front_page-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody OmsFrontPagePage omsFrontPagePage) {
        OmsFrontPage omsFrontPage = new OmsFrontPage();
        BeanUtils.copyProperties(omsFrontPagePage, omsFrontPage);
        OmsFrontPage omsFrontPageEntity = omsFrontPageService.getById(omsFrontPage.getId());
        if (omsFrontPageEntity == null) {
            return Result.error("C219(01):oms_front_page-编辑,[id:%s]未找到对应数据",omsFrontPage.getId());
        }
        omsFrontPageService.updateMain(omsFrontPage, omsFrontPagePage.getOmsFrontPageDetailList());
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_front_page-通过id删除")
    @ApiOperation(value = "oms_front_page-通过id删除", notes = "oms_front_page-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        omsFrontPageService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "oms_front_page-批量删除")
    @ApiOperation(value = "oms_front_page-批量删除", notes = "oms_front_page-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.omsFrontPageService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_front_page-通过id查询")
    @ApiOperation(value = "oms_front_page-通过id查询", notes = "oms_front_page-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        OmsFrontPage omsFrontPage = omsFrontPageService.getById(id);
        if (omsFrontPage == null) {
            return Result.error("C219(02):oms_front_page-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(omsFrontPage);

    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "oms_front_page_detail通过主表ID查询")
    @ApiOperation(value = "oms_front_page_detail主表ID查询", notes = "oms_front_page_detail-通主表ID查询")
    @GetMapping(value = "/queryOmsFrontPageDetailByMainId")
    public Result<?> queryOmsFrontPageDetailListByMainId(@RequestParam(name = "id", required = true) String id) {
        List<OmsFrontPageDetail> omsFrontPageDetailList = omsFrontPageDetailService.selectByMainId(id);
        return Result.OK(omsFrontPageDetailList);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param omsFrontPage
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OmsFrontPage omsFrontPage) {
        // Step.1 组装查询条件查询数据
        QueryWrapper<OmsFrontPage> queryWrapper = QueryGenerator.initQueryWrapper(omsFrontPage, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<OmsFrontPage> queryList = omsFrontPageService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<OmsFrontPage> omsFrontPageList = new ArrayList<OmsFrontPage>();
        if (oConvertUtils.isEmpty(selections)) {
            omsFrontPageList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            omsFrontPageList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<OmsFrontPagePage> pageList = new ArrayList<OmsFrontPagePage>();
        for (OmsFrontPage main : omsFrontPageList) {
            OmsFrontPagePage vo = new OmsFrontPagePage();
            BeanUtils.copyProperties(main, vo);
            List<OmsFrontPageDetail> omsFrontPageDetailList = omsFrontPageDetailService.selectByMainId(main.getId());
            vo.setOmsFrontPageDetailList(omsFrontPageDetailList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "oms_front_page列表");
        mv.addObject(NormalExcelConstants.CLASS, OmsFrontPagePage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("oms_front_page数据", "导出人:" + sysUser.getRealname(), "oms_front_page"));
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
                List<OmsFrontPagePage> list = ExcelImportUtil.importExcel(file.getInputStream(), OmsFrontPagePage.class, params);
                for (OmsFrontPagePage page : list) {
                    OmsFrontPage po = new OmsFrontPage();
                    BeanUtils.copyProperties(page, po);
                    omsFrontPageService.saveMain(po, page.getOmsFrontPageDetailList());
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C219(03):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C219(04):文件导入失败！");
    }


    /**
     * 首页收据配置接口
     *
     * @return
     */
    @AutoLog(value = "首页收据配置接口")
    @ApiOperation(value = "首页收据配置接口", notes = "首页收据配置接口")
    @GetMapping(value = "/queryOmsConfigNum")
    public Result<?> queryOmsConfigNum() {
        List<OmsFrontPagePage> pages = new ArrayList<>();
        List<OmsFrontPage> omsFrontPages = omsFrontPageService.lambdaQuery().eq(OmsFrontPage::getOmsStatus, "0").list();
        if (CollectionUtil.isNotEmpty(omsFrontPages)) {
            for (OmsFrontPage omsFrontPage : omsFrontPages) {
                if (omsFrontPage.getOmsType().equals("1") || omsFrontPage.getOmsType().equals("2")
                        ||omsFrontPage.getOmsType().equals("4") ) {
                    //主表sql
                    String omsSql1 = omsFrontPage.getOmsSql();
                    if (StringUtil.isNotEmpty(omsSql1)) {
                        List<OmsFrontPage> omsFrontPages1 = omsFrontPageDetailService.queryListType01(omsSql1);
                        if (CollectionUtil.isNotEmpty(omsFrontPages1)) {
                            OmsFrontPage omsFrontPage1 = omsFrontPages1.get(0);
                            omsFrontPage.setQuery01(omsFrontPage1.getQuery01());
                        }
                    }
                    OmsFrontPagePage pagePage = new OmsFrontPagePage();
                    BeanUtils.copyProperties(omsFrontPage, pagePage);
                    List<OmsFrontPageDetail> omsFrontPageDetails = omsFrontPageDetailService.selectByMainId(omsFrontPage.getId());
                    Assert.notEmpty(omsFrontPageDetails, "查无子数据");
                    List<OmsFrontPageDetail> resultEntities = new ArrayList<>();
                    for (OmsFrontPageDetail omsFrontPageDetail : omsFrontPageDetails) {
                        String omsSql = omsFrontPageDetail.getOmsSql();
                        //查询子表
                        List<OmsFrontPageDetail> omsFrontPageDetails1 = omsFrontPageDetailService.queryListType02(omsSql);
                        if (CollectionUtil.isNotEmpty(omsFrontPageDetails1)) {
                            OmsFrontPageDetail omsFrontPageDetail1 = omsFrontPageDetails1.get(0);
                            if (omsFrontPageDetail1 != null && StringUtil.isNotEmpty(omsFrontPageDetail1.getQuery01())) {
                                omsFrontPageDetail.setQuery01(omsFrontPageDetail1.getQuery01());
                            }
                        }
                        resultEntities.add(omsFrontPageDetail);
                    }
                    pagePage.setOmsFrontPageDetailList(resultEntities);
                    pages.add(pagePage);
                } else if (omsFrontPage.getOmsType().equals("5")){
                    //主表sql
                    String omsSql1 = omsFrontPage.getOmsSql();
                    if (StringUtil.isNotEmpty(omsSql1)) {
                        List<OmsFrontPage> omsFrontPages1 = omsFrontPageDetailService.queryListType01(omsSql1);
                        if (CollectionUtil.isNotEmpty(omsFrontPages1)) {
                            OmsFrontPage omsFrontPage1 = omsFrontPages1.get(0);
                            omsFrontPage.setQuery01(omsFrontPage1.getQuery01());
                        }
                    }
                    OmsFrontPagePage pagePage = new OmsFrontPagePage();
                    BeanUtils.copyProperties(omsFrontPage, pagePage);
                    List<OmsFrontPageDetail> omsFrontPageDetails = omsFrontPageDetailService.selectByMainId(omsFrontPage.getId());
                    Assert.notEmpty(omsFrontPageDetails, "查无子数据");
                    List<OmsFrontPageDetail> resultEntities = new ArrayList<>();
                    for (OmsFrontPageDetail omsFrontPageDetail : omsFrontPageDetails) {
                        String omsSql = omsFrontPageDetail.getOmsSql();
                        //查询子表
                        List<OmsFrontPageDetail> omsFrontPageDetails1 = omsFrontPageDetailService.queryListType02(omsSql);
                        if (CollectionUtil.isNotEmpty(omsFrontPageDetails1)) {
                            for (OmsFrontPageDetail omsFrontPageDetail1 : omsFrontPageDetails1) {
                                if (omsFrontPageDetail1 != null ) {
                                    OmsFrontPageDetail pageDetail = new OmsFrontPageDetail();
                                    BeanUtil.copyProperties(omsFrontPageDetail,pageDetail);
                                    if (StringUtil.isNotEmpty(omsFrontPageDetail1.getQuery01())){
                                        pageDetail.setQuery01(omsFrontPageDetail1.getQuery01());
                                    }
                                    if (StringUtil.isNotEmpty(omsFrontPageDetail1.getQuery02())){
                                        pageDetail.setQuery02(omsFrontPageDetail1.getQuery02());
                                    }
                                    resultEntities.add(pageDetail);
                                }
                            }
                        }
                    }
                    pagePage.setOmsFrontPageDetailList(resultEntities);
                    pages.add(pagePage);
                }else if ( omsFrontPage.getOmsType().equals("6") ){
                    //主表sql
                    String omsSql1 = omsFrontPage.getOmsSql();
                    OmsFrontPagePage pagePage = new OmsFrontPagePage();
                    BeanUtils.copyProperties(omsFrontPage, pagePage);
                    //查询子表
                    List<OmsFrontPageDetail> omsFrontPageDetails1 = omsFrontPageDetailService.queryListType02(omsSql1);
                    if (CollectionUtil.isNotEmpty(omsFrontPageDetails1)){
                        for (OmsFrontPageDetail omsFrontPageDetail : omsFrontPageDetails1) {
                            String query02 = omsFrontPageDetail.getQuery02();
                            omsFrontPageDetail.setQuery02(query02.split(" ")[0]);
                            omsFrontPageDetail.setQuery01(omsFrontPageDetail.getQuery01());
                            omsFrontPageDetail.setQuery03(omsFrontPageDetail.getQuery03());
                        }
                    }
                    pagePage.setOmsFrontPageDetailList(omsFrontPageDetails1);
                    pages.add(pagePage);
                }else {
                    //主表sql
                    String omsSql1 = omsFrontPage.getOmsSql();
                    OmsFrontPagePage pagePage = new OmsFrontPagePage();
                    BeanUtils.copyProperties(omsFrontPage, pagePage);
                    //查询子表
                    List<OmsFrontPageDetail> omsFrontPageDetails1 = omsFrontPageDetailService.queryListType02(omsSql1);
                    if (CollectionUtil.isNotEmpty(omsFrontPageDetails1)){
                        for (OmsFrontPageDetail omsFrontPageDetail : omsFrontPageDetails1) {
                            String query02 = omsFrontPageDetail.getQuery02();
                            omsFrontPageDetail.setQuery02(query02.split(" ")[0]);
                        }
                    }
                    pagePage.setOmsFrontPageDetailList(omsFrontPageDetails1);
                    pages.add(pagePage);
                }
            }
        }
        return Result.OK(pages);
    }

}
