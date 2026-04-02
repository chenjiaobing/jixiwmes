package com.base.boot.basecloud.wms.inventory.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillWrapper;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.system.base.controller.BaseController;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.inventory.entity.BusiPandianCmpre;
import com.base.boot.basecloud.wms.inventory.entity.BusiTaskPandian;
import com.base.boot.basecloud.wms.inventory.entity.BusiTaskPandianHis;
import com.base.boot.basecloud.wms.inventory.entity.vo.BusiPandianCmpreVO;
import com.base.boot.basecloud.wms.inventory.service.IBusiPandianCmpreService;
import com.base.boot.basecloud.wms.inventory.service.IBusiTaskPandianHisService;
import com.base.boot.basecloud.wms.inventory.service.IBusiTaskPandianService;
import com.base.boot.basecloud.wms.inventory.vo.BusiPandianCmprePrintInfo;
import com.base.modules.wms.util.TemplateExcelUtils;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.entity.ContentType;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.joda.time.LocalDate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

import static com.base.common.constant.CommonConstant.*;
import static com.base.modules.wms.util.ZxingOrCodeUtils.testEncode;

/**
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date: 2022-04-19
 * @Version: V1.0
 */
@Api(tags = "综合盘点")
@RestController
@RequestMapping("/busi/busiPandianCmpre")
@Slf4j
public class BusiPandianCmpreController extends BaseController<BusiPandianCmpre, IBusiPandianCmpreService> {
    @Autowired
    private IBusiPandianCmpreService busiPandianCmpreService;
    @Autowired
    private IBusiTaskPandianService busiTaskPandianService;

    @Autowired
    private IBaseGoodsService baseGoodsService;

    @Autowired
    private IBusiTaskPandianHisService taskPandianHisService;

    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;

    @Value(value = "${base.path.upload}")
    private String uploadpath;

    /**
     * 分页列表查询
     *
     * @param busiPandianCmpre
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "综合盘点-分页列表查询")
    @ApiOperation(value = "综合盘点-分页列表查询", notes = "综合盘点-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(BusiPandianCmpre busiPandianCmpre,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiPandianCmpre> queryWrapper = QueryGenerator.initQueryWrapper(busiPandianCmpre, req.getParameterMap());
        Page<BusiPandianCmpre> page = new Page<BusiPandianCmpre>(pageNo, pageSize);
        IPage<BusiPandianCmpre> pageList = busiPandianCmpreService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 获取打印信息
     *
     * @param busiPandianCmpre
     * @param req
     * @return
     */
    @AutoLog(value = "综合盘点-获取打印信息")
    @ApiOperation(value = "综合盘点-获取打印信息", notes = "综合盘点-获取打印信息")
    @GetMapping(value = "/getPrintInfo")
    public Result<?> getPrintInfo(BusiPandianCmpre busiPandianCmpre, HttpServletRequest req) {
        List<BusiPandianCmprePrintInfo> printList = new ArrayList<>();
        Map<String, BaseGoods> goodsMap = new HashMap<>();
        /*        QueryWrapper<BusiPandianCmpre> queryWrapper = QueryGenerator.initQueryWrapper(busiPandianCmpre, req.getParameterMap());*/
        /*List<BusiPandianCmpre> list = busiPandianCmpreService.list(queryWrapper);*/
        List<BusiPandianCmpre> list = busiPandianCmpreService.lambdaQuery().eq(BusiPandianCmpre::getId, busiPandianCmpre.getId()).list();
        for (BusiPandianCmpre pd : list) {
            //规格型号
            BusiPandianCmprePrintInfo print = new BusiPandianCmprePrintInfo();
            BeanUtils.copyProperties(pd, print);
            BaseGoods goods = goodsMap.get(print.getMaterialCode());
            if (goods == null) {
                goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, print.getMaterialCode()).one();
                if (goods == null) {
                    goods = new BaseGoods();
                }
                goodsMap.put(print.getMaterialCode(), goods);
            }
            print.setSpecs(goods.getGroes());

            //盘点数量
            print.setCompleteNum(new BigDecimal("0"));
            BusiTaskPandian pandian = null;
            if (!"wwc".equals(print.getStatus())) {
                pandian = busiTaskPandianService.lambdaQuery().eq(BusiTaskPandian::getTaskNo, print.getTaskNo()).
                        eq(BusiTaskPandian::getStackNo, print.getStackNo()).eq(BusiTaskPandian::getMaterialCode, print.getMaterialCode()).one();
                if (pandian != null) {
                    print.setCompleteNum(pandian.getCompleteNum());
                }
            }

//            //抽盘数量
//            BusiTaskPandian choupan = busiTaskPandianService.lambdaQuery().eq(BusiTaskPandian::getTaskNo, print.getTaskNo()).eq(BusiTaskPandian::getStackNo, print.getStackNo()).one();
//            if (choupan != null) {
//                print.setTaskNum(choupan.getTaskNum());
//            }
            //差异数量
            BigDecimal stocknum = new BigDecimal(print.getStocknum());
            BigDecimal diffnum = null;
            if (pandian != null) {
                try {
                    diffnum = pandian.getCompleteNum().subtract(stocknum);
                } catch (Exception e) {

                }

            }
            print.setDiffNum(diffnum);

            printList.add(print);
        }
        return Result.OK(printList);
    }

    /**
     * 添加
     *
     * @param busiPandianCmpre
     * @return
     */
    @AutoLog(value = "综合盘点-添加")
    @ApiOperation(value = "综合盘点-添加", notes = "综合盘点-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody BusiPandianCmpre busiPandianCmpre) {
        busiPandianCmpreService.save(busiPandianCmpre);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param busiPandianCmpre
     * @return
     */
    @AutoLog(value = "综合盘点-编辑")
    @ApiOperation(value = "综合盘点-编辑", notes = "综合盘点-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody BusiPandianCmpre busiPandianCmpre) {
        busiPandianCmpreService.updateById(busiPandianCmpre);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "综合盘点-通过id删除")
    @ApiOperation(value = "综合盘点-通过id删除", notes = "综合盘点-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        BusiPandianCmpre busiPandianCmpre = busiPandianCmpreService.getById(id);
        if (busiPandianCmpre == null) {
            return Result.error("C098(01):综合盘点-通过id删除,[id:%s]未找到对应数据",id);
        }

        LambdaUpdateWrapper<BusiPandianCmpre> qwpandian = new LambdaUpdateWrapper<>();
        qwpandian.eq(BusiPandianCmpre::getTaskNo, busiPandianCmpre.getTaskNo());
        qwpandian.eq(BusiPandianCmpre::getStatus, TASK_DAYPLAN_STATUS_WWC);
        qwpandian.set(BusiPandianCmpre::getStatus, TASK_DAYPLAN_STATUS_YQX);
        busiPandianCmpreService.update(qwpandian);

        busiTaskPandianService.cancelPandian(busiPandianCmpre.getTaskNo(), TASK_STATUS_YQX);
        return Result.OK(busiPandianCmpre.getTaskNo() + "下未完成任务全部取消成功!");
    }

    /**
     * 日计划
     *
     * @return
     */
    @AutoLog(value = "日计划-统计")
    @ApiOperation(value = "日计划-统计", notes = "日计划-统计")
    @GetMapping(value = "/getStatusTotal")
    public Result<?> getStatusTotal() {
        Map<String, String> map = busiPandianCmpreService.getStatusTotal();
        if (map == null) {
            map = new HashMap<>();
            map.put(TASK_STATUS_WWC, "0");
            map.put(TASK_STATUS_YWC, "0");
            map.put(TASK_STATUS_YQX, "0");
        }
        return Result.OK(map);
    }

    /**
     * 自主盘点
     *
     * @param apiEntity
     * @return
     */
    @AutoLog(value = "综合盘点-自主盘点")
    @ApiOperation(value = "综合盘点-自主盘点", notes = "综合盘点-自主盘点")
    @PostMapping(value = "/checkActPanDian")
    public Result<?> checkActPanDian(@RequestBody List<ApiEntity> apiEntity) {
        log.info("综合盘点-自主盘点-checkActPanDian：" + JSON.toJSONString(apiEntity));
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (CollectionUtil.isEmpty(apiEntity)) {
            return Result.error("C098(02):自主盘点数据不能为空！");
        }
        String str = "";
        List<BusiTaskPandianHis> hisList = new ArrayList<>();
        for (ApiEntity entity : apiEntity) {
            LambdaQueryWrapper<BusiTaskPandianHis> wrapper = new LambdaQueryWrapper<>();
            if (StringUtil.isNotEmpty(entity.getQuery21())) {
                wrapper.eq(BusiTaskPandianHis::getWarehouseCode, entity.getQuery21());
            }
            wrapper.like(BusiTaskPandianHis::getCreateTime, LocalDate.now());
            if (StringUtil.isNotEmpty(entity.getQuery02())) {
                wrapper.eq(BusiTaskPandianHis::getOperUser, login.getUsername());
            }
            BusiTaskPandianHis busiTaskPandianHis = taskPandianHisService.getOne(wrapper, false);
            BusiTaskPandianHis pandian = new BusiTaskPandianHis();
            if (Objects.isNull(busiTaskPandianHis)) {
                String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, TASK_TYPE_ZIZHUPANDIAN);
                BusiTaskPandianHis pd = new BusiTaskPandianHis();
                pd.setTaskNo(taskNo);
                BeanUtils.copyProperties(pd, pandian);
            } else {
                BusiTaskPandianHis pd = new BusiTaskPandianHis();
                pd.setTaskNo(busiTaskPandianHis.getTaskNo());
                BeanUtils.copyProperties(pd, pandian);
            }
            pandian.setTaskType(TASK_TYPE_ZIZHUPANDIAN);
            pandian.setLineItemNo("");
            pandian.setLinkName("");
            pandian.setLinkType(TASK_TYPE_ZIZHUPANDIAN);
            pandian.setSourceType(entity.getQuery16());
            pandian.setSourceStorage(entity.getQuery06());
            pandian.setTarType(entity.getQuery16());
            pandian.setTarStorage(entity.getQuery25());
            pandian.setTaskNum(new BigDecimal(entity.getQuery05()));
            pandian.setCompleteNum(new BigDecimal(entity.getQuery26()));
            pandian.setTaskUnit(entity.getQuery13());
            pandian.setWorkClass(WmsUtil.getBc(new Date()));
            try {
                pandian.setReqUser(login.getWorkNo());
                pandian.setOperUser(login.getUsername());
            } catch (Exception e) {
                e.printStackTrace();
            }
            pandian.setReqTime(new Date());
            pandian.setOperTime(new Date());
            pandian.setStandardHour(new BigDecimal("0"));
            pandian.setLimitHour(new BigDecimal("0"));
            pandian.setPriority("0");
            pandian.setApproUser("");
            pandian.setApproTime(new Date());
            pandian.setDealStatus("");
            pandian.setProduceBatchNo(entity.getQuery19());
            pandian.setImBatchNo(entity.getQuery02());
            pandian.setFileId("");
            pandian.setRemark("");
            pandian.setTaskStatus(TASK_STATUS_YWC);
            pandian.setLinkLineItemNo("");
            pandian.setStackNo(entity.getQuery01());
            pandian.setIsYueku("");
            pandian.setMaterialCode(entity.getQuery08());
            pandian.setMaterialName(entity.getQuery07());
            pandian.setSupplierCode(entity.getQuery14());
            pandian.setSupplierName(entity.getQuery15());
            pandian.setConfirmNum(new BigDecimal("0"));
            pandian.setWarehouseCode(entity.getQuery21());
            pandian.setUseType(entity.getQuery12());
            BigDecimal query05 = new BigDecimal(entity.getQuery05());
            BigDecimal query26 = new BigDecimal(entity.getQuery26());

            if (query05.compareTo(query26) != 0) {
                pandian.setIsUnnormal(1);
//            str = "库存数量：" +query05+ "与盘点数量：" +query26+ "不一致;";
                str = str + "数量不一致;";
            } else {
                pandian.setIsUnnormal(0);
            }
            if (!entity.getQuery06().equalsIgnoreCase(entity.getQuery25())) {
                pandian.setIsUnnormal(1);
                str = str + "库存仓位：" +entity.getQuery06() + "与盘点仓位："+ entity.getQuery25() + "不一致;";
            } else {
                pandian.setIsUnnormal(0);
            }
            pandian.setRemark(str);
            hisList.add(pandian);
        }
        // 生成盘点历史任务
        boolean saveBatch = taskPandianHisService.saveBatch(hisList);
        log.info("自主盘点添加结果："+saveBatch);
        if(StringUtil.isNotEmpty(str)){
            return Result.error(str);
        }else {
            return Result.OK();
        }
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "综合盘点-批量删除")
    @ApiOperation(value = "综合盘点-批量删除", notes = "综合盘点-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.busiPandianCmpreService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "综合盘点-通过id查询")
    @ApiOperation(value = "综合盘点-通过id查询", notes = "综合盘点-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        BusiPandianCmpre busiPandianCmpre = busiPandianCmpreService.getById(id);
        if (busiPandianCmpre == null) {
            return Result.error("C098(03):综合盘点-通过id查询,[id:%s]未找到对应数据",id);
        }
        return Result.OK(busiPandianCmpre);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param busiPandianCmpre
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, BusiPandianCmpre busiPandianCmpre) {
        return super.exportXls(request, busiPandianCmpre, BusiPandianCmpre.class, "综合盘点");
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
        return super.importExcel(request, response, BusiPandianCmpre.class);
    }


    /**
     * 打印导出excel
     *
     * @param req
     * @param response
     * @param busiPandianCmpre
     */
    @RequestMapping(value = "/exportPrintXls")
    public void exportPrintXls(HttpServletRequest req, HttpServletResponse response, BusiPandianCmpre busiPandianCmpre) throws Exception {
        List<BusiPandianCmpreVO> printList = new ArrayList<>();
        Map<String, BaseGoods> goodsMap = new HashMap<>();
        QueryWrapper<BusiPandianCmpre> queryWrapper = QueryGenerator.initQueryWrapper(busiPandianCmpre, req.getParameterMap());
        List<BusiPandianCmpre> list = busiPandianCmpreService.list(queryWrapper);
        System.out.println(JSON.toJSONString(list));
//        for (BusiPandianCmpre pd : list) {
        for (int i = 0; i < list.size(); i++) {
            //规格型号
//            BusiPandianCmprePrintInfo print = new BusiPandianCmprePrintInfo();
            BusiPandianCmpreVO print = new BusiPandianCmpreVO();
            BusiPandianCmpre pd = list.get(i);
            BeanUtils.copyProperties(pd, print);

            print.setSerialNumber(i + 1);
            BaseGoods goods = goodsMap.get(print.getMaterialCode());
            if (goods == null) {
                goods = baseGoodsService.lambdaQuery().eq(BaseGoods::getMaterialCode, print.getMaterialCode()).one();
                if (goods == null) {
                    goods = new BaseGoods();
                }
                goodsMap.put(print.getMaterialCode(), goods);
            }
            print.setSpecs(goods.getGroes());

            //盘点数量
            print.setCompleteNum(new BigDecimal("0"));
            BusiTaskPandian pandian = null;
            if (!"wwc".equals(print.getStatus())) {
                pandian = busiTaskPandianService.lambdaQuery().eq(BusiTaskPandian::getTaskNo, print.getTaskNo()).
                        eq(BusiTaskPandian::getStackNo, print.getStackNo()).eq(BusiTaskPandian::getMaterialCode, print.getMaterialCode()).one();
                if (pandian != null) {
                    print.setCompleteNum(pandian.getCompleteNum());
                }
            }

//            //抽盘数量
//            BusiTaskPandian choupan = busiTaskPandianService.lambdaQuery().eq(BusiTaskPandian::getTaskNo, print.getTaskNo()).eq(BusiTaskPandian::getStackNo, print.getStackNo()).one();
//            if (choupan != null) {
//                print.setTaskNum(choupan.getTaskNum());
//            }
            //差异数量
            BigDecimal stocknum = new BigDecimal(print.getStocknum());
            BigDecimal diffnum = null;
            if (pandian != null) {
                try {
                    diffnum = pandian.getCompleteNum().subtract(stocknum);
                } catch (Exception e) {

                }

            }
            print.setDiffNum(diffnum);

            printList.add(print);
        }
        //生成二维码 注意参数不支持中文
        //生成二维码根目录
        String imgPath = uploadpath;
        //二维码文件名
        String imgPathName = busiPandianCmpre.getTaskNo() + UUID.randomUUID() + "qrcode.png";
        testEncode(busiPandianCmpre.getTaskNo(), imgPath, imgPathName, true);

        String templateFile = null;
        InputStream is = null;

        MultipartFile mulFileByPath = getMulFileByPath(imgPath + imgPathName);

        // 取出模板
        try {
            //最终文件
            String resultFile = uploadpath + busiPandianCmpre.getTaskNo() + "-" + UUID.randomUUID() + ".xls";
            //模板 xls
            templateFile = uploadpath + "\\综合盘点Excel.xls";
            is = ResourceUtil.getStream("classpath:templates/综合盘点Excel.xls");

            //MultipartFile 文件对象；TemplateExcelUtils.imageCells()里面有图片的一些参数，可以根据自己需要调整图片的起始位置，边框等
            WriteCellData<Void> voidWriteCellData = TemplateExcelUtils.imageCells(mulFileByPath.getBytes());

            Map<String, Object> map = new HashMap<>();
            map.put("taskNo", busiPandianCmpre.getTaskNo());
            // 这个 img 就是你在模板中文件图片所在位置的占位符  ，需要提前在模板中定义好 => {img}
            map.put("img", voidWriteCellData);
            ExcelWriter excelWriter = EasyExcel.write(TemplateExcelUtils.getOutputStream(resultFile, response)).withTemplate(templateFile).excelType(ExcelTypeEnum.XLS).build();
//            ExcelWriter excelWriter = EasyExcel.write(TemplateExcelUtils.getOutputStream(resultFile, response)).withTemplate(templateFile).build();
//            ExcelWriter excelWriter = EasyExcel.write(resultFile).withTemplate(templateFile).build();

            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            // 这个传进去的 map 就是非表格数据
            excelWriter.fill(map, writeSheet);
            // 这个 data 是官方约定就这么写， 传进去的 list 就是要遍历的表格数据
            excelWriter.fill(new FillWrapper("infos", printList), writeSheet);
            excelWriter.finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static MultipartFile getMulFileByPath(String picPath) throws IOException {
        File file = new File(picPath);
        FileInputStream inputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                ContentType.APPLICATION_OCTET_STREAM.toString(), inputStream);
        return multipartFile;
    }
}
