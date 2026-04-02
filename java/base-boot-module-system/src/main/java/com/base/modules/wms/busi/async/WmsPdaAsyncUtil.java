package com.base.modules.wms.busi.async;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.RedisUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.WmsPdaMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.print.service.IPrintTempService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

@Component
@Slf4j
@Async
public class WmsPdaAsyncUtil {
    @Autowired
    private ISysLogService logService;
    @Autowired
    private WmsPdaMapper wmsPdaMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IBasePdaTaskConfService basePdaTaskConfService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    @Autowired
    private IBasePdaTaskConfSonService basePdaTaskConfSonService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiStockHisService stockHisService;
    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBusiResourcePlanService resourcePlanService;
    @Autowired
    private IBusiCheckLogService checkLogService;
    @Autowired
    private IBusiCheckInfoService checkInfoService;
    @Autowired
    private IBusiTaskGuiweiService guiweiService;
    @Autowired
    private IBusiTaskGuiweiHisService guiweiHisService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseGoodsTransportStorService goodsTransportStorService;
    @Autowired
    private IBusiCheckLogService busiCheckLogService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private IBusiUnnormalService unnormalService;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiCarSeqService carSeqService;
    @Autowired
    private IBusiStockFreezeService stockFreezeService;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiTaskShengjuService taskShangjuService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiPoIService poIService;
    @Autowired
    private IBusiPoHService poHService;
    @Autowired
    private IBusiShouhuoConfirmService shouhuoConfirmService;
    @Autowired
    private IPrintTempService printTempService;
    @Autowired
    private IOtLyTaskService otLyTaskService;
    @Autowired
    private IConfStorTypeService confStorTypeService;
    @Autowired
    private WmsStockUtil wmsStockUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;

    public void fulfillTaskIm(String hisId,BigDecimal storNum,String stockNo,String yuekuId){
        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)){
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }
        if(!"no".equals(taskTypeCheck)){
            try {
                Thread.sleep(5000);
            }catch (Exception e) {
                e.printStackTrace();
            }
        }

        BusiTaskIm yueku = taskImService.getById(yuekuId);

        BusiTaskImHis taskIm = taskImHisService.getById(hisId);
        BusiIm im = imService.getByImNo(taskIm.getLinkNo());
        BusiImInfo imInfo = imInfoService.getByImNoLineItemNo(taskIm.getLinkNo(), taskIm.getLinkLineItemNo());

        // 获取当前任务目标存储类型的 库存类型
        String tarType = taskIm.getTarType();
        ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), tarType, null, null, null, null, null, null, null, null);
        String tarStockType = confStockTye.getStockType();


        BusiTaskIm onlineTask = taskImService.getByTaskNo(taskIm.getTaskNo());
        // 判断当前物料的任务是否全部完成
        log.info("收货任务完成："+onlineTask.getLinkNo()+" 状态："+ onlineTask.getTaskStatus());
        if (TASK_STATUS_YWC.equals(onlineTask.getTaskStatus())){
            // 判断一下当前收货单的任务是否全部完成 更新一下车辆排队表的实际结束时间
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
            qwTaskIm.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
            int count = taskImService.count(qwTaskIm);
            if (count == 0) {
                LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
                qwCar.eq(BusiCarSeq::getLinkNo,taskIm.getLinkNo());
                BusiCarSeq car = carSeqService.getOne(qwCar, false);
                if (car != null) {
                    car.setActLeaveTime(new Date());
                    car.setOrderStatus("已离厂");
                    carSeqService.updateById(car);
                }

                LambdaUpdateWrapper<BusiIm> qwIm = new LambdaUpdateWrapper<>();
                qwIm.eq(BusiIm::getImNo,taskIm.getLinkNo());
                qwIm.set(BusiIm::getStatus,TASK_DAYPLAN_STATUS_YWC);
                imService.update(qwIm);
                log.info("收货任务完成更新入库单状态："+onlineTask.getLinkNo());
                if (imInfo != null) {
                    imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                    imInfoService.updateById(imInfo);
                    // 更新采购订单为完成状态
                    LambdaUpdateWrapper<BusiPoI> upPoi = new LambdaUpdateWrapper<>();
                    upPoi.eq(BusiPoI::getPoNo,imInfo.getAttr5());
                    upPoi.set(BusiPoI::getStatus,TASK_DAYPLAN_STATUS_YWC);
                    poIService.update(upPoi);

                    LambdaUpdateWrapper<BusiPoH> upPoh = new LambdaUpdateWrapper<>();
                    upPoh.eq(BusiPoH::getPoNo,imInfo.getAttr5());
                    upPoh.set(BusiPoH::getStatus,TASK_DAYPLAN_STATUS_YWC);
                    poHService.update(upPoh);
                }
            }

            resourseUseService.generateResourse(taskIm.getWarehouseCode(),taskIm.getTaskNo(),taskIm.getOperUser());
        }

        // 插入历史任务后更新入库详细表的已收数量
        if (imInfo != null) {
            imInfo.setActNum(onlineTask.getCompleteNum());
            imInfo.setYsNum(onlineTask.getCompleteNum());
            imInfo.setWsNum(onlineTask.getTaskNum().subtract(onlineTask.getCompleteNum()));
            imInfoService.updateById(imInfo);
        }

        // 生成盛具资源使用表
        resourseUseService.generateResource(onlineTask);

        BusiTaskIm taskIm2 = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,taskIm2);
        resourseUseService.releaseResourceBin(taskIm2);

        // 查询当前收货单号物料件号下是否有不良品，如果有的话修改检验类型为全检
        QueryWrapper<BusiCheckLog> qwCheckLog = new QueryWrapper<>();
        qwCheckLog.select("SUM(NG_NUM) NG_NUM");
        qwCheckLog.eq("LINK_NO",taskIm.getLinkNo());
        qwCheckLog.eq("LINK_TYPE",taskIm.getLinkType());
        qwCheckLog.eq("material_code",taskIm.getMaterialCode());
        BusiCheckLog checkLog = checkLogService.getOne(qwCheckLog, false);



        // 判断是否需要生成检验任务
        String mianjianType = GOODS_JIANYAN_TYPE_MIANJIAN;
        int isSongjian = 0;
        BigDecimal songjianNum = BigDecimal.ZERO;
        BigDecimal songjianBl = BigDecimal.ZERO;
        if (imInfo != null) {
            mianjianType = imInfo.getMianjianType();
            isSongjian = imInfo.getIsSongjian();
            songjianNum = imInfo.getSongjianNum() != null ? imInfo.getSongjianNum() : BigDecimal.ZERO;
            songjianBl = imInfo.getSongjianBl() != null ? imInfo.getSongjianBl() : BigDecimal.ZERO;
        }

        if (songjianNum.compareTo(BigDecimal.ZERO) == 0){
            songjianNum = songjianBl.divide(new BigDecimal(100),BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(taskIm.getTaskNum());
        }

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
        qwTaskIm.eq(BusiTaskIm::getTaskType,TASK_TYPE_JIANYAN);
        int count = taskImService.count(qwTaskIm);

        BigDecimal decimal = onlineTask.getCompleteNum();

        if (checkLog != null && checkLog.getNgNum().compareTo(BigDecimal.ZERO) > 0){
            if (GOODS_JIANYAN_TYPE_CHOUJIAN.equals(mianjianType)){
                if(decimal.compareTo(songjianNum) >= 0){
                    mianjianType = GOODS_JIANYAN_TYPE_QUANJIAN;
                    isSongjian = 0;
                }
            }
        }

        String prod = sysDictService.queryDictTextByKey(DICT_CODE_LW_PROD, BASE_PROD_LW);

        BusiTaskIm taskIm1 = null;
        if (StringUtils.isBlank(im.getAttr2()) && !BASE_PROD_LW.equals(prod)) {
            if (GOODS_JIANYAN_TYPE_CHOUJIAN.equals(mianjianType)){
                // 抽检任务的话先判断当前已完成的数量是否大于抽检数量如果大于就不在生成抽检任务
                // 通过任务单号,关联行项目号查询历史任务表拿到已完成的数量
                tarStockType = CommonConstant.STOCK_STATUS_JY;
                if (decimal.compareTo(songjianNum) <= 0 || count == 0){
                    if (isSongjian == 1) {
                        tarStockType = CommonConstant.STOCK_STATUS_SJ;
                    }
                    // 抽检任务
                    try {
                        taskIm1 = generateChoujian(taskIm.getTaskNo(),imInfo,songjianNum,songjianBl,tarStockType,storNum,isSongjian);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }else if (GOODS_JIANYAN_TYPE_QUANJIAN.equals(mianjianType)){
                if (isSongjian == 0) {
                    tarStockType = CommonConstant.STOCK_STATUS_JY;
                }else{
                    tarStockType = CommonConstant.STOCK_STATUS_SJ;
                }
                // 全检任务
                try {
                    taskIm1 = generateQuanjian(taskIm.getTaskNo(),imInfo,tarStockType,storNum,isSongjian);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        BusiTaskIm taskIm4 = new BusiTaskIm();
        if (taskIm1 != null && "jianyan".equals(taskIm1.getTaskType())){
            if (yueku != null) {
                taskIm1.setYuekuId(yueku.getId());
                // 通过优先级查询下一个目标存储类型
                taskIm1.setPriority(yueku.getPriority());
                taskIm1.setIsYueku(yueku.getIsYueku());
                taskIm1.setApproUser(yueku.getApproUser());
                taskIm1.setApproTime(yueku.getApproTime());
                taskImService.updateById(taskIm1);
            }
            BeanUtils.copyProperties(taskIm1,taskIm4);
            taskIm4.setAttr4(stockNo);
            taskIm4.setTarType(taskIm1.getSourceType());
            taskIm4.setTarStorage(taskIm1.getSourceStorage());
            taskIm4.setOperUser(taskIm1.getReqUser());
            taskIm4.setTaskType(CommonConstant.TASK_TYPE_NARU);
        }else{
            BeanUtils.copyProperties(taskIm,taskIm4);
        }
        taskIm4.setTaskNum(storNum);

        BaseGoods goods = goodsService.getByGoodsNo(taskIm.getMaterialCode());

        if (BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goods.getGoodsProperty()) || BASE_GOODS_PROPERTY_TYPE.equals(goods.getGoodsProperty())){
            List<BusiTaskIm> taskYuekus = taskImService.getYuekuByGoodsNoBegin(taskIm4.getTaskNo());
            if (taskYuekus != null && taskYuekus.size() > 0) {  // 整托出库物料越库处理
                // 通过优先级查询下一个目标存储类型
                BusiTaskIm yueku1 = taskYuekus.get(0);
                taskIm4.setPriority(yueku1.getPriority());

                for (BusiTaskIm taskYueku : taskYuekus) {
                    // 通过越库任务的关联单号查询对应的出库信息生成发料任务
                    boolean flag1 = false;
                    BigDecimal taskNum = storNum;
                    BigDecimal confirmNum = taskYueku.getConfirmNum() != null ? taskYueku.getConfirmNum() : BigDecimal.ZERO;
                    BigDecimal wqNum = taskYueku.getTaskNum().subtract(confirmNum);
                    BigDecimal tempNum = BigDecimal.ZERO;
                    if (wqNum.compareTo(taskNum) >= 0){
                        tempNum = taskNum;
                        flag1 = true;
                        taskNum = BigDecimal.ZERO;
                    }else{
                        tempNum = wqNum;
                        taskNum = taskNum.subtract(wqNum);
                    }
                    taskYueku.setConfirmNum(confirmNum.add(tempNum));
                    taskImService.updateById(taskYueku);
                    if (flag1){
                        break;
                    }

                }
            }
        }
        String orderType = "";
        if (yueku != null) {
            taskIm4.setYuekuId(yueku.getId());
            // 通过优先级查询下一个目标存储类型
            taskIm4.setPriority(yueku.getPriority());
            taskIm4.setIsYueku(yueku.getIsYueku());
            taskIm4.setApproUser(yueku.getApproUser());
            taskIm4.setApproTime(yueku.getApproTime());
            taskIm4.setLinkType(yueku.getLinkType());
            String linkNo = yueku.getLinkNo();
            BusiOm om = omService.getByOmNo(linkNo);
            if (om != null) {
                orderType = om.getOmType();
            }
        }
        taskIm4.setAttr5(hisId);
        taskIm4.setAttr4(stockNo);
        taskIm.setAttr5(hisId);
        taskIm.setRemark("ywc");

        if (StringUtils.isBlank(orderType)){
            orderType = im.getOrderType();
        }
        // 获取下一存储类型
        String storeType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm4.getTaskType(), goods.getGoodsType(),tarStockType,taskIm4.getPriority(),orderType);
        if (StringUtils.isBlank(storeType)){
            storeType = "300";
        }

        String taskType1 = TASK_TYPE_SHANGJIA;
        String actType = TASK_TYPE_NARU;
        ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storeType, null, null, null, null, null, null, null, null);
        if (confStockTye1 == null){
            log.info(taskIm.getWarehouseCode()+":"+taskIm4.getTaskType()+":"+goods.getGoodsType()+":"+tarStockType+":"+taskIm4.getPriority()+":"+orderType+":未找到目标存储类型");
        }else{
            taskType1 = confStockTye1.getImTaskType();
            actType = confStockTye1.getActType();
        }
        // 生成下一任务
        BusiTaskIm newTaskIm = new BusiTaskIm();
        //如果等于不良品
        if(StringUtils.isNotEmpty(taskIm.getBdtKctype())){
            tarStockType = CommonConstant.STOCK_STATUS_BLP;
            //下一存储类型
            String storeType2 = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm4.getTaskType(), goods.getGoodsType(),tarStockType,taskIm4.getPriority(),"blprk");
            taskIm4.setTarType(storeType2);
            //根据存储类型推荐库位
            LambdaQueryWrapper<BaseBin> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseBin::getGoodsStorTypeNo,storeType2);
            qw.eq(BaseBin::getWarehouseCode,taskIm.getWarehouseCode());
            List<BaseBin> list = binService.list(qw);
            taskIm4.setTarStorage(list.get(0).getBinNo());
        }

        try {
            log.info("开始生成上架任务==》箱号："+taskIm4.getStackNo()+"单号："+taskIm4.getLinkNo());
            if (CommonConstant.TASK_TYPE_NARU.equals(actType) || !"1".equals(taskIm.getIsYueku())){
                newTaskIm = taskImService.generateTaskIm(taskIm4, taskType1, tarStockType);
            }else if (CommonConstant.TASK_TYPE_FALIAO.equals(actType)){
                newTaskIm =  taskImService.generateTaskOm(taskIm4);
            }
            log.info("生成上架任务结束==》箱号："+taskIm4.getStackNo()+"单号："+taskIm4.getLinkNo());
        } catch (Exception e) {
            JSONArray jsonArray = new JSONArray();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("生成上架任务错误",e.getMessage());
            jsonArray.add(jsonObject);
            // 捕获异常并保存到日志表
            logService.saveSFZData(jsonArray,"生成上架任务错误",e.getMessage(),0);
            log.info("生成上架任务错误箱号："+taskIm4.getStackNo()+"单号："+taskIm4.getLinkNo(),e);
        }

        if (taskIm1 != null && TASK_TYPE_JIANYAN.equals(taskIm1.getTaskType())){
            // 检验任务的目标仓位应该就是源仓位
            if (isSongjian != 1){
                taskIm1.setSourceStorage(newTaskIm.getSourceStorage());
                taskIm1.setSourceType(newTaskIm.getSourceType());
                taskIm1.setTarStorage(newTaskIm.getSourceStorage());
                taskIm1.setTarType(newTaskIm.getSourceType());
            }else{
                taskIm1.setSourceStorage(newTaskIm.getTarStorage());
                taskIm1.setSourceType(newTaskIm.getTarType());
                taskIm1.setTarStorage(newTaskIm.getTarStorage());
                taskIm1.setTarType(newTaskIm.getTarType());
            }
            taskIm1.setAttr4(stockNo);
            taskImService.updateById(taskIm1);
        }
        // 生成任务工时计划
        resourcePlanService.generateWorkPlan(newTaskIm);
        resourcePlanService.generateBinPlan(newTaskIm);
        // 生成仓位资源使用表
        resourseUseService.generateResourceBin(newTaskIm);
        // 生成工时资源使用表
        resourseUseService.generateResourse(im.getWarehouseCode(),newTaskIm.getTaskNo(),newTaskIm.getOperUser());
        taskImHisService.updateById(taskIm);
    }


    /**
     * 抽检库存改变
     * @param
     * @param taskNo
     * @param songjianNum
     * @param songjianBl
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public BusiTaskIm generateChoujian(String taskNo,BusiImInfo imInfo,BigDecimal songjianNum,BigDecimal songjianBl,String stockType,BigDecimal storNum,int isSongjian) throws InvocationTargetException, IllegalAccessException {
        BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
        taskIm.setTaskNum(storNum);
        taskIm.setAttr2(songjianNum.intValue()+"");
        // 生成检验任务
        BusiTaskIm taskJianyan = taskImService.generateTaskIm(taskIm,CommonConstant.TASK_TYPE_JIANYAN,stockType);

        // 生成仓位资源使用表
//        resourseUseService.generateResourceBin(taskJianyan);

        if (isSongjian == 1) {
            taskJianyan.setSongjianFlag("1");
            taskImService.updateById(taskJianyan);
        }
        // 生成工时资源使用表
        resourseUseService.generateResourse(taskJianyan.getWarehouseCode(),taskJianyan.getTaskNo(),taskJianyan.getOperUser());
        // 生成检验任务工时计划表
        resourcePlanService.generateWorkPlan(taskJianyan);
        // 判断是否需要送检，不送检的话目标仓位和目标类型需要使用上一个任务的

        taskNo = taskJianyan.getTaskNo();
        return taskJianyan;
    }

    /**
     * 全检库存改变
     * @param
     * @param taskNo
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public BusiTaskIm generateQuanjian(String taskNo,BusiImInfo imInfo,String stockType,BigDecimal storNum,int isSongjian) throws InvocationTargetException, IllegalAccessException {
        BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
        taskIm.setTaskNum(storNum);
        taskIm.setAttr2(storNum.intValue() + "");
        // 生成检验任务
        BusiTaskIm taskJianyan = taskImService.generateTaskIm(taskIm,CommonConstant.TASK_TYPE_JIANYAN,stockType);
        if (isSongjian == 1) {
            taskJianyan.setSongjianFlag("1");
            taskImService.updateById(taskJianyan);
        }
        // 生成工时资源使用表
        resourseUseService.generateResourse(taskJianyan.getWarehouseCode(),taskJianyan.getTaskNo(),taskJianyan.getOperUser());
        // 生成检验任务工时计划表
        resourcePlanService.generateWorkPlan(taskJianyan);
        return taskJianyan;
    }

    /**
     * 库存移库时更新相关连的任务
     * @param warehouseCode
     * @param sourceStorage
     * @param stackNo
     * @param materialCode
     * @param supplierCode
     */
    public void updateLinkTask(String warehouseCode, String sourceStorage, String stackNo, String materialCode, String supplierCode,BigDecimal taskNum) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
        qwTaskfl.eq(BusiTaskIm::getWarehouseCode,warehouseCode);
        qwTaskfl.eq(BusiTaskIm::getSourceStorage,sourceStorage);
        qwTaskfl.eq(BusiTaskIm::getStackNo,stackNo);
        qwTaskfl.eq(BusiTaskIm::getMaterialCode,materialCode);
        qwTaskfl.eq(BusiTaskIm::getSupplierCode,supplierCode);
        qwTaskfl.in(BusiTaskIm::getTaskType, TASK_TYPE_PEISONG, TASK_TYPE_SHANGJIA);
        qwTaskfl.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
        List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
        for (BusiTaskIm sj : flTaskIms) {

            BigDecimal big = sj.getTaskNum();
            if (taskNum.compareTo(big) >= 0){
                sj.setTaskNum(BigDecimal.ZERO);
                sj.setOperTime(new Date());
                String remark = sj.getRemark();
                if (StringUtils.isBlank(remark)){
                    remark = String.format("发料占用数量：%s",big);
                }else{
                    remark = remark + ";" + String.format("发料占用数量：%s",big);
                }
                sj.setRemark(remark);
                sj.setAttr2(big.intValue()+"");
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(sj);
            }else{
                String remark = sj.getRemark();
                if (StringUtils.isBlank(remark)){
                    remark = String.format("发料占用数量：%s",taskNum);
                }else{
                    remark = remark + ";" + String.format("发料占用数量：%s",taskNum);
                }
                sj.setRemark(remark);
                sj.setAttr2(big.intValue()+"");
                sj.setTaskNum(big.subtract(taskNum));
            }
            taskImService.updateById(sj);
        }
    }

    public void updateLinkTask1(BusiTaskIm taskIm1) {
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getWarehouseCode,taskIm1.getWarehouseCode());
        qwTask.eq(BusiTaskIm::getStackNo,taskIm1.getStackNo());
        qwTask.notIn(BusiTaskIm::getTaskType,TASK_TYPE_NARU,TASK_TYPE_JIANYAN,TASK_TYPE_SHANGJIA);
        qwTask.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
        List<BusiTaskIm> taskIms = taskImService.list(qwTask);
        Map<String, List<BusiTaskIm>> listMap = taskIms.stream().collect(Collectors.groupingBy(BusiTaskIm::getAttr4, Collectors.toList()));
        for (Map.Entry<String, List<BusiTaskIm>> entry : listMap.entrySet()) {
            List<BusiTaskIm> value = entry.getValue();
            String attr4 = entry.getKey();
            List<BusiStockWv> sotckNos = stockWvService.getByUnique(attr4);
            if (!CollectionUtils.isEmpty(sotckNos)) {
                BusiStockWv stockWv1 = sotckNos.get(0);
                stockService.saveFkc(attr4,stockWv1.getStockNum(),taskIm1.getLinkNo());
                attr4 = wmsStockUtil.generateStockZKC(stockWv1,taskIm1.getTarType(),taskIm1.getTarStorage());
            }
            for (BusiTaskIm taskIm : value) {
                taskIm.setAttr4(attr4);
                taskIm.setSourceType(taskIm1.getTarType());
                taskIm.setSourceStorage(taskIm1.getTarStorage());
                taskImService.updateById(taskIm);
            }
        }

    }

    public void changeBaseGoodsCarType(List<BaseBomChildren> bomcs){
        for (BaseBomChildren bomc : bomcs) {
            try{
                String carType= bomc.getMotherNo1().substring(2,4);
                wmsBuisUtil.changeBaseGoodsCarType(bomc.getSonNo1(),carType);
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}
