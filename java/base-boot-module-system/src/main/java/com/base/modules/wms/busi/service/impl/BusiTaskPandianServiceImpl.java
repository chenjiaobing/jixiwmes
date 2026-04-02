package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiStockFreezeMapper;
import com.base.modules.wms.busi.mapper.BusiTaskImMapper;
import com.base.modules.wms.busi.mapper.BusiTaskPandianMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 任务-盘点
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiTaskPandianServiceImpl extends ServiceImpl<BusiTaskPandianMapper, BusiTaskPandian> implements IBusiTaskPandianService {



    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Resource
    private BusiTaskImMapper busiTaskImMapper;

    @Lazy
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private IBusiStockTrimLogService stockTrimLogService;
    @Autowired
    private IBusiPandianCmpreService pandianCmpreService;

    @Autowired
    private BusiStockFreezeMapper busiStockFreezeMapper;
    @Autowired
    private ISysDictService dictService;
   @Autowired
   private WmsBuisstockUtil wmsBuisstockUtil;
   @Autowired
   @Lazy
   private IBusiStockFreezeService busiStockFreezeService;

    @Override
    public void cancelPandian(String taskNo,String taskStatus){
        // 插入冻结库存
        LambdaUpdateWrapper<BusiTaskPandian> qwpandian = new LambdaUpdateWrapper<>();
        qwpandian.eq(BusiTaskPandian::getTaskNo,taskNo);
        qwpandian.eq(BusiTaskPandian::getTaskStatus,TASK_STATUS_WWC);
        qwpandian.set(BusiTaskPandian::getTaskStatus,taskStatus);
        this.update(qwpandian);
     }

    @Override
public void generatePandian(BusiPandianCmpre pandian, String taskPdType,String taskNo) {

        String isaddcomnum = dictService.getTextByCode("busipandianconf", "isaddcomnum");

        LoginUser login = new LoginUser();
        try{
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        }catch (Exception e){
        }
        BusiTaskPandian pd = new BusiTaskPandian();
        pd.setTaskNo(taskNo);
        pd.setTaskType(taskPdType);
        pd.setLineItemNo("");
        pd.setLinkName("");
        pd.setLinkNo(pandian.getId());
        pd.setLinkType(taskPdType);
        pd.setSourceType(pandian.getStortypeno());
        pd.setSourceStorage(pandian.getStoragecode());
        pd.setTarType(pandian.getStortypeno());
        pd.setTarStorage(pandian.getStoragecode());
        pd.setTaskNum(new BigDecimal(pandian.getStocknum()));
        pd.setTaskUnit(pandian.getUnit());
        if("Y".equals(isaddcomnum)){
            pd.setCompleteNum(pd.getTaskNum());
        }
//        pd.setIsChange(0);
        pd.setWorkClass(WmsUtil.getBc(new Date()));
        try{
            pd.setReqUser(login.getWorkNo());
        }catch (Exception e){
        e.printStackTrace();
        }
        pd.setReqTime(new Date());
//        pd.setOperUser(imService.getOperUser(null,pd.getWorkClass(),taskPdType,pd.getLinkNo()));
        pd.setOperTime(new Date());
        if(StringUtils.isNotBlank(pandian.getChkUser())){
            pd.setOperUser(pandian.getChkUser());
        }

        pd.setAttr1(pandian.getAttr1());
        pd.setAttr2(pandian.getAttr2());
        pd.setStandardHour(new BigDecimal("0"));
        pd.setLimitHour(new BigDecimal("0"));
        pd.setPriority("0");
        pd.setApproUser("");
        pd.setApproTime(new Date());
        pd.setDealStatus("");
        pd.setIsUnnormal(0);
        pd.setProduceBatchNo(pandian.getBatchYc());
        pd.setImBatchNo(pandian.getBatch());
        pd.setFileId("");
        pd.setRemark("");
        pd.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        pd.setLinkLineItemNo("");
        pd.setStackNo(pandian.getStackno());
        pd.setIsYueku("");
        pd.setMaterialCode(pandian.getGoodsno());
        pd.setMaterialName(pandian.getGoodsname());
        pd.setSupplierCode(pandian.getSupplierCode());
        pd.setSupplierName(pandian.getSupplierName());
        pd.setConfirmNum(new BigDecimal("0"));
        pd.setRemark(pandian.getRemark());
        pd.setEveryBoxNum(pandian.getEveryBoxNum());
        pd.setChkBoxNum(pandian.getChkBoxNum());
        pd.setZeroBoxNum(pandian.getZeroBoxNum());
        pd.setWarehouseCode(pandian.getWarehouseCode());
        pd.setUseType(pandian.getUseType());
        pd.setAttr5(pandian.getRemark());
        this.save(pd);

        String pddj = dictService.getTextByCode("busipandianconf", "isdongjie");

        if("Y".equals(pddj)){

        // 插入冻结库存
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStorageCode,pandian.getStortypeno());
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        List<BusiStockWv> stockWvs = busiStockWvService.list(qwStockWv);

        for (BusiStockWv stockWv : stockWvs) {
            BusiStockFreeze freeze = new BusiStockFreeze();
            BeanUtils.copyProperties(stockWv,freeze);
            freeze.setFreezeStatus(BUSI_DEFAULT_STATUS_0);
            freeze.setFreezeType(BUSI_DONGJIE_PDDJ);
            freeze.setFreezeTime(new Date());
            try{
                freeze.setFreezeUser(login.getWorkNo());
            }catch (Exception e){
                e.printStackTrace();
            }
            freeze.setActStatus(ACT_STATUS_SPTG);
            busiStockFreezeMapper.insert(freeze);
        }

        }
    }
    @Override
public void generatePandian(List<BusiPandianCmpre> pandians, String taskPdType,String taskNo, List<BusiStock> stocks) {

        String isaddcomnum = dictService.getTextByCode("busipandianconf", "isaddcomnum");

        LoginUser login = new LoginUser();
        try{
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        }catch (Exception e){
        }
        Map<String, List<BusiStock>> stockMap = stocks.stream().collect(Collectors.groupingBy(item -> {
            String warehouseCode = item.getWarehouseCode();
            String stackNo = item.getStackNo();
            String materialCode = item.getMaterialCode();
            String key = warehouseCode;
            if (StringUtils.isNotBlank(materialCode)) {
                key = key + materialCode;
            }
            if (StringUtils.isNotBlank(stackNo)) {
                key = key + stackNo;
            }
            return key;
        }));
        List<BusiTaskPandian> taskPandians = new ArrayList<>();
        List<BusiStockFreeze> saveStockFreeze = new ArrayList<>();
        for (BusiPandianCmpre pandian : pandians) {
            BusiTaskPandian pd = new BusiTaskPandian();
            pd.setTaskNo(taskNo);
            pd.setTaskType(taskPdType);
            pd.setLineItemNo("");
            pd.setLinkName("");
            pd.setLinkNo(pandian.getId());
            pd.setLinkType(taskPdType);
            pd.setSourceType(pandian.getStortypeno());
            pd.setSourceStorage(pandian.getStoragecode());
            pd.setTarType(pandian.getStortypeno());
            pd.setTarStorage(pandian.getStoragecode());
            pd.setTaskNum(new BigDecimal(pandian.getStocknum()));
            pd.setTaskUnit(pandian.getUnit());
            if("Y".equals(isaddcomnum)){
                pd.setCompleteNum(pd.getTaskNum());
            }
//        pd.setIsChange(0);
            pd.setWorkClass(WmsUtil.getBc(new Date()));
            try{
                pd.setReqUser(login.getWorkNo());
            }catch (Exception e){
                e.printStackTrace();
            }
            pd.setReqTime(new Date());
//        pd.setOperUser(imService.getOperUser(null,pd.getWorkClass(),taskPdType,pd.getLinkNo()));
            pd.setOperTime(new Date());
            if(StringUtils.isNotBlank(pandian.getChkUser())){
                pd.setOperUser(pandian.getChkUser());
            }
            pd.setAttr1(pandian.getAttr1());
            pd.setAttr2(pandian.getAttr2());
            pd.setStandardHour(new BigDecimal("0"));
            pd.setLimitHour(new BigDecimal("0"));
            pd.setPriority("0");
            pd.setApproUser("");
            pd.setApproTime(new Date());
            pd.setDealStatus("");
            pd.setIsUnnormal(0);
            pd.setProduceBatchNo(pandian.getBatchYc());
            pd.setImBatchNo(pandian.getBatch());
            pd.setFileId("");
            pd.setRemark("");
            pd.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            pd.setLinkLineItemNo("");
            pd.setStackNo(pandian.getStackno());
            pd.setIsYueku("");
            pd.setMaterialCode(pandian.getGoodsno());
            pd.setMaterialName(pandian.getGoodsname());
            pd.setSupplierCode(pandian.getSupplierCode());
            pd.setSupplierName(pandian.getSupplierName());
            pd.setConfirmNum(new BigDecimal("0"));
            pd.setRemark(pandian.getRemark());
            pd.setEveryBoxNum(pandian.getEveryBoxNum());
            pd.setChkBoxNum(pandian.getChkBoxNum());
            pd.setZeroBoxNum(pandian.getZeroBoxNum());
            pd.setWarehouseCode(pandian.getWarehouseCode());
            pd.setUseType(pandian.getUseType());
            pd.setAttr5(pandian.getRemark());
            taskPandians.add(pd);
            String pddj = dictService.getTextByCode("busipandianconf", "isdongjie");
            if("Y".equals(pddj)){
                String warehouseCode = pd.getWarehouseCode();
                String stackNo = pd.getStackNo();
                String materialCode = pd.getMaterialCode();
                String key = warehouseCode;
                if (StringUtils.isNotBlank(materialCode)) {
                    key = key + materialCode;
                }
                if (StringUtils.isNotBlank(stackNo)) {
                    key = key + stackNo;
                }
                List<BusiStock> stocks1 = stockMap.get(key);
                if (stocks1 != null && !stocks1.isEmpty()){
                    for (BusiStock stock : stocks1) {
                        BusiStockFreeze freeze = new BusiStockFreeze();
                        BeanUtils.copyProperties(stock,freeze);
                        freeze.setFreezeStatus(BUSI_DEFAULT_STATUS_0);
                        freeze.setFreezeType(BUSI_DONGJIE_PDDJ);
                        freeze.setFreezeTime(new Date());
                        try{
                            freeze.setFreezeUser(login.getWorkNo());
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                        freeze.setActStatus(ACT_STATUS_SPTG);
                        saveStockFreeze.add(freeze);
                    }
                }
            }
        }
        this.saveBatch(taskPandians);
        busiStockFreezeService.saveBatch(saveStockFreeze);
    }

    @Override
    public void fulfillTaskPd(String tableId,String act) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String workNo = login.getWorkNo();
        BusiTaskPandian busiTaskPandian = this.getById(tableId);
        BusiPandianCmpre busiPandianCmpre = pandianCmpreService.getById(busiTaskPandian.getLinkNo());
        if (ACT_STATUS_BH.equals(act)){
            busiPandianCmpre.setStatus(TASK_DAYPLAN_STATUS_YWC);
            busiPandianCmpre.setActStatus(ACT_STATUS_BH);
            pandianCmpreService.updateById(busiPandianCmpre);
            return;
        }
        busiPandianCmpre.setStatus(TASK_DAYPLAN_STATUS_YWC);
        busiPandianCmpre.setActStatus(ACT_STATUS_SPTG);
        pandianCmpreService.updateById(busiPandianCmpre);
        //更新实时库存
        QueryWrapper<BusiStockWv> qw = new QueryWrapper<>();
        if(StringUtils.isNotBlank(busiTaskPandian.getWarehouseCode())){//托盘码
            qw.eq("warehouse_code",busiTaskPandian.getWarehouseCode());
        }
        if(StringUtils.isNotBlank(busiTaskPandian.getStackNo())){//托盘码
            qw.eq("stack_no",busiTaskPandian.getStackNo());
        }
        if(StringUtils.isNotBlank(busiTaskPandian.getTarStorage())){//仓位编码
            qw.eq("storage_code",busiTaskPandian.getTarStorage());
        }
        if(StringUtils.isNotBlank(busiTaskPandian.getSourceType())){//仓位编码
            qw.eq("stor_type_no",busiTaskPandian.getSourceType());
        }
        if(StringUtils.isNotBlank(busiTaskPandian.getMaterialCode())){
            qw.eq("material_code",busiTaskPandian.getMaterialCode());
        }
//        if(StringUtils.isNotBlank(busiTaskPandian.getProduceBatchNo())){
//            qw.eq("produce_batch_no",busiTaskPandian.getProduceBatchNo());
//        }
//        if(StringUtils.isNotBlank(busiTaskPandian.getImBatchNo())){
//            qw.eq("im_batch_no",busiTaskPandian.getImBatchNo());
//        }
        qw.gt("stock_num",0);
        List<BusiStockWv> list = busiStockWvService.list(qw);
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        if(busiTaskPandian.getTaskNum().compareTo(busiTaskPandian.getCompleteNum()) != 0){
            BigDecimal subtract = busiTaskPandian.getTaskNum().subtract(busiTaskPandian.getCompleteNum());
            Map<String, List<BusiStockWv>> listMap = list.stream().collect(Collectors.groupingBy(BusiStockWv::getStorageType, Collectors.toList()));

            List<BusiStockWv> stockWvs = listMap.get(CommonConstant.STOCK_STATUS_LP);

            if (!CollectionUtils.isEmpty(stockWvs)){
                for (BusiStockWv stockWv : stockWvs) {
                    String uniqueNo = stockWv.getUniqueNo();
                    QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
                    qwTaskIm.eq("attr4",uniqueNo);
                    qwTaskIm.eq("complete_num",0);
                    BusiTaskIm taskIm = busiTaskImMapper.selectOne(qwTaskIm);
                    if (taskIm != null) {
                        taskIm.setTaskNum(BigDecimal.ZERO);
                        taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                        busiTaskImMapper.updateById(taskIm);
                    }

                    BusiStockTrimLog stockTrimLog = new BusiStockTrimLog();
                    BeanUtils.copyProperties(stockWv,stockTrimLog);
                    if (stockWv.getStockNum().compareTo(subtract) >= 0) {
                        stockTrimLog.setTrimStockNum(subtract.negate());
                        subtract = BigDecimal.ZERO;
                    }else{
                        stockTrimLog.setTrimStockNum(stockWv.getStockNum().negate());
                        subtract = subtract.subtract(stockWv.getStockNum());
                    }

                    stockTrimLog.setTrimTime(new Date());
                    stockTrimLog.setTrimUser(workNo);
                    stockTrimLog.setLinkId(busiTaskPandian.getId());
                    stockTrimLog.setReason("盘点调账");
                    stockTrimLog.setActStatus(ACT_STATUS_SPTG);
                    stockTrimLogService.save(stockTrimLog);
                    wmsBuisstockUtil.updateStockNum(stockTrimLog.getId());
                    if (subtract.compareTo(BigDecimal.ZERO) == 0) {
                        break;
                    }
                }
            }

            if (subtract.compareTo(BigDecimal.ZERO) > 0) {
                List<BusiStockWv> stockWvs1 = listMap.get(CommonConstant.STOCK_STATUS_ZY);

                if (!CollectionUtils.isEmpty(stockWvs1)){
                    for (BusiStockWv stockWv : stockWvs1) {
                        BigDecimal trimNum = BigDecimal.ZERO;
                        String uniqueNo = stockWv.getUniqueNo();
                        BigDecimal stockNum = stockWv.getStockNum();
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getAttr4,uniqueNo);
                        qwTaskIm.eq(BusiTaskIm::getCompleteNum,0);
                        List<BusiTaskIm> taskIms = busiTaskImMapper.selectList(qwTaskIm);
                        if (subtract.compareTo(stockNum) >= 0){
                            // 关联任务全部重新生成
                            for (BusiTaskIm taskIm : taskIms) {
                                // 查找对应出库详细信息
                                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                                qwOmInfo.eq(BusiOmInfo::getOmNo,taskIm.getLinkNo());
                                qwOmInfo.eq(BusiOmInfo::getLineItemNo,taskIm.getLinkLineItemNo());
                                BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);

                                omInfo.setPlanNum(taskIm.getTaskNum());

                                taskIm.setTaskNum(BigDecimal.ZERO);
                                taskIm.setTaskStatus(TASK_STATUS_YQX);
                                taskIm.setRemark("调账取消任务");

                                busiTaskImMapper.updateById(taskIm);

                                String operUser = "";

                                operUser = taskIm.getOperUser();

                                // 重新生成发料任务
                                wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo,operUser,null);
                            }
                            trimNum = subtract;

                            BusiStockTrimLog stockTrimLog = new BusiStockTrimLog();
                            BeanUtils.copyProperties(stockWv,stockTrimLog);

                            stockTrimLog.setTrimStockNum(trimNum.negate());
                            stockTrimLog.setTrimTime(new Date());
                            stockTrimLog.setTrimUser(workNo);
                            stockTrimLog.setLinkId(busiTaskPandian.getId());
                            stockTrimLog.setReason("盘点调账");
                            stockTrimLog.setActStatus(ACT_STATUS_SPTG);
                            stockTrimLogService.save(stockTrimLog);
                            wmsBuisstockUtil.updateStockNum(stockTrimLog.getId());
                            break;
                        }else {
                            for (BusiTaskIm taskIm : taskIms) {
                                // 查找对应出库详细信息
                                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                                qwOmInfo.eq(BusiOmInfo::getOmNo,taskIm.getLinkNo());
                                qwOmInfo.eq(BusiOmInfo::getLineItemNo,taskIm.getLinkLineItemNo());
                                BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);

                                if (subtract.compareTo(taskIm.getTaskNum()) >= 0){

                                    subtract = subtract.subtract(taskIm.getTaskNum());
                                    trimNum = trimNum.add(taskIm.getTaskNum());
                                    omInfo.setPlanNum(taskIm.getTaskNum());

                                    taskIm.setTaskNum(BigDecimal.ZERO);
                                    taskIm.setTaskStatus(TASK_STATUS_YQX);
                                    taskIm.setRemark("调账取消任务");

                                }else{
                                    taskIm.setTaskNum(taskIm.getTaskNum().subtract(subtract));
                                    omInfo.setPlanNum(subtract);
                                    trimNum = trimNum.add(subtract);
                                    subtract = BigDecimal.ZERO;
                                }

                                busiTaskImMapper.updateById(taskIm);

                                // 重新生成发料任务
                                wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo,null,null);

                                if (subtract.compareTo(BigDecimal.ZERO) == 0){
                                    break ;
                                }
                            }

                            BusiStockTrimLog stockTrimLog = new BusiStockTrimLog();
                            BeanUtils.copyProperties(stockWv,stockTrimLog);

                            stockTrimLog.setTrimStockNum(trimNum.negate());
                            stockTrimLog.setTrimTime(new Date());
                            stockTrimLog.setTrimUser(workNo);
                            stockTrimLog.setLinkId(busiTaskPandian.getId());
                            stockTrimLog.setReason("盘点调账");
                            stockTrimLog.setActStatus(ACT_STATUS_SPTG);
                            stockTrimLogService.save(stockTrimLog);
                            wmsBuisstockUtil.updateStockNum(stockTrimLog.getId());
                            break ;
                        }
                    }
                }
            }else if (subtract.compareTo(BigDecimal.ZERO) < 0) {
                BusiStockWv stockWv = list.get(0);
                stockWv.setStorageType(STOCK_STATUS_LP);
                String stockNo = WmsStockUtil.getUniqueNo(stockWv);
                stockWv.setUniqueNo(stockNo);
                BusiStockTrimLog stockTrimLog = new BusiStockTrimLog();
                BeanUtils.copyProperties(stockWv,stockTrimLog);
                stockTrimLog.setTrimStockNum(subtract.negate());
                subtract = BigDecimal.ZERO;

                stockTrimLog.setTrimTime(new Date());
                stockTrimLog.setTrimUser(workNo);
                stockTrimLog.setLinkId(busiTaskPandian.getId());
                stockTrimLog.setReason("盘点调账");
                stockTrimLog.setActStatus(ACT_STATUS_SPTG);
                stockTrimLogService.save(stockTrimLog);
                wmsBuisstockUtil.updateStockNum(stockTrimLog.getId());
            }

            // 根据差异生成对应的复盘任务
            QueryWrapper<BusiStockWv> qw1 = new QueryWrapper<>();
            if(StringUtils.isNotBlank(busiTaskPandian.getWarehouseCode())){//托盘码
                qw1.eq("warehouse_code",busiTaskPandian.getWarehouseCode());
            }
            if(StringUtils.isNotBlank(busiTaskPandian.getStackNo())){//托盘码
                qw1.eq("stack_no",busiTaskPandian.getStackNo());
            }
            if(StringUtils.isNotBlank(busiTaskPandian.getTarStorage())){//仓位编码
                qw1.eq("storage_code",busiTaskPandian.getTarStorage());
            }
            if(StringUtils.isNotBlank(busiTaskPandian.getSourceType())){//仓位编码
                qw1.eq("stor_type_no",busiTaskPandian.getSourceType());
            }
            if(StringUtils.isNotBlank(busiTaskPandian.getMaterialCode())){
                qw1.eq("material_code",busiTaskPandian.getMaterialCode());
            }
            list = busiStockWvService.list(qw1);
            BusiStockWv stockWv = null;
            if (CollectionUtils.isEmpty(list)) {  // 临时处理
                return;
            }
            stockWv = list.get(0);
            BigDecimal sum = list.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sum1 = list.stream().map(BusiStockWv::getUseableNum).reduce(BigDecimal.ZERO, BigDecimal::add);

            BusiStock stock = new BusiStock();
            BeanUtils.copyProperties(stockWv,stock);

            stock.setStockNum(sum);
            stock.setUseableNum(sum1);
            doCreatereCheckTask(stock,busiTaskPandian);
        }
    }



    //根据差异生成对应的复盘任务
    private String doCreatereCheckTask(BusiStock busiStock,BusiTaskPandian taskPandian) {

        //生成盘点任务
        String pandianType = taskPandian.getTaskType();
        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_PANDIAN, pandianType);
        BusiPandianCmpre pandian = new BusiPandianCmpre();
        pandian.setTaskNo(taskNo);
        pandian.setAttr1(CommonConstant.PANDIAN_TYPE_FPRW);
        pandian.setAttr2(taskPandian.getTaskNo());
        pandian.setStortypeno(busiStock.getStorTypeNo());
        pandian.setStortypename(busiStock.getStorTypeName());
        pandian.setSupplierCode(busiStock.getSupplierCode());
        pandian.setSupplierName(busiStock.getSupplierName());
        pandian.setGoodsno(busiStock.getMaterialCode());
        pandian.setGoodsname(busiStock.getMaterialName());
        pandian.setGoodsbinno(busiStock.getStorageCode());
        pandian.setBatch(busiStock.getImBatchNo());
        pandian.setStocknum(busiStock.getStockNum().toString());
        pandian.setUnit(busiStock.getUnit());
        pandian.setStoragecode(busiStock.getStorageCode());
        pandian.setStackno(busiStock.getStackNo());
        pandian.setStatus(TASK_DAYPLAN_STATUS_WWC);
        pandian.setPandianType(pandianType);
        pandian.setChkUser(taskPandian.getOperUser());
        pandianCmpreService.save(pandian);
        // 生成盘点任务
        this.generatePandian(pandian, pandianType, taskNo);

        return taskNo;
    }
}
