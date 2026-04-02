package com.base.modules.lwwms.document.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.api.entity.BusiStockWv;
import com.base.modules.api.entity.LwDocumentExt;
import com.base.modules.feign.SysRemoteApi;
import com.base.modules.lwwms.document.entity.*;
import com.base.modules.lwwms.document.service.ILwDocumentItemService;
import com.base.modules.lwwms.document.service.ILwDocumentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_PLD;

/**
 * @Description: 单据表
 * @Author: base-boot
 * @Date: 2023-05-18
 * @Version: V1.0
 */
@Api(tags = "单据表")
@RestController
@RequestMapping("/document/lwDocument")
@Slf4j
public class LwDocumentController extends BaseController<LwDocument, ILwDocumentService> {

    @Autowired
    private SysRemoteApi sysRemoteApi;

    @Autowired
    private ILwDocumentService lwDocumentService;

    @Autowired
    private ILwDocumentItemService lwDocumentItemService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;


    /*---------------------------------主表处理-begin-------------------------------------*/

    /**
     * 分页列表查询
     *
     * @param lwDocument
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "单据表-分页列表查询")
    @ApiOperation(value = "单据表-分页列表查询", notes = "单据表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(LwDocument lwDocument,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {

        LwDocument lwDocument1 = new LwDocument();
        BeanUtils.copyProperties(lwDocument,lwDocument1);
        lwDocument.setStatusorder("");

        String type = lwDocument.getType();
        lwDocument.setType(null);
        QueryWrapper<LwDocument> queryWrapper = QueryGenerator.initQueryWrapper(lwDocument, req.getParameterMap());
            type = type.replaceAll("\\*", "");
        if (StringUtil.isNotEmpty(type)) {
            if (type.contains(",")) {
                String[] split = type.split(",");
                queryWrapper.in("TYPE", split);
            } else {
                queryWrapper.eq("TYPE", type);
            }
        }
        Page<LwDocument> page = new Page<LwDocument>(pageNo, pageSize);
        String statusorder = lwDocument1.getStatusorder();
        if ("1".equals(statusorder)) {
            queryWrapper.eq("statusorder", "已下发");
        } else if ("0".equals(statusorder)) {
            queryWrapper.eq("statusorder", "已获取");
        }
        IPage<LwDocument> pageList = lwDocumentService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /*---------------------------------主表处理-begin-------------------------------------*/
    /**
     * 分页列表查询
     *
     * @param req
     * @return
     */
    @AutoLog(value = "单据表-分页列表查询")
    @ApiOperation(value = "单据表-分页列表查询", notes = "单据表-分页列表查询")
    @GetMapping(value = "/getprint")
    public Result<?> getprint(@RequestParam(name = "id", required = true) String id,
                                   HttpServletRequest req) {
        LwDocument byId = lwDocumentService.getById(id);
        LwDocumentPrint vo = new LwDocumentPrint();
        BeanUtils.copyProperties(byId, vo);
        List<DictModel> dictItems = sysBaseAPI.getDictItems(CommonConstant.DICT_JIANYAN_BIAOSHI);
        for (DictModel dictItem : dictItems) {
            if (CommonConstant.DICT_JIANYAN_BIAOSHI_SHOW.equals(dictItem.getValue())){
                vo.setQuery10(dictItem.getText());
            }
        }
        List<LwDocumentItem> lwDocumentItems = lwDocumentItemService.selectByMainId(byId.getId());
        Map<String, List<LwDocumentItem>> collect = lwDocumentItems.stream().collect(Collectors.groupingBy(item ->   item.getEbeln()+ item.getEbelp()+item.getMatnr() + item.getCharg()+ item.getProcharg() ));
        List<LwDocumentItem> busiOmImportInfos = new ArrayList<>();
        for (Map.Entry<String, List<LwDocumentItem>> mentry : collect.entrySet()) {
            List<LwDocumentItem> value1 = mentry.getValue();
            LwDocumentItem info = value1.get(0);
            BigDecimal menge = value1.stream().map(item -> new BigDecimal(item.getMenge())).reduce(BigDecimal.ZERO, BigDecimal::add);
            info.setMenge(menge.toString());
            String guige = "";
            try{
                Result<?> result = sysRemoteApi.queryByGoodsNo(info.getMatnr());
                if (result.getCode() == 200){
                    BaseGoods baseGoods = JSON.parseObject(result.getResult().toString(), BaseGoods.class);
                    if (baseGoods != null) {
                        guige = baseGoods.getGroes();
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }
            info.setScft(guige);
            busiOmImportInfos.add(info);
        }
        vo.setList(busiOmImportInfos);
        return Result.OK(vo);
    }
    /**
     * 下发单据
     *
     * @param lwDocument
     * @return
     */
    @AutoLog(value = "单据表-下发单据")
    @ApiOperation(value = "单据表-下发单据", notes = "单据表-下发单据")
    @PostMapping(value = "/distribute")
    public Result<?> distribute(@RequestBody LwDocument lwDocument) {
        String statusorder = lwDocument.getStatusorder();
        if ("已下发".equals(statusorder)) {
            return Result.error("C210(01):单据表-下发单据,[statusOrder:%s]无法进行重复下发",statusorder);
        }
        sysRemoteApi.generateInOutbyId(lwDocument.getOrdercode());
        return Result.OK("添加成功！");
    }

    /**
     * 添加
     *
     * @param lwDocument
     * @return
     */
    @AutoLog(value = "单据表-添加")
    @ApiOperation(value = "单据表-添加", notes = "单据表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody LwDocument lwDocument) {
        lwDocumentService.save(lwDocument);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param lwDocument
     * @return
     */
    @AutoLog(value = "单据表-编辑")
    @ApiOperation(value = "单据表-编辑", notes = "单据表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody LwDocument lwDocument) {
        lwDocumentService.updateById(lwDocument);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "单据表-通过id删除")
    @ApiOperation(value = "单据表-通过id删除", notes = "单据表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        lwDocumentService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "单据表-批量删除")
    @ApiOperation(value = "单据表-批量删除", notes = "单据表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.lwDocumentService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 导出
     *
     * @return
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LwDocument lwDocument) {
        // Step.1 组装查询条件查询数据
        String replace = lwDocument.getType().replace("*", "");
        lwDocument.setType(replace);
        QueryWrapper<LwDocument> queryWrapper = QueryGenerator.initQueryWrapper(lwDocument, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //Step.2 获取导出数据
        List<LwDocument> queryList = lwDocumentService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<LwDocument> busiOmList = new ArrayList<LwDocument>();
        if (oConvertUtils.isEmpty(selections)) {
            busiOmList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            busiOmList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
        }
        // Step.3 组装pageList
        List<LwdocumentImportPage> pageList = new ArrayList<LwdocumentImportPage>();
        for (LwDocument main : busiOmList) {
            LwdocumentImportPage vo = new LwdocumentImportPage();
            BeanUtils.copyProperties(main, vo);
            List<LwDocumentItem> lwDocumentItems = lwDocumentItemService.selectByMainId(main.getId());
            List<LwDocumentItemImport> busiOmImportInfos = new ArrayList<>();
            for (LwDocumentItem busiOmInfo : lwDocumentItems) {
                LwDocumentItemImport busiOmImportInfo = new LwDocumentItemImport();
                BeanUtils.copyProperties(busiOmInfo, busiOmImportInfo);
                busiOmImportInfos.add(busiOmImportInfo);
            }
            vo.setList(busiOmImportInfos);
            pageList.add(vo);
        }
        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "单据表");
        mv.addObject(NormalExcelConstants.CLASS, LwdocumentImportPage.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("单据表数据", "导出人:" + sysUser.getRealname(), "单据表数据"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

    /**
     * 导入
     *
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
                List<LwdocumentImportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), LwdocumentImportPage.class, params);
                for (LwdocumentImportPage page : list) {
                    LwDocument po = new LwDocument();
                    BeanUtils.copyProperties(page, po);
                    po.setStatusorder("已获取");
                    String ordercode = page.getOrdercode();
                    if (StringUtil.isEmpty(po.getType())) {
                        return Result.error("C210(02):[type]类型不能为空");
                    }
                    if (StringUtil.isEmpty(ordercode)) {
                        return Result.error("C210(03):[ordercode]单号不能为空");
                    }
                    if (StringUtil.isEmpty(po.getFactory())) {
                        return Result.error("C210(04):[factory]工厂不能为空");
                    }
                    if (StringUtil.isEmpty(po.getLgort())) {
                        return Result.error("C210(05):[lgort]库存地点不能为空");
                    }
                    if (po.getType().contains(REQ_TYPE_PLD)&&StringUtil.isEmpty(po.getEkorg())) {
                        return Result.error("C210(06):PLD采购组织(收货库存地点)不能为空");
                    }

                    if (page.getList() == null || page.getList().size() == 0) {
                        return Result.error("C210(07):详细信息不能为空");
                    }
                    for (LwDocumentItemImport itemImport : page.getList()) {
//                        if (StringUtil.isEmpty(itemImport.getPstyp())) {
//                            return Result.error("项目类别不能为空");
//                        }
                        if (StringUtil.isEmpty(itemImport.getMatnr())) {
                            return Result.error("C210(08):[matnr]物料编码不能为空");
                        }
                        if (StringUtil.isEmpty(itemImport.getMenge())) {
                            return Result.error("C210(09):[menge]数量不能为空");
                        }
                        if (StringUtil.isEmpty(itemImport.getLmein())) {
                            return Result.error("C210(10):[lmein]单位不能为空");
                        }
                        try {
                            BigDecimal menge = new BigDecimal(itemImport.getMenge());
                            if (menge.doubleValue() <= 0) {
                                return Result.error("C210(11):[menge]数量必须大于0");
                            }
                        } catch (Exception e) {
                            return Result.error("C210(12):数量格式有误");
                        }
                        try{
                            Result<?> result = sysRemoteApi.queryByGoodsNo(itemImport.getMatnr());
                            if (result.getCode() == 200){
                                BaseGoods baseGoods = JSON.parseObject(result.getResult().toString(), BaseGoods.class);
                                if (baseGoods == null) {
                                        return Result.error("C210(13):[matnr:%s]物料编码在WMS中不存在",itemImport.getMatnr());
                                }
                            }else{
                                return Result.error("C210(14):[matnr:%s]物料编码在WMS中不存在",itemImport.getMatnr());
                            }
                        }catch (Exception e){
                            return Result.error(e.getMessage());
                        }


                    }
                    List<LwDocument> docs = lwDocumentService.lambdaQuery().eq(LwDocument::getOrdercode, ordercode).list();
                    if (docs != null && docs.size() > 0) {
                        for (LwDocument doc : docs) {
                            if ("已下发".equals(doc.getStatusorder())) {
                                return Result.error("C210(15):[ssstatusorder]系统存在已下发的单据A");
                            }
                        }
                        for (LwDocument doc : docs) {
                            lwDocumentItemService.deleteByMainId(doc.getId());
                                     }
                        po.setId(docs.get(0).getId());
                    }
                    lwDocumentService.saveOrUpdate(po);
                    for (LwDocumentItemImport itemImport : page.getList()) {
                        LwDocumentItem info = new LwDocumentItem();
                        BeanUtils.copyProperties(itemImport, info);
                        info.setOtid(po.getId());
                        info.setType(po.getType());
                        info.setAsscode(ordercode);
                        info.setStatusitem("已获取");
                        info.setYqmenge("0");
                        info.setWqmenge(info.getMenge());
                        lwDocumentItemService.save(info);
                    }
                }
                return Result.OK("文件导入成功！数据行数:" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C210(16):[type]文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C210(17):文件导入失败！");
    }
    /*---------------------------------主表处理-end-------------------------------------*/
    /*--------------------------------子表处理-lw_document_item-begin----------------------------------------------*/

    /**
     * 通过主表ID查询
     *
     * @return
     */
    @AutoLog(value = "lw_document_item-通过主表ID查询")
    @ApiOperation(value = "lw_document_item-通过主表ID查询", notes = "lw_document_item-通过主表ID查询")
    @GetMapping(value = "/listLwDocumentItemByMainId")
    public Result<?> listLwDocumentItemByMainId(LwDocumentItem lwDocumentItem,
                                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                HttpServletRequest req) {
        QueryWrapper<LwDocumentItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentItem, req.getParameterMap());
        Page<LwDocumentItem> page = new Page<LwDocumentItem>(pageNo, pageSize);
        IPage<LwDocumentItem> pageList = lwDocumentItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过主表ID查询
     *
     * @return
     */
    @AutoLog(value = "lw_document_item-通过主表ID查询")
    @ApiOperation(value = "lw_document_item-通过主表ID查询", notes = "lw_document_item-通过主表ID查询")
    @GetMapping(value = "/listLwDocumentItem")
    public Result<?> listLwDocumentItem(LwDocumentItem lwDocumentItem,
                                        @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                        HttpServletRequest req) {
        QueryWrapper<LwDocumentItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentItem, req.getParameterMap());
        queryWrapper.gt("WQMENGE", 0);
        queryWrapper.ne("RETPO", "X");
        queryWrapper.ne("LOEKZ", "L");
        queryWrapper.ne("ELIKZ", "X");
        Page<LwDocumentItem> page = new Page<LwDocumentItem>(pageNo, pageSize);
        IPage<LwDocumentItem> pageList = lwDocumentItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param lwDocumentItem
     * @return
     */
    @AutoLog(value = "lw_document_item-添加")
    @ApiOperation(value = "lw_document_item-添加", notes = "lw_document_item-添加")
    @PostMapping(value = "/addLwDocumentItem")
    public Result<?> addLwDocumentItem(@RequestBody LwDocumentItem lwDocumentItem) {
        lwDocumentItemService.save(lwDocumentItem);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param lwDocumentItem
     * @return
     */
    @AutoLog(value = "lw_document_item-编辑")
    @ApiOperation(value = "lw_document_item-编辑", notes = "lw_document_item-编辑")
    @PutMapping(value = "/editLwDocumentItem")
    public Result<?> editLwDocumentItem(@RequestBody LwDocumentItem lwDocumentItem) {
        if (StringUtil.isEmpty(lwDocumentItem.getId())) {
            return Result.error("C210(18):编辑失败，记录不存在！");
        }
        if (StringUtil.isEmpty(lwDocumentItem.getOtid())) {
            return Result.error("C210(19):编辑失败，关联ID不存在！");
        }
        LwDocument doc = lwDocumentService.getById(lwDocumentItem.getOtid());
        if (doc == null) {
            return Result.error("C210(20):编辑失败，单据不存在！");
        }
        if ("已下发".equals(doc.getStatusorder())) {
            return Result.error("C210(21):编辑失败，单据已下发！");
        }
        lwDocumentItemService.updateById(lwDocumentItem);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "lw_document_item-通过id删除")
    @ApiOperation(value = "lw_document_item-通过id删除", notes = "lw_document_item-通过id删除")
    @DeleteMapping(value = "/deleteLwDocumentItem")
    public Result<?> deleteLwDocumentItem(@RequestParam(name = "id", required = true) String id) {
        lwDocumentItemService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "lw_document_item-批量删除")
    @ApiOperation(value = "lw_document_item-批量删除", notes = "lw_document_item-批量删除")
    @DeleteMapping(value = "/deleteBatchLwDocumentItem")
    public Result<?> deleteBatchLwDocumentItem(@RequestParam(name = "ids", required = true) String ids) {
        this.lwDocumentItemService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 导出
     *
     * @return
     */
    @RequestMapping(value = "/exportLwDocumentItem")
    public ModelAndView exportLwDocumentItem(HttpServletRequest request, LwDocumentItem lwDocumentItem) {
        // Step.1 组装查询条件
        QueryWrapper<LwDocumentItem> queryWrapper = QueryGenerator.initQueryWrapper(lwDocumentItem, request.getParameterMap());
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // Step.2 获取导出数据
        List<LwDocumentItem> pageList = lwDocumentItemService.list(queryWrapper);
        List<LwDocumentItem> exportList = null;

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
        mv.addObject(NormalExcelConstants.FILE_NAME, "lw_document_item"); //此处设置的filename无效 ,前端会重更新设置一下
        mv.addObject(NormalExcelConstants.CLASS, LwDocumentItem.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("lw_document_item报表", "导出人:" + sysUser.getRealname(), "lw_document_item"));
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }

    /**
     * 导入
     *
     * @return
     */
    @RequestMapping(value = "/importLwDocumentItem/{mainId}")
    public Result<?> importLwDocumentItem(HttpServletRequest request, HttpServletResponse response, @PathVariable("mainId") String mainId) {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            MultipartFile file = entity.getValue();// 获取上传文件对象
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            try {
                List<LwDocumentItem> list = ExcelImportUtil.importExcel(file.getInputStream(), LwDocumentItem.class, params);
                for (LwDocumentItem temp : list) {
                    temp.setOtid(mainId);
                }
                long start = System.currentTimeMillis();
                lwDocumentItemService.saveBatch(list);
                log.info("消耗时间" + (System.currentTimeMillis() - start) + "毫秒");
                return Result.OK("文件导入成功！数据行数：" + list.size());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                return Result.error("C210(22):文件导入失败:%s" , e.getMessage());
            } finally {
                try {
                    file.getInputStream().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return Result.error("C210(23):文件导入失败！");
    }

    /*--------------------------------子表处理-lw_document_item-end----------------------------------------------*/


    @PostMapping("/djjdLwDocumentItem")
    public Result<?> djjdLwDocumentItem(@RequestBody LwDocumentExt lwDocument) {
        if (Objects.nonNull(lwDocument)) {
            if (Objects.isNull(lwDocument)) {
                return Result.error("C210(39):单据信息不能为空");
            }
            if (CollectionUtil.isEmpty(lwDocument.getBusiOmInfoList())){
                return Result.error("C210(40):单据详情不能为空");
            }else {
                List<LwDocumentItem> itemList = new ArrayList<>();
                for (int i = 0; i < lwDocument.getBusiOmInfoList().size(); i++) {
                    GoodsStockList goodsStockList = lwDocument.getBusiOmInfoList().get(i);
                    LwDocumentItem lwDocumentItem = new LwDocumentItem();

                    lwDocumentItem.setOtid(lwDocument.getId());
                    lwDocumentItem.setAsscode(lwDocument.getOrdercode());
                    lwDocumentItem.setStatusitem("已获取");
                    lwDocumentItem.setType(lwDocument.getType());
                    lwDocumentItem.setWqmenge(goodsStockList.getPlanNum());
                    lwDocumentItem.setYqmenge("0");
                    lwDocumentItem.setPstyp("Z");
                    lwDocumentItem.setMeins(goodsStockList.getUnit());
                    lwDocumentItem.setPosnr("");
                    lwDocumentItem.setMatnr(goodsStockList.getMaterialCode());
                    lwDocumentItem.setMaktx(goodsStockList.getMaterialName());
                    lwDocumentItem.setCharg(goodsStockList.getBatchNo());
                    lwDocumentItem.setLifnrname(goodsStockList.getSupplierName());
                    lwDocumentItem.setLifnr(goodsStockList.getSupplierCode());
                    lwDocumentItem.setWhltn("A1-01");
                    lwDocumentItem.setMenge(goodsStockList.getPlanNum());
                    lwDocumentItem.setLmein(goodsStockList.getUnit());
                    lwDocumentItem.setRemark(goodsStockList.getRemark());
                    lwDocumentItem.setQrcode(goodsStockList.getQrcode());

                    if (StringUtil.isEmpty(lwDocumentItem.getLmein())) {
                        return Result.error("C210(24):单位不能为空");
                    }
                    if (StringUtil.isEmpty(lwDocumentItem.getMatnr())) {
                        return Result.error("C210(25):物料编码不能为空");
                    }
                    if (StringUtil.isEmpty(lwDocumentItem.getMaktx())) {
                        return Result.error("C210(26):物料名称不能为空");
                    }
                    if (StringUtil.isEmpty(lwDocumentItem.getMenge())) {
                        return Result.error("C210(27):%s数量不能为空",lwDocumentItem.getMatnr());
                    } else {
                        try {
                            double v = Double.parseDouble(lwDocumentItem.getMenge());
                            if (v <= 0.001) {
                                return Result.error("C210(28):%s数量不能小于零",lwDocumentItem.getMatnr());
                            }
                        } catch (Exception e) {
                            return Result.error("C210(29):%s数据类型错误%s",lwDocumentItem.getMatnr() , lwDocumentItem.getMenge() );
                        }
                    }
                    itemList.add(lwDocumentItem);
                }
                String factory = lwDocument.getFactory();
                String lgort1 = lwDocument.getLgort();
                for (LwDocumentItem ext : itemList) {
                    String matnr = ext.getMatnr();
                    String menge = ext.getMenge();
                    String qrcode = ext.getQrcode();
                    String lifnr = ext.getLifnr();
                    String charg = ext.getCharg();
                    String lgort = ext.getLgort();
                    String whltn = ext.getWhltn();

                    BusiStockWv stockWv = new BusiStockWv();
                    stockWv.setSupplierCode(lifnr);
                    stockWv.setWarehouseCode(lgort1);
                    stockWv.setStackNo(qrcode);
                    stockWv.setMaterialCode(matnr);
                    Result<?> result = sysRemoteApi.getStockWvList(stockWv);
                    Result ret = JSONObject.parseObject(JSON.toJSONString(result)).toJavaObject(Result.class);
                    Integer code = ret.getCode();
                    if (200 == code) {
                        Object result1 = ret.getResult();
                        String s = JSON.toJSONString(result1);
                        List<BusiStockWv> busiStockWvs = JSONArray.parseArray(s, BusiStockWv.class);
                        List<BusiStockWv> stockWvs = busiStockWvs.stream().filter(item->item.getStackNo().equals(qrcode)).collect(Collectors.toList());
                        Double sum = stockWvs.stream().mapToDouble(item -> Double.valueOf(item.getStockNum().toString())).sum();
                        System.out.println(sum);
                        Double aDouble = new Double(menge);
                        System.out.println(aDouble);
                        int compare = Double.compare(sum, aDouble);
                        System.out.println(compare);
                        if (compare == -1) {
                            return Result.error("C210(30):物料号:%s库存只有 %s 库存不足校验失败",matnr,sum.toString());
                        }
                    }
                }
            }
            if (StringUtil.isEmpty(lwDocument.getType())) {
                return Result.error("C210(31):类型不能为空");
            }
            if (StringUtil.isEmpty(lwDocument.getFactory())) {
                return Result.error("C210(32):工厂不能为空");
            }
            if (StringUtil.isEmpty(lwDocument.getLgort())) {
                return Result.error("C210(33):库存地点不能为空");
            }

            String format = null;
            synchronized (this) {
                LocalDateTime now = LocalDateTime.now();
                format = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            }
            //单号
            String orderCode = lwDocument.getType() + format;
            lwDocument.setStatusorder("已获取");
            lwDocument.setOrdercode(orderCode);

            LambdaQueryWrapper<LwDocument> lwDocumentLambdaQueryWrapper = new LambdaQueryWrapper<>();
            lwDocumentLambdaQueryWrapper.eq(LwDocument::getOrdercode, orderCode);
            List<LwDocument> list1 = lwDocumentService.list(lwDocumentLambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(list1)) {
                return Result.OK("C210(34):单据信息已存在");
            }

            boolean save = lwDocumentService.save(lwDocument);
            if (save) {
                if (CollectionUtil.isNotEmpty(lwDocument.getBusiOmInfoList())) {
                    List<LwDocumentItem> list = new ArrayList<>();
                    for (int i = 0; i < lwDocument.getBusiOmInfoList().size(); i++) {
                        GoodsStockList goodsStockList = lwDocument.getBusiOmInfoList().get(i);
                        LwDocumentItem lwDocumentItem = new LwDocumentItem();

                        lwDocumentItem.setOtid(lwDocument.getId());
                        lwDocumentItem.setAsscode(lwDocument.getOrdercode());
                        lwDocumentItem.setStatusitem("已获取");
                        lwDocumentItem.setType(lwDocument.getType());
                        lwDocumentItem.setWqmenge(goodsStockList.getPlanNum());
                        lwDocumentItem.setYqmenge("0");
                        lwDocumentItem.setPstyp("Z");
                        lwDocumentItem.setMeins(goodsStockList.getUnit());
                        lwDocumentItem.setPosnr("");
                        lwDocumentItem.setMatnr(goodsStockList.getMaterialCode());
                        lwDocumentItem.setMaktx(goodsStockList.getMaterialName());
                        lwDocumentItem.setCharg(goodsStockList.getBatchNo());
                        lwDocumentItem.setLifnrname(goodsStockList.getSupplierName());
                        lwDocumentItem.setLifnr(goodsStockList.getSupplierCode());
                        lwDocumentItem.setWhltn("A1-01");
                        lwDocumentItem.setMenge(goodsStockList.getPlanNum());
                        lwDocumentItem.setLmein(goodsStockList.getUnit());
                        lwDocumentItem.setRemark(goodsStockList.getRemark());
                        lwDocumentItem.setQrcode(goodsStockList.getQrcode());

                        list.add(lwDocumentItem);
                    }
                    boolean b = lwDocumentItemService.saveBatch(list);
                    if (b) {
                        return Result.OK("全部添加成功");
                    } else {
                        return Result.error("C210(35):添加失败");
                    }
                } else {
                    return Result.error("C210(36):冻结物料详情不能为空");

                }
            } else {
                return Result.error("C210(37):主单添加失败");
            }
        } else {
            return Result.error("C210(38):单据信息不能为空");
        }
    }

}
