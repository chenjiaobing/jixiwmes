package com.base.modules.wms.busi.pdaapi;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.app.entity.WmsAppFunction;
import com.base.modules.app.service.IWmsAppFunctionService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsStockUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: PDA任务查询api
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="PDA任务查询api")
@RestController
@RequestMapping("/base/pdaGapi")
@Slf4j
public class ApiGetControler {

    @Autowired
    private IWmsPdaService wmsPdaService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseSupBinService supBinService;
    @Autowired
    private IBusiResourcePlanService resourcePlanService;

    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBaseGoodsSupplyService goodsSupplyService;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBaseSupplyService supplyService;

    @Autowired
    private IBusiCarSeqService carSeqService;
    @Autowired
    private IBaseSupBinItemService supBinItemService;
    @Autowired
    private IBusiTaskPandianHisService busiTaskPandianHisService;
    @Autowired
    private IBusiTaskPandianService busiTaskPandianService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsStockUtil wmsStockUtil;
    @Autowired
    private IWmsAppFunctionService wmsAppFunctionService;
    @Autowired
    private ISysDictService sysDictService;
    @AutoLog(value = "PDA任务查询接口")
    @ApiOperation(value="PDA任务查询接口", notes="PDA任务查询接口")
    @GetMapping(value = "/getList")
    public Result<?> getlist(@RequestParam(name="listType", required = true) String listType,
                             @RequestParam(name="query02", required = false) String query02,
                             @RequestParam(name="query03", required = false) String query03,
                             @RequestParam(name="query04", required = false) String query04,
                             @RequestParam(name="query05", required = false) String query05,
                             @RequestParam(name="query06", required = false) String query06,
                             @RequestParam(name="query07", required = false) String query07,
                             @RequestParam(name="query08", required = false) String query08,
                             @RequestParam(name="query09", required = false) String query09,
                             @RequestParam(name="query10", required = false) String query10,
                             @RequestParam(name="pageNo", required = false, defaultValue="1") Integer pageNo,
                             @RequestParam(name="pageSize", required = false, defaultValue="100") Integer pageSize,
                             HttpServletRequest req) {

        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        String orgCode = "";
        if(loginUser!=null){
            orgCode = loginUser.getOrgCode();
        }
        // TODO: 2022/11/14 权限待添加
        Page<ApiResultEntity> page = new Page<>(pageNo, pageSize);
        HashMap<String,String> querymap = new HashMap<>();
        querymap.put("query01",loginUser.getWorkNo());
        querymap.put("query02",query02);
        querymap.put("query03",query03);
        querymap.put("query04",query04);
        querymap.put("query05",query05);
        querymap.put("query06",query06);
        querymap.put("query07",query07);
        querymap.put("query08",query08);
        querymap.put("query09",query09);
        querymap.put("query10",query10);
        if(StringUtils.isBlank(listType)){
            return Result.error("C233(01):未找到对应任务类型");
        }
        return Result.OK(wmsPdaService.queryListType01(page, querymap,listType,pageSize));
    }


    @AutoLog(value = "PDA盘点任务查询接口")
    @ApiOperation(value="PDA盘点任务查询接口", notes="PDA盘点任务查询接口")
    @GetMapping(value = "/getpdList")
    public Result<?> getpdlist(
            @RequestParam(name="query02", required = false) String query02,
            @RequestParam(name="query03", required = false) String query03,
            @RequestParam(name="query04", required = false) String query04,
            @RequestParam(name="query05", required = false) String query05,
            @RequestParam(name="query06", required = false) String query06,
            @RequestParam(name="query07", required = false) String query07,
            @RequestParam(name="query08", required = false) String query08,
            @RequestParam(name="query09", required = false) String query09,
            @RequestParam(name="query09", required = false) String query10,
            @RequestParam(name="pageNo", required = false, defaultValue="1") Integer pageNo,
            @RequestParam(name="pageSize", required = false, defaultValue="100") Integer pageSize,
            HttpServletRequest req) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<BusiTaskPandian> page = new Page<>(pageNo, pageSize);
        HashMap<String,String> querymap = new HashMap<>();
        querymap.put("query01",loginUser.getWorkNo());
        querymap.put("query02",query02);
        querymap.put("query03",query03);
        querymap.put("query04",query04);
        querymap.put("query05",query05);
        querymap.put("query06",query06);
        querymap.put("query07",query07);
        querymap.put("query08",query08);
        querymap.put("query09",query09);
        querymap.put("query10",query10);


        LambdaQueryWrapper<BusiTaskPandian> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.and(q -> {
            q.eq(BusiTaskPandian::getStackNo,query02).
                    or().eq(BusiTaskPandian::getSourceStorage,query02).
                    or().eq(BusiTaskPandian::getTaskNo,query02).
                    or().eq(BusiTaskPandian::getStackNo,query03).
                    or().eq(BusiTaskPandian::getSourceStorage,query03).
                    or().eq(BusiTaskPandian::getTaskNo,query03).
                    or().eq(BusiTaskPandian::getStackNo,query04).
                    or().eq(BusiTaskPandian::getSourceStorage,query04).
                    or().eq(BusiTaskPandian::getTaskNo,query04);
        }) .eq(BusiTaskPandian::getTaskStatus,"0");
        return Result.OK(busiTaskPandianService.page(page,lambdaQueryWrapper).getRecords());
    }


    @AutoLog(value = "PDA任务统计接口")
    @ApiOperation(value="PDA任务统计接口", notes="PDA任务统计接口")
    @GetMapping(value = "/getCensus")
    public Result<?> getCensus(@RequestParam("listType") String listType,
                               HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userNo = loginUser.getWorkNo();
        HashMap<String,String> querymap = new HashMap<>();
        querymap.put("query01",userNo);
        querymap.put("query02",listType);

        return Result.OK(wmsPdaService.queryCensusType01(querymap));
    }

    @AutoLog(value = "PDA获取本次收货的类型")
    @ApiOperation(value="PDA获取本次收货的类型", notes="PDA获取本次收货的类型")
    @GetMapping(value = "/getImType")
    public Result<?> getImType(@RequestParam("taskNo") String taskNo,
                               @RequestParam("queryType") String queryType,
                               HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userNo = loginUser.getWorkNo();

        return Result.OK(wmsPdaService.getImType(taskNo,queryType));
    }

    @AutoLog(value = "PDA查询传入目的地是否需要打印")
    @ApiOperation(value="PDA查询传入目的地是否需要打印", notes="PDA查询传入目的地是否需要打印")
    @GetMapping(value = "/getIsPrint")
    public Result<?> getIsPrint(@RequestParam("whNo") String whNo,
                                @RequestParam("binNo") String binNo,
                                @RequestParam("goodsNo") String goodsNo,
                                @RequestParam("suplyCode") String suplyCode,
                                HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        String barCode = "0";
        if (bin != null) {
            BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(whNo, goodsNo, suplyCode, bin.getGoodsStorTypeNo());
            if (trans != null) {
                barCode = StringUtils.isNotBlank(trans.getBarCode()) ? trans.getBarCode() : "0";
            }
        }
        return Result.OK(barCode);
    }


    @AutoLog(value = "PDA获取本次收货数量")
    @ApiOperation(value="PDA获取本次收货数量", notes="PDA获取本次收货数量")
    @GetMapping(value = "/getStackImg")
    public Result<?> getStackImg(@RequestParam("taskNo") String taskNo,
                                 HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userNo = loginUser.getWorkNo();

        return Result.OK(wmsPdaService.getStackImg(taskNo));
    }
    @AutoLog(value = "PDA获取本次收货数量")
    @ApiOperation(value="PDA获取本次收货数量", notes="PDA获取本次收货数量")
    @GetMapping(value = "/getFbNumByTaskNo")
    public Result<?> getFbNumByTaskNo(@RequestParam("taskNo") String taskNo,
                                      HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userNo = loginUser.getWorkNo();

        return Result.OK(wmsPdaService.getFbNumByTaskNo(taskNo,null));
    }
    @AutoLog(value = "PDA根据托盘码查询任务信息")
    @ApiOperation(value="PDA根据托盘码查询任务信息", notes="PDA根据托盘码查询任务信息")
    @GetMapping(value = "/getTaskImByStackNo")
    public Result<?> getTaskImByStackNo(@RequestParam("stackNo") String stackNo,
                                        @RequestParam("linkNo") String linkNo,
                                        @RequestParam("taskType") String taskType,
                                        HttpServletRequest req) throws Exception {

        return wmsPdaService.getTaskImByStackNo(linkNo,stackNo,taskType);
    }
    @AutoLog(value = "PDA检查盛具是否存在是否被使用")
    @ApiOperation(value="PDA检查盛具是否存在是否被使用", notes="PDA检查盛具是否存在是否被使用")
    @GetMapping(value = "/checkByStackNo")
    public Result<?> checkByStackNo(@RequestParam("stackNo") String stackNo,
                                    HttpServletRequest req) throws Exception {

        return Result.OK(wmsPdaService.checkByStackNo(stackNo));
    }
    @AutoLog(value = "PDA根据托盘码查询库存是否存在")
    @ApiOperation(value="PDA根据托盘码查询库存是否存在", notes="PDA根据托盘码查询库存是否存在")
    @GetMapping(value = "/checkStockByStackNo")
    public Result<?> checkStockByStackNo(@RequestParam("stackNo") String stackNo,
                                         HttpServletRequest req) throws Exception {
        BaseContainerType containerType = containerTypeService.getByStackNo(stackNo);
        Assert.notNull(containerType,"盛具不存在");
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,containerType.getContainerNo());
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        BusiStockWv one = stockWvService.getOne(qwStockWv, false);
        Assert.notNull(one,"未找到库存");
        return Result.OK();
    }

    @AutoLog(value = "PDA检查盛具是否存在")
    @ApiOperation(value="PDA检查盛具是否存在", notes="PDA检查盛具是否存在")
    @GetMapping(value = "/checkByBinNo")
    public Result<?> checkByBinNo(@RequestParam("binNo") String binNo,
                                  HttpServletRequest req) throws Exception {
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        if (bin == null) {
            return Result.error("C233(02):仓位不存在");
        }
        return Result.OK(bin.getBinNo());
    }

    @AutoLog(value = "PDA发料任务检查托盘是否存在不存在就保存")
    @ApiOperation(value="PDA发料任务检查托盘是否存在不存在就保存", notes="PDA发料任务检查托盘是否存在不存在就保存")
    @GetMapping(value = "/checkByStackNoOrSave")
    public Result<?> checkByStackNoOrSave(@RequestParam("stackNo") String stackNo,
                                          @RequestParam(name = "imNo",required = false) String imNo,
                                          HttpServletRequest req) throws Exception {
        if (StringUtils.isNotBlank(imNo)) {
            BusiIm im = imService.getByImNo(imNo);
            if (wmsStockUtil.isExist(stackNo,im.getWhNo())){
                return Result.error("C233(03):请勿重复使用托盘！");
            }
        }else{
            if (wmsStockUtil.isExist(stackNo,null)){
                return Result.error("C233(04):请使用空托盘！");
            }
        }
        return wmsPdaService.checkByStackNoOrSave(stackNo,imNo,null);
    }
    @AutoLog(value = "PDA检查托盘是否重复使用")
    @ApiOperation(value="PDA检查托盘是否重复使用", notes="PDA检查托盘是否重复使用")
    @GetMapping(value = "/checkByStackNoRepetition")
    public Result<?> checkByStackNoRepetition(@RequestParam("stackNo") String stackNo,
                                              @RequestParam(value = "imSite",required = false) String imSite,
                                              @RequestParam(value = "produceBatchNo", required = false) String produceBatchNo,
                                              HttpServletRequest req) throws Exception {
        if (StringUtils.isNotBlank(imSite)) {
            BaseBin bin = binService.getByBinNoOrRfid(imSite);
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
            if (bin != null) {
                qwStockWv.eq(BusiStockWv::getStorageCode,bin.getBinNo());
            }
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            int count = stockWvService.count(qwStockWv);
            if (count > 0) {
                throw new JeecgBootException("C233(05):请勿重复使用托盘");
            }
        }else if (StringUtils.isNotBlank(produceBatchNo)){
            LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
            qwStockWv1.eq(BusiStockWv::getStackNo,stackNo);
            qwStockWv1.ne(BusiStockWv::getProduceBatchNo,produceBatchNo);
            qwStockWv1.gt(BusiStockWv::getStockNum,0);
            int count1 = stockWvService.count(qwStockWv1);
            if (count1 > 1){
                throw new JeecgBootException("C233(06):不同批次请更换托盘");
            }
        }

        return Result.OK();
    }


    @AutoLog(value = "PDA检查物料的近效期")
    @ApiOperation(value="PDA检查物料的近效期", notes="PDA检查物料的近效期")
    @GetMapping(value = "/checkByGoodsNearDay")
    public Result<?> checkByGoodsNearDay(@RequestParam("stackNo") String stackNo,
                                         @RequestParam(value = "imSite",required = false) String imSite,
                                         @RequestParam(value = "produceBatchNo", required = false) String produceBatchNo,
                                         HttpServletRequest req) throws Exception {
        if (StringUtils.isNotBlank(imSite)) {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
            qwStockWv.ne(BusiStockWv::getStorageCode,imSite);
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            int count = stockWvService.count(qwStockWv);
            if (count > 0) {
                throw new JeecgBootException("C233(07):请勿重复使用托盘");
            }
        }else if (StringUtils.isNotBlank(produceBatchNo)){
            LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
            qwStockWv1.eq(BusiStockWv::getStackNo,stackNo);
            qwStockWv1.ne(BusiStockWv::getProduceBatchNo,produceBatchNo);
            qwStockWv1.gt(BusiStockWv::getStockNum,0);
            int count1 = stockWvService.count(qwStockWv1);
            if (count1 > 1){
                throw new JeecgBootException("C233(08):不同批次请更换托盘");
            }
        }

        return Result.OK();
    }


    @AutoLog(value = "PDA任务检查托盘是否正确对比任务托盘")
    @ApiOperation(value="PDA任务检查托盘是否正确对比任务托盘", notes="PDA任务检查托盘是否正确对比任务托盘")
    @GetMapping(value = "/checkByStackNoAndTask")
    public Result<?> checkByStackNo(@RequestParam("stackNo") String stackNo,
                                    @RequestParam("taskNo") String taskNo,
                                    HttpServletRequest req) throws Exception {

        BusiTaskIm taskIm = busiTaskImService.getByTaskNo(taskNo);
        BaseContainerType containerType = containerTypeService.getByStackNo(stackNo);

        if (containerType == null) {
            wmsPdaService.checkByStackNoOrSave(stackNo,null,null);
            containerType = containerTypeService.getByStackNo(stackNo);

            Assert.notNull(containerType,"盛具编码错误！");
        }

        Assert.notNull(taskIm,"！");

        BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;

        if (completeNum.compareTo(BigDecimal.ZERO) > 0){
            return Result.error("C233(09):当前任务已拣货");
        }

        if ((taskIm.getStackNo().equalsIgnoreCase(containerType.getContainerNo()) || taskIm.getStackNo().equalsIgnoreCase(containerType.getRfid()))){
            return Result.OK(true);
        }

        return Result.OK(false);
    }

    @AutoLog(value = "PDA获取储位")
    @ApiOperation(value="PDA获取储位", notes="PDA获取储位")
    @GetMapping(value = "/checkByTarbinNo")
    public Result<?> checkByTarbinNo(@RequestParam("binNo") String binNo,
                                     @RequestParam("taskNo") String taskNo,
                                     HttpServletRequest req) throws Exception {

        return wmsPdaService.checkByTarbinNo(binNo,taskNo);
    }

    @AutoLog(value = "PDA根据任务单号查询单据信息")
    @ApiOperation(value="PDA根据任务单号查询单据信息", notes="PDA根据任务单号查询单据信息")
    @GetMapping(value = "/getBuSiImByTaskNo")
    public Result<?> getBuSiImByTaskNo(@RequestParam("taskNo") String taskNo,
                                       HttpServletRequest req) throws Exception {
        QueryWrapper<BusiTaskIm> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_No",taskNo);
        BusiTaskIm one = busiTaskImService.getOne(queryWrapper);
        QueryWrapper<BusiImInfo> busiImInfoQueryWrapper = new QueryWrapper<>();
        busiImInfoQueryWrapper.eq("im_No",one.getLinkNo());
        busiImInfoQueryWrapper.eq("line_Item_No",one.getLinkLineItemNo());
        BusiImInfo busiImInfo = busiImInfoService.getOne(busiImInfoQueryWrapper);
        return Result.OK(busiImInfo);
    }

    @AutoLog(value = "PDA根据任务单号查询供应商仓位是否超出")
    @ApiOperation(value="PDA根据任务单号查询供应商仓位是否超出", notes="PDA根据任务单号查询供应商仓位是否超出")
    @GetMapping(value = "/getBinIsFull")
    public Result<?> getBinIsFull(@RequestParam("imNo") String imNo,
                                  HttpServletRequest req) throws Exception {
        QueryWrapper<BusiIm> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("im_no",imNo);
        BusiIm im = imService.getOne(queryWrapper);
        String suplyCode = im.getSuplyCode();
        Integer binFullNum = stockService.getBinIsFull(im.getWhNo(),suplyCode);
        if (binFullNum == 0){
            return Result.OK();
        }
        LambdaQueryWrapper<BaseSupBin> qwSup = new LambdaQueryWrapper<>();
        qwSup.eq(BaseSupBin::getSupplyNo,suplyCode);
        BaseSupBin supBin = supBinService.getOne(qwSup, false);
        BigDecimal binSum = supBin.getBinSum();
        if (binFullNum < binSum.intValue()){
            return Result.OK();
        }

        return Result.error("C233(10):该供应商仓位已满");
    }


    @AutoLog(value = "PDA根据任务单号查询供应商仓位是否超出")
    @ApiOperation(value="PDA根据任务单号查询供应商仓位是否超出", notes="PDA根据任务单号查询供应商仓位是否超出")
    @GetMapping(value = "/getBinIsFull1")
    public Result<?> getBinIsFull1(@RequestParam("taskNo") String taskNo,
                                   HttpServletRequest req) throws Exception {

        BusiIm im = imService.getByImNo(taskNo);
        String suplyCode = im.getSuplyCode();

        // 查询已完成收货任务统计数量加到已占仓位上
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getLinkNo,im.getImNo());
        qwTask.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_PEISONG);
        int count = busiTaskImService.count(qwTask);

        // 供应商已用库位
        int supBinFullNum = stockService.getBinIsFull(im.getWhNo(),suplyCode) + count;

        LambdaQueryWrapper<BaseSupBinItem> qwGys = new LambdaQueryWrapper<>();
        qwGys.eq(BaseSupBinItem::getSupplyNo,suplyCode);
        int binSum = supBinItemService.count(qwGys);

        List<BaseSupBinItem> supBinItems = new ArrayList<>();
        if (supBinFullNum < binSum){
            if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ){
                supBinItems = supBinItemService.selectBinBySuplyCode(im.getWhNo(),suplyCode,null);
            }else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                supBinItems = supBinItemService.selectBinBySuplyCode2(im.getWhNo(),suplyCode,null);
            }

            // 查询供应商签约库位是否被占
            List<String> bins = supBinItems.stream().map(BaseSupBinItem::getBinNo).collect(Collectors.toList());

            for (String bin : bins) {
                return Result.OK();
            }
        }
        LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
        qwSup.eq(BaseSupply::getSupplyNo,suplyCode);
        qwSup.eq(BaseSupply::getNowType,"supply");
        BaseSupply supply = supplyService.getOne(qwSup, false);
        String zjcNo = supply.getZjcNo();

        // 主机厂已占库位
        int binFullNum = stockService.getZjcBinIsFull(zjcNo) + count;

        LambdaQueryWrapper<BaseSupBinItem> qwZjc1 = new LambdaQueryWrapper<>();
        qwZjc1.eq(BaseSupBinItem::getSupplyNo,zjcNo);

        // 主机厂签约库位
        int zjcBinSum = supBinItemService.count(qwZjc1);
        if (binFullNum < zjcBinSum){
            return Result.OK();
        }

        return Result.error("C233(11):该供应商仓位已满");
    }
    @AutoLog(value = "PDA根据关联单号查询翻包盛具计划")
    @ApiOperation(value="PDA根据关联单号查询翻包盛具计划", notes="PDA根据关联单号查询翻包盛具计划")
    @GetMapping(value = "/getFanbaoResPlan")
    public Result<?> getFanbaoResPlan(@RequestParam("linkNo") String linkNo,
                                      @RequestParam("linkType") String linkType,
                                      HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<BusiResourcePlan> resourcePlans = resourcePlanService.getPlanByLinkNo(linkNo,loginUser.getWorkNo(),null,null);
        for (BusiResourcePlan busiResourcePlan : resourcePlans) {
            String resourceType = busiResourcePlan.getResourceType();
            LambdaQueryWrapper<BusiResourseUse> qwResUse = new LambdaQueryWrapper<>();
            qwResUse.eq(BusiResourseUse::getLinkNo,linkNo);
            qwResUse.isNull(BusiResourseUse::getLinkLineItemNo);
            qwResUse.eq(BusiResourseUse::getAttr1,loginUser.getWorkNo());
            qwResUse.eq(BusiResourseUse::getResourceType,resourceType);
            Integer count = resourseUseService.count(qwResUse);
            BigDecimal planNum = busiResourcePlan.getPlanNum();
            BigDecimal subtract = planNum.subtract(new BigDecimal(count));
            busiResourcePlan.setPlanNum(subtract);

            LambdaQueryWrapper<BaseContainerType> qwCon = new LambdaQueryWrapper<>();
            qwCon.eq(BaseContainerType::getContainerType,resourceType);
            qwCon.eq(BaseContainerType::getIsActive,"1");
            qwCon.and( q -> {
                q.eq(BaseContainerType::getIsUse,"0").or().isNull(BaseContainerType::getIsUse);
            });
            int count1 = containerTypeService.count(qwCon);
            busiResourcePlan.setAttr3(count1+"");
        }
        return Result.OK(resourcePlans);
    }

    @AutoLog(value = "PDA根据任务id查询是否允许组托")
    @ApiOperation(value="PDA根据任务id查询是否允许组托", notes="PDA根据任务id查询是否允许组托")
    @GetMapping(value = "/checkIsKyzt")
    public Result<?> checkIsKyzt(@RequestParam("taskNo") String taskNo,
                                 @RequestParam("stackNo") String stackNo,
                                 HttpServletRequest req) throws Exception {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiTaskIm taskIm = busiTaskImService.getByTaskNo(taskNo);

        BaseGoods goodsNo = goodsService.getByGoodsNo(taskIm.getGoodsNo());
        String hcType = StringUtils.isBlank(goodsNo.getHcType()) ? "" : goodsNo.getHcType();
        List<String> list = Arrays.asList(hcType.split(","));

        LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
        qwStockWv1.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv1.in(BusiStockWv::getGoodsNo,list);
        qwStockWv1.gt(BusiStockWv::getStockNum,0);
        int count2 = stockWvService.count(qwStockWv1);
        if (count2 > 0){
            return Result.error("C233(12):互斥物料不能组托");
        }

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.eq(BusiStockWv::getGoodsNo,taskIm.getGoodsNo());
        qwStockWv.ne(BusiStockWv::getProduceBatchNo,taskIm.getProduceBatchNo());
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        int count1 = stockWvService.count(qwStockWv);
        if (count1 > 0){
            return Result.error("C233(13):不同批次不能组托");
        }

        BusiOm om = omService.getByOmNo(taskIm.getLinkNo());

        // 查询一下是否属于spsck是的话就检查目标仓位是否属于同一通道不同通道不能组托
        if (BUSI_DEFAULT_STATUS_1.equals(sysDictService.queryDictTextByKey("DICT_ACTIVE","activeZt")) || CommonConstant.PLAN_TYPE_SPSCK.equals(om.getOmType())) {
            String binNo = taskIm.getTarStorage();
            BaseBin bin = binService.getByBinNoOrRfid(binNo);
            if (bin != null) {
                String binGroup = StringUtils.isNotBlank(bin.getBinGroup()) ? bin.getBinGroup() : "";
                int count3 = busiTaskImService.checkBinGroup(taskIm.getLinkNo(),stackNo,binGroup);
                if (count3 > 0){
                    return Result.error("C233(14):仓位组不同不能组托");
                }
            }
        }

        return Result.OK();
    }


    @AutoLog(value = "PDA根据任务id更新任务开始时间")
    @ApiOperation(value="PDA根据任务id更新任务开始时间", notes="PDA根据任务id更新任务开始时间")
    @GetMapping(value = "/updateReqTime")
    public Result<?> updateReqTime(@RequestParam("taskNo") String taskNo,
                                   HttpServletRequest req) throws Exception {
        LambdaUpdateWrapper<BusiTaskIm> upTask = new LambdaUpdateWrapper<>();
        upTask.eq(BusiTaskIm::getTaskNo,taskNo);
        upTask.set(BusiTaskIm::getReqTime,new Date());
        busiTaskImService.update(upTask);
        return Result.OK();
    }


    @AutoLog(value = "PDA根据任务id查询是否检验完成")
    @ApiOperation(value="PDA根据任务id查询是否检验完成", notes="PDA根据任务id查询是否检验完成")
    @GetMapping(value = "/checkIsjywc")
    public Result<?> checkIsjywc(@RequestParam("taskNo") String taskNo,
                                 @RequestParam("stackNo") String stackNo,
                                 HttpServletRequest req) throws Exception {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiTaskIm taskIm = busiTaskImService.getByTaskNo(taskNo);

        String isYueku = taskIm.getIsYueku();
        String priority = taskIm.getPriority();
        if (BUSI_STATUS_ONE.equals(isYueku) && !BUSI_STATUS_ZERO.equals(priority) && !BASE_STORETYPE_400.equals(taskIm.getTarType()) && !BASE_STORETYPE_410.equals(taskIm.getTarType())){
            // 查询一下当前托盘收货编号是否有检验任务有的话就请等待检验完成
            LambdaQueryWrapper<BusiTaskIm> qwTask1 = new LambdaQueryWrapper<>();
            qwTask1.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
            qwTask1.eq(BusiTaskIm::getStackNo,stackNo);
            qwTask1.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_JIANYAN);
            qwTask1.eq(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
            int count1 = busiTaskImService.count(qwTask1);

            if (count1 > 0) {
                return Result.error("C233(15):请等待检验完成！");
            }
        }

        // 同时更新一下当前任务的操作人
        LambdaUpdateWrapper<BusiTaskIm> upTaskIm = new LambdaUpdateWrapper<>();
        upTaskIm.eq(BusiTaskIm::getTaskNo,taskNo);
        upTaskIm.set(BusiTaskIm::getOperUser,login.getWorkNo());
        busiTaskImService.update(upTaskIm);

        return Result.OK();
    }

    @AutoLog(value = "PDA根据任务id查询托盘是否存在并更新移库任务")
    @ApiOperation(value="PDA根据任务id查询托盘是否存在并更新移库任务", notes="PDA根据任务id查询托盘是否存在并更新移库任务")
    @GetMapping(value = "/checkStoreIsExist")
    public Result<?> checkStoreIsExist(@RequestParam("taskId") String taskId,
                                       @RequestParam("stackNo") String stackNo,
                                       HttpServletRequest req) throws Exception {
        BusiTaskYiku yiku = taskYikuService.getById(taskId);
        String goodsNo = yiku.getGoodsNo();
        String sourceStorage = yiku.getSourceStorage();
        BigDecimal taskNum = yiku.getTaskNum();
        BigDecimal completeNum = yiku.getCompleteNum();
        if (completeNum.compareTo(BigDecimal.ZERO) > 0){
            throw new JeecgBootException("C233(16):当前移库已收取");
        }

        List<BusiStock> stores = stockService.getStockByBinNoAndStackNo(null, stackNo, goodsNo);

        if (stores == null || stores.size() == 0) {
            return Result.error("C233(17):未找到对应库存");
        }

        BusiStock stock = stores.get(0);
        if (yiku.getAttr1() != null && yiku.getAttr1().length() > 0) {
            Optional<BusiStock> first = stores.stream().filter(item -> item.getStorageType().equals(yiku.getAttr1())).findFirst();
            if (!first.isPresent()){
                return Result.error("C233(18):未找到对应库存");
            }else{
                stock = first.get();
            }
        }

        yiku.setAttr4(stock.getUniqueNo());
        yiku.setStackNo(stackNo);
        yiku.setSuplyCode(stock.getSuplyCode());
        yiku.setSuplyName(stock.getSuplyName());
        taskYikuService.updateById(yiku);
        return Result.OK(yiku);
    }

    @AutoLog(value = "PDA通过托盘码获取检验任务")
    @ApiOperation(value="PDA通过托盘码获取检验任务", notes="PDA通过托盘码获取检验任务")
    @GetMapping(value = "/checkTaskList")
    public Result<?> checkTaskList(@RequestParam("query04") String query04,
                                   @RequestParam("query03") String query03,
                                   @RequestParam("query02") String query02,
                                   @RequestParam("listType") String listType,
                                   HttpServletRequest req) throws Exception {
        Page<ApiEntity> page = (Page<ApiEntity>) this.getlist(listType,query02, query03, query04, null, null, null, null, null, null, 1, 10, req).getResult();
        List<ApiEntity> records = page.getRecords();

        if (CollectionUtils.isEmpty(records)){
            records = new ArrayList<ApiEntity>();
            page.setRecords(records);
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo,query03);
            if (StringUtils.isNotBlank(query04)){
                qwStockWv.eq(BusiStockWv::getGoodsNo,query04);
            }
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            List<BusiStockWv> stockWvs = stockWvService.list(qwStockWv);
            if (!CollectionUtils.isEmpty(stockWvs)){
                Map<String, List<BusiStockWv>> listMap = stockWvs.stream().collect(Collectors.groupingBy(BusiStockWv::getGoodsNo, Collectors.toList()));
                if (listMap.size() > 1){
                    for (Map.Entry<String, List<BusiStockWv>> entry : listMap.entrySet()) {
                        records.add(new ApiEntity());
                    }
                }else{
                    for (BusiStockWv stockWv : stockWvs) {

                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getLinkNo,query02);
                        qwTaskIm.eq(BusiTaskIm::getGoodsNo,stockWv.getGoodsNo());
                        qwTaskIm.eq(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_JIANYAN);
                        qwTaskIm.eq(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
                        for (BusiTaskIm taskIm : taskIms) {

                            LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
                            qwImInfo.eq(BusiImInfo::getImNo,taskIm.getLinkNo());
                            qwImInfo.eq(BusiImInfo::getLineItemNo,taskIm.getLinkLineItemNo());
                            BusiImInfo iminfo = busiImInfoService.getOne(qwImInfo, false);
                            if (iminfo.getIsSongjian() == 1){
                                return Result.OK(page);
                            }

                            taskIm.setAttr4(stockWv.getUniqueNo());
                            taskIm.setTaskNum(stockWv.getStockNum());
                            taskIm.setStackNo(stockWv.getStackNo());
                            taskIm.setSourceStorage(stockWv.getStorageCode());
                            taskIm.setSourceType(stockWv.getStorTypeNo());
                            taskIm.setTarStorage(stockWv.getStorageCode());
                            taskIm.setTarType(stockWv.getStorTypeNo());

                            ApiEntity apiEntity = getApiEntity(taskIm);
                            records.add(apiEntity);

                            busiTaskImService.updateById(taskIm);
                        }
                    }
                }
            }
        }

        return Result.OK(page);
    }

    private ApiEntity getApiEntity(BusiTaskIm taskIm) {
        ApiEntity entity = new ApiEntity();
        entity.setQuery01(taskIm.getTaskNo());   // this.taskItem.taskNo = array[0].query01
        entity.setQuery02(taskIm.getLinkNo());   // this.taskItem.imNo = array[0].query02
        entity.setQuery03(taskIm.getTarStorage());   // this.taskItem.imSite = array[0].query03
        entity.setQuery04(taskIm.getTaskType());   // this.taskItem.listType = array[0].query04
        entity.setQuery05(taskIm.getTaskNum().intValue() + "");   // this.taskItem.taskNum = array[0].query05
        entity.setQuery06(taskIm.getProduceBatchNo());   // this.taskItem.batchNo = array[0].query06
        entity.setQuery07(taskIm.getGoodsName());   // this.taskItem.name = array[0].query07
        entity.setQuery08(taskIm.getGoodsNo());   // this.taskItem.goodsNo = array[0].query08
        entity.setQuery09(taskIm.getCompleteNum().intValue() + "");   // this.taskItem.num = array[0].query09
        entity.setQuery10(taskIm.getTaskNum().subtract(taskIm.getCompleteNum()).intValue() + "");   // this.taskItem.shNum = array[0].query10

        LambdaQueryWrapper<BusiImInfo> qwImInfo = new LambdaQueryWrapper<>();
        qwImInfo.eq(BusiImInfo::getImNo,taskIm.getLinkNo());
        qwImInfo.eq(BusiImInfo::getLineItemNo,taskIm.getLinkLineItemNo());
        BusiImInfo imInfo = busiImInfoService.getOne(qwImInfo);

        entity.setQuery11(imInfo.getIsSongjian()+"");   // this.taskItem.isSongjian = array[0].query11
        entity.setQuery12(imInfo.getSongjianNum() != null ? imInfo.getSongjianNum()+"" : "0");   // this.taskItem.songjianNum = array[0].query12
        entity.setQuery13(imInfo.getSongjianBl() != null ? imInfo.getSongjianBl()+"" : "0");   // this.taskItem.songjianBl = array[0].query13
        entity.setQuery14(imInfo.getMianjianType());   // this.taskItem.mianjianType = array[0].query14
        entity.setQuery15(taskIm.getLinkType());   // this.taskItem.linkType = array[0].query15
        entity.setQuery16(taskIm.getLineItemNo());   // this.taskItem.lineItemNo = array[0].query16
        entity.setQuery17(taskIm.getAttr2());   // this.taskItem.attr1 = array[0].query17
        entity.setQuery18("");   // this.taskItem.stackNo = this.stackNo
        entity.setQuery19("");   //
        entity.setQuery20("");   //
        entity.setUserNO("");
        entity.setListType("");

        return entity;
    }



    @AutoLog(value = "查询剩余任务")
    @ApiOperation(value="查询剩余任务", notes="查询剩余任务")
    @GetMapping(value = "/theremainingtasks")
    public Result<?> theremainingtasks(){
        Map map = new HashMap();
        HashMap<String,String> map2 = new HashMap();
        Page<ApiResultEntity> page = new Page<>(1, 10000);
        LambdaQueryWrapper<WmsAppFunction> qw = new LambdaQueryWrapper<>();
        qw.eq(WmsAppFunction::getType,"BDT");
        List<WmsAppFunction> list = wmsAppFunctionService.list(qw);
        for (WmsAppFunction w : list) {
            if("71".equals(w.getAppmodelCode())){
                LambdaQueryWrapper<BusiCarSeq> BusiCarSeqqw = new LambdaQueryWrapper<>();
                BusiCarSeqqw.eq(BusiCarSeq::getOrderStatus,"在途");
                int count = carSeqService.count(BusiCarSeqqw);
                map.put(w.getAppmodelCode(),count);
            }else if("72".equals(w.getAppmodelCode())){
                LambdaQueryWrapper<BusiCarSeq> BusiCarSeqqw = new LambdaQueryWrapper<>();
                BusiCarSeqqw.eq(BusiCarSeq::getOrderStatus,"排队中");
                int count = carSeqService.count(BusiCarSeqqw);
                map.put(w.getAppmodelCode(),count);
            }else if("52".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"lihuo",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if("53".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"zhijian",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if("54".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"shangjiaListOrder",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if("55".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"xiajia",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            } else if("59".equals(w.getAppmodelCode())){
                map2.put("query04","wwc");
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"zhuangdai",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if("60".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"chuku",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if("61".equals(w.getAppmodelCode())){
                QueryWrapper<BusiTaskPandian> BusiTaskPandianqw = new  QueryWrapper<BusiTaskPandian>();
                Page<BusiTaskPandian> page2 = new Page<>(1, 10000);
                if (StringUtils.isNotBlank("")){
                    BaseBin bin = binService.getByBinNoOrRfid("");
                    BusiTaskPandianqw.and(q -> {
                        if (bin != null){
                            q.eq("source_storage",bin.getBinNo());
                        }
                        q.or().eq("tar_storage","").or().eq("stack_no","");
                    });
                }
                BusiTaskPandianqw.eq("task_status",TASK_STATUS_WWC);
                Page<BusiTaskPandian> list2 = busiTaskPandianService.page(page2,BusiTaskPandianqw);
                map.put(w.getAppmodelCode(),list2.getRecords().size());
            }if("62".equals(w.getAppmodelCode())){
                BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
                busiTaskYiku.setStackNo("");
                busiTaskYiku.setTaskType("styiku");
                busiTaskYiku.setTaskStatus("wwc");

                String stackNo = busiTaskYiku.getStackNo();
                busiTaskYiku.setStackNo(null);
                QueryWrapper<BusiTaskYiku> qwYiku = new QueryWrapper<>();
                qwYiku.and(q -> {
                    q.ne("task_status", CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull("task_status");
                });
                qwYiku.and(q -> {
                    q.like("goods_no", stackNo)
                            .or()
                            .like("stack_no", stackNo)
                            .or()
                            .like("source_storage", stackNo);
                });
                List<BusiTaskYiku> list2 = taskYikuService.list(qwYiku);
                map.put(w.getAppmodelCode(),list2.size());
            }else if("65".equals(w.getAppmodelCode())){
                Page  p = (Page)wmsPdaService.queryListType01(page, map2,"jfly",10000);
                map.put(w.getAppmodelCode(),p.getRecords().size());
            }else if ("74".equals(w.getAppmodelCode())) {
                Page p = (Page) wmsPdaService.queryListType01(page, map2, "2bckdb", 10000);
                map.put(w.getAppmodelCode(), p.getRecords().size());
            }
        }
        System.out.println("-----"+map);

        return Result.ok(map);
    }



  /*  @AutoLog(value = "查询袋中有多少面单")
    @ApiOperation(value="查询袋中有多少面单", notes="查询袋中有多少面单")
    @GetMapping(value = "/getexpressno")
    public Result<?> getexpressno(){


        return Result
    }*/



}
