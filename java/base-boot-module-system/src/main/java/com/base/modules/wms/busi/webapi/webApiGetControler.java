package com.base.modules.wms.busi.webapi;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.CommonUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskPandian;
import com.base.modules.wms.busi.service.IBusiImInfoService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiTaskPandianService;
import com.base.modules.wms.busi.webapi.entity.*;
import com.base.modules.wms.busi.webapi.service.*;
import com.base.modules.wms.util.WmsCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: WEB查询api
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="WEB查询api")
@RestController
@RequestMapping("/base/webGapi")
@Slf4j
public class webApiGetControler {
    @Autowired
    private IBusiPoWqService busiPoWqService;
    @Autowired
    private IBusiOmInfoWqService omInfoWqService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiTaskTpService busiTaskTpService;
    @Autowired
    private IBusiWorkinfowqService busiWorkinfowqService;
    @Autowired
    private IBusiWorkwqService busiWorkwqService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiImInfoService busiImInfoService;
    @Autowired
    private IBusiTaskPandianService busiTaskPandianService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private IBusiTaskImService busiTaskImServic;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;


    @AutoLog(value = "采购订单-未清采购订单查询接口")
    @ApiOperation(value="采购订单-未清采购订单查询接口", notes="采购订单-未清采购订单查询接口")
    @GetMapping(value = "/listwq")
    public Result<?> queryPageListWQ(BusiPowq busiPowq,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        QueryWrapper<BusiPowq> queryWrapper = QueryGenerator.initQueryWrapper(busiPowq, req.getParameterMap());
        //数据隔离 一对多  多供应商-多仓库

        if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
            queryWrapper.in("supply_no", login.getSupplierCodes().split(","));
        }
        queryWrapper.gt("wq_num",0);
        Page<BusiPowq> page = new Page<BusiPowq>(pageNo, pageSize);
        IPage<BusiPowq> pageList = busiPoWqService.page(page, queryWrapper);
        //根据视图生成未清
        return Result.OK(pageList);
//        return Result.OK();
    }
    @AutoLog(value = "越库订单-未清越库订单查询接口")
    @ApiOperation(value="越库订单-未清越库订单查询接口", notes="越库订单-未清越库订单查询接口")
    @GetMapping(value = "/listwq6")
    public Result<?> queryPageListWQ6(BusiTaskIm busiTaskIm,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        QueryWrapper<BusiTaskIm> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskIm, req.getParameterMap());
         if (StringUtil.isNotEmpty(login.getSupplierCodes()) &&!wmsCheckUtil.getProdLw() ){
            queryWrapper.in("supplier_code", login.getSupplierCodes().split(","));
        }
        queryWrapper.eq("task_type",CommonConstant.TASK_TYPE_YUEKU);
        queryWrapper.eq("task_status",CommonConstant.TASK_STATUS_WWC);
        Page<BusiTaskIm> page = new Page<BusiTaskIm>(pageNo, pageSize);
        IPage<BusiTaskIm> pageList = busiTaskImServic.page(page, queryWrapper);
        return Result.OK(pageList);

    }

    @AutoLog(value = "返修出库订单-未清返修出库订单查询接口")
    @ApiOperation(value="返修出库订单-未清返修出库订单查询接口", notes="返修出库订单-未清返修出库订单查询接口")
    @GetMapping(value = "/listfxwq")
    public Result<?> queryPageListFXWQ(BusiOmInfoWq busiOmInfoWq,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {
        String omType = busiOmInfoWq.getOmType();
        busiOmInfoWq.setOmType(null);

        QueryWrapper<BusiOmInfoWq> queryWrapper = QueryGenerator.initQueryWrapper(busiOmInfoWq, req.getParameterMap());
        queryWrapper.gt("wq_num",0);
        if (StringUtils.isNotBlank(omType)) {
            queryWrapper.in("om_type",Arrays.asList(omType.split(",")));
        }
        Page<BusiOmInfoWq> page = new Page<BusiOmInfoWq>(pageNo, pageSize);
        IPage<BusiOmInfoWq> pageList = omInfoWqService.page(page, queryWrapper);
        //根据视图生成未清
        return Result.OK(pageList);
//        return Result.OK();
    }

    /**
     * 分页列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "加工主表-分页列表查询")
    @ApiOperation(value="加工主表-分页列表查询", notes="加工主表-分页列表查询")
    @GetMapping(value = "/listjg")
    public Result<?> queryPageListjg(BusiWorkwq busiWorkwq,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {
        QueryWrapper<BusiWorkwq> queryWrapper = QueryGenerator.initQueryWrapper(busiWorkwq, req.getParameterMap());
        Page<BusiWorkwq> page = new Page<BusiWorkwq>(pageNo, pageSize);
        queryWrapper.gt("wqplan_num",0);
        IPage<BusiWorkwq> pageList = busiWorkwqService.page(page, queryWrapper);
        return Result.OK(pageList);
    }
    @AutoLog(value = "加工订单-未清用料查询接口")
    @ApiOperation(value="加工订单-未清用料查询接口", notes="加工订单-未清用料查询接口")
    @GetMapping(value = "/listwqjgfl")
    public Result<?> queryPageListjgfl(BusiWorkInfowq busiWorkInfowq,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {
        QueryWrapper<BusiWorkInfowq> queryWrapper = QueryGenerator.initQueryWrapper(busiWorkInfowq, req.getParameterMap());
        Page<BusiWorkInfowq> page = new Page<BusiWorkInfowq>(pageNo, pageSize);
        queryWrapper.gt("wqplan_num","0");
        IPage<BusiWorkInfowq> pageList = busiWorkinfowqService.page(page, queryWrapper);
        //根据视图生成未清
        return Result.OK(pageList);
//        return Result.OK(page1);
    }

    /**
     * 分页列表查询
     *

     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "历史任务-托盘标签查询")
    @ApiOperation(value="历史任务-托盘标签查询", notes="历史任务-托盘标签查询")
    @GetMapping(value = "/listtp")
    public Result<?> queryPageListtp(BusiTaskTp busiTaskTp,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {
        QueryWrapper<BusiTaskTp> queryWrapper = QueryGenerator.initQueryWrapper(busiTaskTp, req.getParameterMap());
        Page<BusiTaskTp> page = new Page<BusiTaskTp>(pageNo, pageSize);
        IPage<BusiTaskTp> pageList = busiTaskTpService.page(page, queryWrapper);
        List<BusiTaskTp> list = new ArrayList<>();
        for (BusiTaskTp record : pageList.getRecords()) {
            //获取入库信息
            try{
                record.setAttr1(getImInfo(record.getLinkNo(), record.getLinkLineItemNo()));
            }catch (Exception e){
                e.printStackTrace();
            }

            list.add(record);
        }
        pageList.setRecords(list);

        return Result.OK(pageList);
    }
    private String  getImInfo(String linkNo,String linkItemNo){
        String  text = "";
        String  dictCode = "check_type";
        String  key = "";
        LambdaQueryWrapper<BusiImInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiImInfo::getImNo,linkNo);
        queryWrapper.eq(BusiImInfo::getLineItemNo,linkItemNo);
        BusiImInfo one = busiImInfoService.getOne(queryWrapper,false);
        key= one.getMianjianType();
        text = sysDictService.queryDictTextByKey(dictCode, key);
        return text;
    }
    /**
     * 分页列表查询
     *
     * @param busiStockWv
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value="库存表-分页列表查询", notes="库存表-分页列表查询")
    @GetMapping(value = "/listkc")
    public Result<?> queryPageListkc(BusiStockWv busiStockWv,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<BusiStockWv> queryWrapper = QueryGenerator.initQueryWrapper(busiStockWv, req.getParameterMap());
        Page<BusiStockWv> page = new Page<BusiStockWv>(pageNo, pageSize);
        IPage<BusiStockWv> pageList = busiStockWvService.page(page, queryWrapper);
        return Result.OK(pageList);
//        return Result.OK();
    }

    /**
     * 分页列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "库存表-分页列表查询")
    @ApiOperation(value="库存表-分页列表查询", notes="库存表-分页列表查询")
    @GetMapping(value = "/listkc1")
    public Result<?> queryPageListkc1(BusiStock busiStock,
                                     @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                     @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                     HttpServletRequest req) {

        Page<BusiStock> page = new Page<BusiStock>(pageNo, pageSize);
        IPage<BusiStock> pageList = null;
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            pageList = stockService.getStockKwkcOracle(page, busiStock);
        }else {
            String isZKPD = sysDictService.getTextByCode("is_other_all", "isZKPD");
            if (isZKPD.equals("A")){
                pageList = stockService.getSXStockKwkc(page,busiStock);
            }else {
                pageList = stockService.getStockKwkc(page, busiStock);
            }
        }
        return Result.OK(pageList);
//        return Result.OK();
    }
    @AutoLog(value = "pda盘点任务-任务数统计")
    @ApiOperation(value="pda盘点任务-任务数统计", notes="pda盘点任务-任务数统计")
    @GetMapping(value = "/totalPdTaskNum")
    public Result<?> totalPdTaskNum(@RequestParam(name="userNo", defaultValue="") String userNo) {
        QueryWrapper<BusiTaskPandian> qw = new  QueryWrapper<BusiTaskPandian>();
        if(StringUtils.isNotBlank(userNo)){
            qw.eq("oper_user",userNo);
        }
        qw.select("TASK_STATUS,count(*) AS ID");
        qw.groupBy("TASK_STATUS");
        List<BusiTaskPandian> list = busiTaskPandianService.list(qw);
        if(CollectionUtils.isEmpty(list)){
            return Result.OK(new BusiTaskPandian());
        }
        Map<String,String> map = new HashMap<>();
        for (BusiTaskPandian busiTaskPandian : list) {
            map.put(busiTaskPandian.getTaskStatus(),busiTaskPandian.getId());
        }
        return Result.OK(map);
    }



    @AutoLog(value = "pda盘点任务-扫描")
    @ApiOperation(value="pda盘点任务-扫描", notes="pda盘点任务-扫描")
    @GetMapping(value = "/scanPdQrcode")
    public Result<?> scanPdQrcode(@RequestParam(name="qrcode", defaultValue="",required = false) String qrcode,//库位或托盘
                                  @RequestParam(name="query01", defaultValue="",required = false) String query01,//状态
                                  @RequestParam(name="taskNo", defaultValue="",required = false) String taskNo,//状态
                                  @RequestParam(name="imBatchNo", defaultValue="",required = false) String imBatchNo,//批次
                                  @RequestParam(name="pageNo", defaultValue="1" ,required = false) Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10" ,required = false) Integer pageSize) {
        QueryWrapper<BusiTaskPandian> qw = new  QueryWrapper<BusiTaskPandian>();

        if(StringUtil.isNotEmpty(taskNo)){
            qw.eq("task_no",taskNo);
        }
        if (StringUtils.isNotBlank(qrcode)){
            BaseBin bin = binService.getByBinNoOrRfid(qrcode);
            if (bin != null){
                qw.eq("source_storage",bin.getBinNo());
            }else{
                qw.eq("stack_no",qrcode);
            }
        }
        if (wmsCheckUtil.getProdLw()) {
            if (StringUtils.isEmpty(qrcode)&&StringUtil.isEmpty(taskNo)){
               return Result.error("C143(01):[code:%s,taskNo:%s]请扫描任务单号或储位或箱（托）码！",qrcode,taskNo);
            }
        }
        if(StringUtil.isNotEmpty(imBatchNo)){
            qw.eq("im_batch_no",imBatchNo);
        }
        qw.eq("task_status",query01);
        qw.orderByAsc("source_storage");
        Page<BusiTaskPandian> page = new Page<BusiTaskPandian>(pageNo, pageSize);
        Page<BusiTaskPandian> list = busiTaskPandianService.page(page,qw);
//        if(CollectionUtils.isEmpty(list)){
//            return Result.error("未查询到对应的盘点任务，请进行手动盘点！");
//        }
        return Result.OK(list);
    }


    @AutoLog(value = "pda自主盘点任务-扫描")
    @ApiOperation(value="pda自主盘点任务-扫描", notes="pda自主盘点任务-扫描")
    @GetMapping(value = "/scanPdZzQrcode")
    public Result<?> scanPdZzQrcode(@RequestParam(name="qrcode", defaultValue="") String qrcode) {
        if(StringUtils.isEmpty(qrcode)){
            return Result.error("C143(02):[qrcode:%s]请扫码！",qrcode);
        }
        Page<BusiStock> page = new Page<>(1,999);
        BusiStock stock = new BusiStock();

        BaseBin bin = binService.getByBinNoOrRfid(qrcode);
        if (bin != null) {
            qrcode = bin.getBinNo();
        }
        stock.setAttr1(qrcode);
//        QueryWrapper<BusiStockWv> qw = new  QueryWrapper<BusiStockWv>();
//        qw.eq("storage_code",qrcode).or().eq("stack_no",qrcode);
        List<BusiStock> list = stockService.getStockKwkc(page,stock).getRecords();
        if(CollectionUtils.isEmpty(list)){
            return Result.error("C143(03):未查询到对应的库存信息，请确认！");
        }
        List<BusiStock> list1 = new ArrayList<>();
        Map<String, List<BusiStock>> listMap = list.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode() + item.getSupplierCode() + item.getStorageCode() + item.getStackNo(), Collectors.toList()));
        for (Map.Entry<String, List<BusiStock>> entry : listMap.entrySet()) {
            List<BusiStock> value = entry.getValue();
            BusiStock stock1 = value.get(0);
            BigDecimal sum = value.stream().map(BusiStock::getStockNum).reduce(BigDecimal.ZERO,BigDecimal::add);
            stock1.setStockNum(sum);
            list1.add(stock1);
        }

        return Result.OK(list1);
    }


    @AutoLog(value = "pda盘点任务-异常上报")
    @ApiOperation(value="pda盘点任务-异常上报", notes="pda盘点任务-异常上报")
    @GetMapping(value = "/commitErrTask")
    public Result<?> commitErrTask(@RequestParam(name="taskId", required = true) String taskId) {
        UpdateWrapper<BusiTaskPandian> uw = new UpdateWrapper<BusiTaskPandian>();
        uw.eq("id",taskId);
        uw.set("is_unnormal","1");
        busiTaskPandianService.update(uw);
        return Result.OK("上报成功");
    }


}
