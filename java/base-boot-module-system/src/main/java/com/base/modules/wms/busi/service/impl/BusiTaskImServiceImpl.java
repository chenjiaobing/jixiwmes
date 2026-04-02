package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysUserService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiTaskImMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.BusiTaskImVo;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantHL.*;

/**
 * @Description: 任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiTaskImServiceImpl extends ServiceImpl<BusiTaskImMapper, BusiTaskIm> implements IBusiTaskImService {

    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private BusiTaskImMapper taskImMapper;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiCarSeqService carSeqService;
    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBusiResourcePlanService resourcePlanService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    IBusiUnnormalService unnormalService;
    @Autowired
    IBusiUnnaomalDealService unnaomalDealService;
    @Autowired
    private IBaseYukuConfService yukuConfService;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseCheckitemService checkitemService;
    @Autowired
    private IBaseCheckDescService checkDescService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private BusiTaskImMapper busiTaskImMapper;
    @Autowired
    private IOtLyTaskService otLyTaskService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private ILWWmsPdaService wmsPdaService;

    @Autowired
    private BusiImInfoServiceImpl busiImInfoService;

    @Autowired
    private BusiOmServiceImpl busiOmService;

    @Autowired
    private ISysDictService dictService;
    @Autowired
    private IBusiImBoxService busiImBoxService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisServeic;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;

    /**
     *
     * @param taskIm 当前任务
     * @param taskType 下一任务类型
     * @param stockType
     * @return
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Override
    public BusiTaskIm generateTaskIm(BusiTaskIm taskIm,String taskType,String stockType){
        BusiTaskIm newTaskIm = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,newTaskIm);
        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);
        newTaskIm.setTaskStatus(null);
        String materialCode = taskIm.getMaterialCode();
        // 获取基础物料信息
        LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
        qw1.eq(BaseGoods::getMaterialCode,materialCode);
        BaseGoods goods = goodsService.getOne(qw1);
        // 获取入库信息
        LambdaQueryWrapper<BusiIm> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiIm::getImNo,taskIm.getLinkNo());
        BusiIm im = imService.getOne(qw2);
        String goodsType = goods.getGoodsType();
        String warehouseCode = taskIm.getWarehouseCode();
        // 获取下一任务存储类型
        String storeType ="";
        if(StringUtils.isNotEmpty(taskIm.getBdtKctype())){
            if(STOCK_STATUS_BLP.equals(taskIm.getBdtKctype())){
                //storeType = "1700";
                storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),"blprk");
                if (StringUtils.isBlank(storeType)){
                    log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":blprk:未找到对应存储类型！");
                }
            }else {
                storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),im.getOrderType());
                if (StringUtils.isBlank(storeType)){
                    log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":"+im.getOrderType()+":未找到对应存储类型！");
                }
            }
        }else {
            storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),im.getOrderType());
            if (StringUtils.isBlank(storeType)){
                log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":"+im.getOrderType()+":未找到对应存储类型！");
            }
        }
        if (StringUtils.isBlank(storeType)){
            storeType = "300";
        }

        ConfStorType confStorType = wmsRedisUtil.queryStorType(storeType,warehouseCode);
        if (confStorType != null && !TASK_TYPE_JIANYAN.equals(taskType)) {
            String actType = confStorType.getActType();
            if (TASK_TYPE_NARU.equals(actType)){
                taskType = confStorType.getImTaskType();
            }
        }

        // 获取工时
        BigDecimal workTime = null;
        BaseWorkTime baseWorkTime = null;
        BigDecimal standardHour = BigDecimal.ONE;
        try {
            workTime = imService.getWorkTime(taskIm.getTaskNum(), taskIm.getMaterialCode(), im.getWarehouseCode(),taskType);
            baseWorkTime = wmsRedisUtil.queryWorkTime(materialCode, goodsType, taskType);
            if (baseWorkTime != null) {
                standardHour = baseWorkTime.getStandardHour();
            }
        } catch (Exception e) {
            log.info("未找到工时配置！");
        }

        String lineItemNo = imService.generateTaskLineItemNo(im.getImNo(),taskIm.getLinkType());
        long start = System.currentTimeMillis();
        log.info("开始推荐仓位==》"+start);
        String binNo = "";
        String binType = "";
        if (wmsCheckUtil.getProdLw()) {
            List<BusiTaskIm> taskImList = new ArrayList<>();
            //Oracle：TOP
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                List<BusiTaskIm> taskImO = busiTaskImMapper.getTaskImO(taskIm.getMaterialCode(), taskIm.getWarehouseCode(), taskType, TASK_STATUS_YWC);
                taskImList.addAll(taskImO);
            }else {
                QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
                qwTaskIm.select(" TOP 1 * ");
                qwTaskIm.eq("material_code",taskIm.getMaterialCode());
                qwTaskIm.eq("warehouse_code",taskIm.getWarehouseCode());
                qwTaskIm.eq("task_type",taskType);
                qwTaskIm.eq("task_status",TASK_STATUS_YWC);
                qwTaskIm.ne("tar_storage","");
                qwTaskIm.orderByDesc("update_time");
                List<BusiTaskIm> list = taskImService.list(qwTaskIm);
                taskImList.addAll(list);
            }
            if (taskImList != null && taskImList.size() > 0) {
                BusiTaskIm taskIm1 = taskImList.get(0);
                //不推荐储位
                if (!TASK_TYPE_NARU.equals(taskType)) {
                    binNo = taskIm1.getTarStorage();
                }
            }
        }else{
            if (wmsCheckUtil.getProdHL()){
                //下一任务类型是上架才填充（shangjia）
                if (taskType.equals(TASK_TYPE_SHANGJIA)){
                    List<BusiImInfo> list = busiImInfoService.lambdaQuery().eq(BusiImInfo::getImNo, im.getImNo()).list();
                    list = list.stream().filter(item->item.getMaterialCode().equals(taskIm.getMaterialCode())).collect(Collectors.toList());
                    String baseBinType = list !=null && list.size() > 0 && list.get(0).getImBinType()!=null && list.get(0).getImBinType() !="" ? list.get(0).getImBinType() : "H";
                    //请求任务号：1：正常分配库位，2：只分配二巷道库位
                    String reqCode = im.getAttr3();
                    if (StringUtil.isNotEmpty(reqCode) && "2".equals(reqCode)){
                        reqCode = "2";
                    }
                    long startBinNo = System.currentTimeMillis();
                    //TODO 如果没找到仓位
                    binNo = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, storeType,materialCode,taskIm.getSupplierCode(),null,baseBinType,reqCode,goods.getAbc(),String.valueOf(newTaskIm.getTaskNum()));
                    if (StringUtil.isEmpty(binNo)){
                        log.info("--------------未找到储位--------------");
                        return null;
                    }
                    long endBinNo = System.currentTimeMillis();
                    log.info("推荐储位-耗时:"+(endBinNo-startBinNo) + " 单号:"+im.getImNo());
                    if (StringUtils.isNotEmpty(baseBinType)){
                        if (TASK_BIN_M.equals(baseBinType)){
                            storeType = TASK_400;
                            binNo = TASK_BIN_M_M001;
                        }else if (TASK_BIN_L.equals(baseBinType)){
                            storeType = TASK_500;
                            binNo = TASK_BIN_L_L001;
                        }else if (TASK_BIN_Z.equals(baseBinType)){
                            storeType = TASK_700;
                            binNo = TASK_BIN_Z_Z001;
                        }
                    }
                    //HL 起始位置
                    newTaskIm.setAttr6(im.getPositionFrom());
                    newTaskIm.setSourceStorage(im.getPositionFrom());
                    newTaskIm.setUseType(TASK_TY_1);
                    //HL 起始类型
                    newTaskIm.setAttr7("S");
                    //HL 目的类型（分配仓位的库位类型binType）
                    newTaskIm.setAttr8(list !=null && list.size() > 0 && list.get(0).getImBinType()!=null && list.get(0).getImBinType() !="" ? list.get(0).getImBinType() : TASK_BIN_H);
                    //HL 码垛口
                    newTaskIm.setAttr9(list !=null && list.size() > 0 ? list.get(0).getImCrenel() : "自动口");
                    //HL 设备
                    if (StringUtils.isNotEmpty(newTaskIm.getAttr8()) && newTaskIm.getAttr8().equals(TASK_BIN_H) && StringUtils.isNotEmpty(binNo)){
                        String substring = binNo.substring(0, 3);
                        if (substring.equals("001") || substring.equals("002")){
                            newTaskIm.setEquipmentcode("SC1");
                        }if (substring.equals("003") || substring.equals("004")){
                            newTaskIm.setEquipmentcode("SC2");
                        }if (substring.equals("005") || substring.equals("006")){
                            newTaskIm.setEquipmentcode("SC3");
                        }
                    }
                }
            }else {
                binNo = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, storeType,materialCode,taskIm.getSupplierCode(),null,null,null,null,null);
            }
        }
        long end = System.currentTimeMillis();
        log.info("结束推荐仓位==》"+end);
        log.info("结束推荐仓位耗时==》"+(start-end));
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,taskType);
        newTaskIm.setTaskNo(code);
        newTaskIm.setTaskType(taskType);
        newTaskIm.setSourceType(taskIm.getTarType());
        if (wmsCheckUtil.getProdHL()){
            newTaskIm.setSourceStorage(im.getPositionFrom());
        }else {
            newTaskIm.setSourceStorage(taskIm.getTarStorage());
        }
        newTaskIm.setTarType(storeType);
        newTaskIm.setTarStorage(binNo);
//        newTaskIm.setTaskNum(taskIm.getTaskNum());
        newTaskIm.setCompleteNum(BigDecimal.ZERO);
        newTaskIm.setReqUser(taskIm.getOperUser());
        newTaskIm.setReqTime(new Date());

        String operUser = null;
        try {
            operUser = imService.getOperUser(new Date(), taskIm.getWorkClass(), taskType, taskIm.getLinkNo(), materialCode, taskIm.getPriority(),workTime,newTaskIm.getWarehouseCode(),newTaskIm.getTarStorage(),newTaskIm.getSupplierCode());
        } catch (Exception e) {
            operUser = USER_DATA_AUTH_ADMIN;
            log.info("未找到操作人！");
        }

        newTaskIm.setOperUser(operUser);
        newTaskIm.setStandardHour(standardHour);
        newTaskIm.setLimitHour(workTime);
        newTaskIm.setLineItemNo(lineItemNo);
        newTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        newTaskIm.setFileId(null);
        newTaskIm.setRemark(null);
        newTaskIm.setLinkId(taskIm.getAttr5());
        taskImService.save(newTaskIm);
        generateJianyanByTaskHisId(newTaskIm.getId());
        return newTaskIm;
    }
    /**
     *
     * @param taskIm 当前任务
     * @param taskType 下一任务类型
     * @param stockType
     * @return
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Override
    public BusiTaskIm generateTaskImLw(BaseGoods goods,BusiIm im,BusiTaskIm taskIm,String taskType,String stockType){
        BusiTaskIm newTaskIm = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,newTaskIm);
        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);
        newTaskIm.setTaskStatus(null);
        String materialCode = taskIm.getMaterialCode();
        // 获取基础物料信息
        // 获取入库信息
        String goodsType = goods.getGoodsType();
        String warehouseCode = taskIm.getWarehouseCode();
        // 获取下一任务存储类型
        String storeType ="";
        if(StringUtils.isNotEmpty(taskIm.getBdtKctype())){
            if(STOCK_STATUS_BLP.equals(taskIm.getBdtKctype())){
                //storeType = "1700";
                storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),"blprk");
                if (StringUtils.isBlank(storeType)){
                    log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":blprk:未找到对应存储类型！");
                }
            }else {
                storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),im.getOrderType());
                if (StringUtils.isBlank(storeType)){
                    log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":"+im.getOrderType()+":未找到对应存储类型！");
                }
            }
        }else {
            storeType = imService.getWhStrategy(warehouseCode, taskIm.getTaskType(), goodsType,stockType,taskIm.getPriority(),im.getOrderType());
            if (StringUtils.isBlank(storeType)){
                log.info(warehouseCode+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.getPriority()+":"+im.getOrderType()+":未找到对应存储类型！");
            }
        }
        if (StringUtils.isBlank(storeType)){
            storeType = "300";
        }

        ConfStorType confStorType = wmsRedisUtil.queryStorType(storeType,warehouseCode);
        if (confStorType != null && !TASK_TYPE_JIANYAN.equals(taskType)) {
            String actType = confStorType.getActType();
            if (TASK_TYPE_NARU.equals(actType)){
                taskType = confStorType.getImTaskType();
            }
        }

        // 获取工时
        BigDecimal workTime = BigDecimal.ONE;
        BigDecimal standardHour = BigDecimal.ONE;

        String lineItemNo = imService.generateTaskLineItemNo(im.getImNo(),taskIm.getLinkType());
        String binNo = "";
        String binType = "";
        if (wmsCheckUtil.getProdLw()) {
            List<BusiTaskIm> taskImList = new ArrayList<>();
            //Oracle：TOP
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                List<BusiTaskIm> taskImO = busiTaskImMapper.getTaskImO(taskIm.getMaterialCode(), taskIm.getWarehouseCode(), taskType, TASK_STATUS_YWC);
                taskImList.addAll(taskImO);
            }else {
                QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
                qwTaskIm.select(" TOP 1 * ");
                qwTaskIm.eq("material_code",taskIm.getMaterialCode());
                qwTaskIm.eq("warehouse_code",taskIm.getWarehouseCode());
                qwTaskIm.eq("task_type",taskType);
                qwTaskIm.eq("task_status",TASK_STATUS_YWC);
                qwTaskIm.ne("tar_storage","");
                qwTaskIm.orderByDesc("update_time");
                List<BusiTaskIm> list = taskImService.list(qwTaskIm);
                taskImList.addAll(list);
            }
            if (taskImList != null && taskImList.size() > 0) {
                BusiTaskIm taskIm1 = taskImList.get(0);
                //不推荐储位
                if (!TASK_TYPE_NARU.equals(taskType)) {
                    binNo = taskIm1.getTarStorage();
                }
            }
        }else{
            if (wmsCheckUtil.getProdHL()){
                //下一任务类型是上架才填充（shangjia）
                if (taskType.equals(TASK_TYPE_SHANGJIA)){
                    List<BusiImInfo> list = busiImInfoService.lambdaQuery().eq(BusiImInfo::getImNo, im.getImNo()).list();
                    list = list.stream().filter(item->item.getMaterialCode().equals(taskIm.getMaterialCode())).collect(Collectors.toList());
                    String baseBinType = list !=null && list.size() > 0 && list.get(0).getImBinType()!=null && list.get(0).getImBinType() !="" ? list.get(0).getImBinType() : "H";
                    //请求任务号：1：正常分配库位，2：只分配二巷道库位
                    String reqCode = im.getAttr3();
                    if (StringUtil.isNotEmpty(reqCode) && "2".equals(reqCode)){
                        reqCode = "2";
                    }
                    //TODO 如果没找到仓位
                    binNo = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, storeType,materialCode,taskIm.getSupplierCode(),null,baseBinType,reqCode,goods.getAbc(),String.valueOf(newTaskIm.getTaskNum()));
                    if (StringUtil.isEmpty(binNo)){
                        log.info("--------------未找到储位--------------");
                        return null;
                    }
                    if (StringUtils.isNotEmpty(baseBinType)){
                        if (TASK_BIN_M.equals(baseBinType)){
                            storeType = TASK_400;
                            binNo = TASK_BIN_M_M001;
                        }else if (TASK_BIN_L.equals(baseBinType)){
                            storeType = TASK_500;
                            binNo = TASK_BIN_L_L001;
                        }else if (TASK_BIN_Z.equals(baseBinType)){
                            storeType = TASK_700;
                            binNo = TASK_BIN_Z_Z001;
                        }
                    }
                    //HL 起始位置
                    newTaskIm.setAttr6(im.getPositionFrom());
                    newTaskIm.setSourceStorage(im.getPositionFrom());
                    newTaskIm.setUseType(TASK_TY_1);
                    //HL 起始类型
                    newTaskIm.setAttr7("S");
                    //HL 目的类型（分配仓位的库位类型binType）
                    newTaskIm.setAttr8(list !=null && list.size() > 0 && list.get(0).getImBinType()!=null && list.get(0).getImBinType() !="" ? list.get(0).getImBinType() : TASK_BIN_H);
                    //HL 码垛口
                    newTaskIm.setAttr9(list !=null && list.size() > 0 ? list.get(0).getImCrenel() : "自动口");
                    //HL 设备
                    if (StringUtils.isNotEmpty(newTaskIm.getAttr8()) && newTaskIm.getAttr8().equals(TASK_BIN_H) && StringUtils.isNotEmpty(binNo)){
                        String substring = binNo.substring(0, 3);
                        if (substring.equals("001") || substring.equals("002")){
                            newTaskIm.setEquipmentcode("SC1");
                        }if (substring.equals("003") || substring.equals("004")){
                            newTaskIm.setEquipmentcode("SC2");
                        }if (substring.equals("005") || substring.equals("006")){
                            newTaskIm.setEquipmentcode("SC3");
                        }
                    }
                }
            }else {
                binNo = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, storeType,materialCode,taskIm.getSupplierCode(),null,null,null,null,null);
            }
        }
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,taskType);
        newTaskIm.setTaskNo(code);
        newTaskIm.setTaskType(taskType);
        newTaskIm.setSourceType(taskIm.getTarType());
        if (wmsCheckUtil.getProdHL()){
            newTaskIm.setSourceStorage(im.getPositionFrom());
        }else {
            newTaskIm.setSourceStorage(taskIm.getTarStorage());
        }
        newTaskIm.setTarType(storeType);
        newTaskIm.setTarStorage(binNo);
        newTaskIm.setCompleteNum(BigDecimal.ZERO);
        newTaskIm.setReqUser(taskIm.getOperUser());
        newTaskIm.setReqTime(new Date());
        String operUser = USER_DATA_AUTH_ADMIN;
        newTaskIm.setOperUser(operUser);
        newTaskIm.setStandardHour(standardHour);
        newTaskIm.setLimitHour(workTime);
        newTaskIm.setLineItemNo(lineItemNo);
        newTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        newTaskIm.setFileId(null);
        newTaskIm.setRemark(null);
        newTaskIm.setLinkId(taskIm.getAttr5());
        taskImService.save(newTaskIm);
        return newTaskIm;
    }


    /**
     *
     * @param taskIm 当前任务
     * @param taskType 下一任务类型
     * @param stockType
     * @return
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Override
    public BusiTaskIm generateTaskJianyan(BusiTaskIm taskIm,String taskType,String stockType){

        BusiTaskIm newTaskIm = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,newTaskIm);

        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);
        newTaskIm.setTaskStatus(null);

        String materialCode = taskIm.getMaterialCode();

        // 获取基础物料信息
        LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
        qw1.eq(BaseGoods::getMaterialCode,materialCode);
        BaseGoods goods = goodsService.getOne(qw1);

        // 获取入库信息
        LambdaQueryWrapper<BusiIm> qw2 = new LambdaQueryWrapper<>();
        qw2.eq(BusiIm::getImNo,taskIm.getLinkNo());
        BusiIm im = imService.getOne(qw2);

        String goodsType = goods.getGoodsType();

        // 获取工时
        BigDecimal workTime = imService.getWorkTime(taskIm.getTaskNum(), taskIm.getMaterialCode(), im.getWarehouseCode(),taskType);

        BaseWorkTime baseWorkTime = wmsRedisUtil.queryWorkTime(materialCode, goodsType, taskType);
        String lineItemNo = imService.generateTaskLineItemNo(im.getImNo(),taskIm.getLinkType());

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,taskType);
        newTaskIm.setTaskNo(code);
        newTaskIm.setTaskType(taskType);
        newTaskIm.setSourceType(taskIm.getTarType());
        newTaskIm.setSourceStorage(taskIm.getTarStorage());
        newTaskIm.setTarType(taskIm.getTarType());
        newTaskIm.setTarStorage(taskIm.getTarStorage());
        newTaskIm.setTaskNum(taskIm.getCompleteNum());
        newTaskIm.setCompleteNum(BigDecimal.ZERO);
        newTaskIm.setReqUser(taskIm.getOperUser());
        newTaskIm.setReqTime(new Date());
        newTaskIm.setAttr2(taskIm.getCompleteNum().intValue()+"");

        String operUser = imService.getOperUser(new Date(), taskIm.getWorkClass(), taskType, taskIm.getLinkNo(), materialCode, taskIm.getPriority(),workTime,newTaskIm.getWarehouseCode(),newTaskIm.getTarStorage(),newTaskIm.getSupplierCode());

        newTaskIm.setOperUser(operUser);
        newTaskIm.setStandardHour(baseWorkTime.getStandardHour());
        newTaskIm.setLimitHour(workTime);
        newTaskIm.setLineItemNo(lineItemNo);
        newTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        newTaskIm.setFileId(null);
        newTaskIm.setRemark(null);
        newTaskIm.setLinkId(taskIm.getId());
        taskImService.save(newTaskIm);
        return newTaskIm;
    }

    @Override
    public BusiTaskIm generateTaskOm(BusiTaskIm taskIm) throws InvocationTargetException, IllegalAccessException {

        BusiTaskIm newTaskIm = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,newTaskIm);

        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);
        newTaskIm.setTaskStatus(null);
        newTaskIm.setAttr3(null);
        newTaskIm.setAttr2(null);
        BusiOm om = null;
        if (StringUtils.isNotBlank(taskIm.getYuekuId())) {
            String yuekuId = taskIm.getYuekuId();
            BusiTaskIm yueku = taskImService.getById(yuekuId);
            String linkNo = yueku.getLinkNo();
            om = omService.getByOmNo(linkNo);
        }else{
            om = omService.getByOmNo(taskIm.getLinkNo());
        }
        String warehouseCode = om.getWarehouseCode();

        // 获取入库详细信息
        String materialCode = taskIm.getMaterialCode();

        // 获取基础物料信息
        LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
        qw1.eq(BaseGoods::getMaterialCode,materialCode);
        BaseGoods goods = goodsService.getOne(qw1);
        ConfStorType sourceConfStockTye = wmsRedisUtil.queryStorType(taskIm.getTarType(), warehouseCode);
        String sourceStock = sourceConfStockTye.getStockType();

        // 查询出库信息中的上线时间判断优先级
        Date endTime = om.getEndTime();
        int diffHour = DateUtil.diffHour(now(), endTime);
        LambdaQueryWrapper<BaseYukuConf> qwYueku = new LambdaQueryWrapper<>();
        qwYueku.ge(BaseYukuConf::getMaxTime,diffHour);
        qwYueku.le(BaseYukuConf::getMinTime,diffHour);
        BaseYukuConf yukuConf = yukuConfService.getOne(qwYueku, false);
        String priority = taskIm.getPriority();
        if (yukuConf != null) {
            priority = yukuConf.getPriority();
        }
        // 获取存储类型方法
        String tarStorType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm.getTaskType(), goods.getGoodsType(),sourceStock,priority,taskIm.getLinkType());

        ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);

        // 下一个库存类
        String omTaskType = null;
        if (tarConfStockTye != null) {
            if (StringUtils.isNotBlank(taskIm.getYuekuId())) {
                omTaskType = tarConfStockTye.getImTaskType();
            }else{
                omTaskType = tarConfStockTye.getOmTaskType();
            }
        }else{
            omTaskType = TASK_TYPE_FALIAO;
        }

        // 获取工时
        BigDecimal workTime = imService.getWorkTime(taskIm.getTaskNum(), materialCode, warehouseCode,omTaskType);

        BaseWorkTime baseWorkTime = wmsRedisUtil.queryWorkTime(materialCode, goods.getGoodsType(), omTaskType);
        String binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType,materialCode,taskIm.getSupplierCode(),null,null,null);
        if (StringUtils.isBlank(binNo)) {
            // 获取仓位方法
            binNo = imService.getOmBinNo(warehouseCode, tarStorType);

            if (StringUtils.isBlank(binNo)){
                binNo = "";
                log.info("存储类型："+tarStorType+"未找到对应仓位！");
            }
        }

        String lineItemNo = imService.generateTaskLineItemNo(taskIm.getLinkNo(),taskIm.getLinkType());

        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,omTaskType);
        newTaskIm.setTaskNo(code);
        newTaskIm.setTaskType(omTaskType);
        newTaskIm.setSourceType(taskIm.getTarType());
        newTaskIm.setSourceStorage(taskIm.getTarStorage());
        newTaskIm.setTarType(tarStorType);
        newTaskIm.setTarStorage(binNo);
        if(taskIm.getCompleteNum() != null){
            newTaskIm.setTaskNum(taskIm.getCompleteNum());
        }else if(taskIm.getTaskNum() != null){
            newTaskIm.setTaskNum(taskIm.getTaskNum());
        }

        newTaskIm.setCompleteNum(BigDecimal.ZERO);
        newTaskIm.setReqUser(taskIm.getOperUser());
        newTaskIm.setReqTime(new Date());
        newTaskIm.setOperUser(imService.getOperUser(new Date(),taskIm.getWorkClass(),omTaskType,taskIm.getLinkNo(),materialCode,taskIm.getPriority(),workTime,newTaskIm.getWarehouseCode(),newTaskIm.getTarStorage(),newTaskIm.getSupplierCode()));
        newTaskIm.setStandardHour(baseWorkTime.getStandardHour());
        newTaskIm.setLimitHour(workTime);
        if (TASK_TYPE_SHANGXIAN.equals(omTaskType)) {
            newTaskIm.setTaskStatus(TASK_STATUS_DSX);
            newTaskIm.setAttr1("1");
        }else{
            newTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        }
        newTaskIm.setLineItemNo(lineItemNo);
        newTaskIm.setFileId(null);
        newTaskIm.setIsUnnormal(0);
        newTaskIm.setRemark(null);
        newTaskIm.setLinkId(taskIm.getAttr5());
        newTaskIm.setPriority(priority);
        newTaskIm.setApproTime(om.getEndTime());

        taskImService.save(newTaskIm);
        generateJianyanByTaskHisId(newTaskIm.getId());
        return newTaskIm;
    }

    @Override
    public BusiTaskIm generateTaskOm(BusiStock stock,String workNo,BusiTaskIm yueku) throws InvocationTargetException, IllegalAccessException {

        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BusiOm om = omService.getByOmNo(yueku.getLinkNo());
        String warehouseCode = om.getWarehouseCode();
        BaseYukuConf conf = yukuConfService.getYukuConf(yueku.getLinkNo());
        if (conf != null) {
            yueku.setPriority(conf.getPriority());
            taskImService.updateById(yueku);
        }

        BusiTaskIm newTaskIm = new BusiTaskIm();
        BeanUtils.copyProperties(yueku,newTaskIm);

        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);
        newTaskIm.setTaskStatus(null);
        newTaskIm.setAttr3(null);
        // 获取入库详细信息
        String materialCode = stock.getMaterialCode();

        // 获取基础物料信息
        LambdaQueryWrapper<BaseGoods> qw1 = new LambdaQueryWrapper<>();
        qw1.eq(BaseGoods::getMaterialCode,materialCode);
        BaseGoods goods = goodsService.getOne(qw1);


        String sourceType = stock.getStorTypeNo(); // 源
        ConfStorType sourceConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, sourceType, null, null, null, null, null, null, null, null);
        String sourceStock = stock.getStorageType();
        String omTaskType1 = sourceConfStockTye.getOmTaskType();

        // 获取存储类型方法
        String tarStorType = imService.getWhStrategy(warehouseCode, omTaskType1, goods.getGoodsType(),sourceStock,yueku.getPriority(),om.getOmType());

        ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, tarStorType, null, null, null, null, null, null, null, null);
        if (tarConfStockTye == null){
            throw new JeecgBootException(String.format("S017(01):%s:%s:%s:%s:%s:%s:未找到标识点存储类型",warehouseCode,omTaskType1,goods.getGoodsType(),sourceStock,yueku.getPriority(),om.getOmType()));
        }
        // 下一个库存类
        String omTaskType = tarConfStockTye.getOmTaskType();

        // 获取工时
        BigDecimal workTime = imService.getWorkTime(stock.getStockNum(), materialCode, warehouseCode,omTaskType);

        BaseWorkTime baseWorkTime = wmsRedisUtil.queryWorkTime(materialCode, goods.getGoodsType(), omTaskType);
        String binNo = wmsGoodsUtil.getFixedBinNogiSup(warehouseCode, tarStorType,materialCode,stock.getSupplierCode(),null,null,null);
        if (StringUtils.isBlank(binNo)) {
            // 获取仓位方法
            binNo = imService.getOmBinNo(warehouseCode, tarStorType);

            if (StringUtils.isBlank(binNo)){
                binNo = "";
                log.info("存储类型："+tarStorType+"未找到对应仓位！");
            }
        }

        String lineItemNo = imService.generateTaskLineItemNo(yueku.getLinkNo(),yueku.getLinkType());

        newTaskIm.setId(null);
        newTaskIm.setCreateBy(null);
        newTaskIm.setCreateTime(null);
        newTaskIm.setUpdateBy(null);
        newTaskIm.setUpdateTime(null);

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,omTaskType);
        newTaskIm.setTaskNo(code);
        newTaskIm.setTaskType(omTaskType);
        newTaskIm.setMaterialCode(stock.getMaterialCode());
        newTaskIm.setSupplierCode(stock.getSupplierCode());
        newTaskIm.setSupplierName(stock.getSupplierName());
        newTaskIm.setSourceType(stock.getStorTypeNo());
        newTaskIm.setSourceStorage(stock.getStorageCode());
        newTaskIm.setTarType(tarStorType);
        newTaskIm.setTarStorage(binNo);
        newTaskIm.setProduceBatchNo(stock.getProduceBatchNo());
        newTaskIm.setImGoodsType(stock.getUseType());
        newTaskIm.setImDate(stock.getImDate());
        newTaskIm.setImBatchNo(stock.getImBatchNo());
        newTaskIm.setFxFlag(stock.getFxFlag());
        newTaskIm.setTaskNum(stock.getStockNum());
        newTaskIm.setCompleteNum(BigDecimal.ZERO);
        newTaskIm.setReqUser(login.getWorkNo());
        newTaskIm.setReqTime(new Date());
        newTaskIm.setOperUser(imService.getOperUser(new Date(),WmsUtil.getBc(new Date()),omTaskType,stock.getUniqueNo(),materialCode,yueku.getPriority(),workTime,newTaskIm.getWarehouseCode(),newTaskIm.getTarStorage(),newTaskIm.getSupplierCode()));
        newTaskIm.setStandardHour(baseWorkTime.getStandardHour());
        newTaskIm.setLimitHour(workTime);
        newTaskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        newTaskIm.setLineItemNo(lineItemNo);
        newTaskIm.setFileId(null);
        newTaskIm.setRemark(null);
        newTaskIm.setStackNo(stock.getStackNo());
        newTaskIm.setLinkId("");
        newTaskIm.setAttr4(stock.getUniqueNo());
        taskImService.save(newTaskIm);
        return newTaskIm;
    }

    /**
     * 通用 完成任务 特殊的单独处理
     * @param taskIm
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */

    @Override
    public BusiTaskIm fulfilTask(BusiTaskIm taskIm,String stackNo) throws InvocationTargetException, IllegalAccessException {

        BusiTaskIm taskIm1 = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm,taskIm1);
        taskIm1.setStackNo(stackNo);

        // 插入历史任务
        String hisId = taskImHisService.saveTaskImHis(taskIm1, taskIm.getCompleteNum());
        taskIm.setAttr5(hisId);
        String warehouseCode = taskIm1.getWarehouseCode();

        // 生成工时资源使用表
        resourseUseService.generateResourse(warehouseCode,taskIm1.getTaskNo(),taskIm1.getOperUser());

        // 插入正负库存
        String currentType = taskIm1.getTarType();

        // 当前
        ConfStorType currentConfStockTye = wmsRedisUtil.queryStorType(currentType, warehouseCode);

        String currentStockType = currentConfStockTye.getStockType();

        stockService.saveFkc(taskIm1.getAttr4(),taskIm1.getCompleteNum(),taskIm.getLinkNo());

        // 插入库存的时候把库位改成盛具已有库存库位
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        BusiStockWv one = stockWvService.getOne(qwStockWv, false);
        if (one != null) {
            taskIm1.setTarType(one.getStorTypeNo());
            taskIm1.setTarStorage(one.getStorageCode());
        }

        String stockNo = stockService.saveStock(null,taskIm1,currentStockType,taskIm1.getCompleteNum(),taskIm1.getCompleteNum());

        // 更新在线任务的关联库存唯一码
        BusiTaskIm taskIm2 = new BusiTaskIm();
        taskIm2.setId(taskIm.getId());
        taskIm2.setAttr3(stockNo);
        taskImService.updateById(taskIm2);

        // 获取下一个存储类型判断是否要继续生成在线任务
        int logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();
        BusiTaskIm newTaskIm = null;
        if (logicStorTypeIs == 1){

            // 生成下一个任务的时候先查一下当前盛具是否装满了
            // 没装满的话在查一下是否还有未完成的翻包任务
            // 满足条件才生成下一个集配任务

            // 通过物料件号，目标存储类型去找盛具可装数量
            BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(),taskIm.getSupplierCode(),BASE_STORETYPE_JIPEI);

            // 剩余可装数量
            BigDecimal transportNum1 = new BigDecimal(transportStor.getTransportNum1());

            BigDecimal stackNum = BigDecimal.ZERO;

            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)){
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if(TASK_TYPE_CHECK.equals(taskTypeCheck)){
                if (StringUtils.isNotBlank(stackNo)){
                    stackNum = stockService.getSumStockNumByStackNo(null, STOCK_STATUS_ZY, stackNo);
                    if (stackNum != null && stackNum.compareTo(BigDecimal.ZERO) > 0){
                        transportNum1 = transportNum1.subtract(stackNum);
                    }
                }
                // 查询当前是否还有未完成的发料和翻包任务
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
                qwTaskIm.eq(BusiTaskIm::getMaterialCode,taskIm.getMaterialCode());
                qwTaskIm.in(BusiTaskIm::getTaskType, TASK_TYPE_FANBAO);
                qwTaskIm.eq(BusiTaskIm::getImBatchNo,taskIm.getImBatchNo());
                qwTaskIm.eq(BusiTaskIm::getProduceBatchNo,taskIm.getProduceBatchNo());
                qwTaskIm.eq(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
                qwTaskIm.eq(BusiTaskIm::getOperUser,taskIm.getOperUser());
                int count = taskImService.count(qwTaskIm);

                // 盛具没装满并且还有剩余任务直接返回不生成下一个任务
                if (transportNum1.intValue() > 0 && count > 0){
                    return null;
                }


                taskIm1.setTaskNum(stackNum);
                taskIm1.setCompleteNum(stackNum);
            }

            // 生成下一个任务
            taskIm1.setAttr5(hisId);
            taskIm1.setAttr4(stockNo);


            LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
            qwRes.eq(BusiResourseUse::getResourseNo,stackNo);
            qwRes.eq(BusiResourseUse::getLinkNo,taskIm.getLinkNo());
            qwRes.isNull(BusiResourseUse::getLinkLineItemNo);
            qwRes.eq(BusiResourseUse::getAttr1,taskIm.getOperUser());
            BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
            if (resourceUse != null){
                // 更新盛具使用信息
                resourceUse.setLinkLineItemNo(taskIm.getLineItemNo());
                resourseUseService.updateById(resourceUse);
            }

            newTaskIm = taskImService.generateTaskOm(taskIm1);
            // 生成仓位资源使用表
            resourseUseService.generateResourceBin(newTaskIm);
            // 生成盛具计划
//            resourcePlanService.generateStackPlan(newTaskIm);
            // 生成任务工时计划
            resourcePlanService.generateWorkPlan(newTaskIm);
            // 生成仓位计划
            resourcePlanService.generateBinPlan(newTaskIm);
        }
        return newTaskIm;
    }

    @Override
    public ConfStorType getNextStoreType(String warehouseCode, String storeType){

        ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, storeType, null, null, null, null, null, null, null, null);
        if (confStockTye == null){
            throw new JeecgBootException("S017(02):未找到当前任务存储类型");
        }

        int logicStorTypeIs = confStockTye.getLogicStorTypeIs();// 拿到标识点

        if (logicStorTypeIs == 0){ // 当前不是标识点
            return null;
        }
        // 当前存储类型是标识点，获取下一个存储类型
        return confStockTye;
    }

    @Override
    public void deleteByImNo(String imNo) {
        taskImMapper.deleteByImNo(imNo);
    }

    @Override
    public int getCountJyTaskNum(String linkNo, String materialCode) {
        return taskImMapper.getCountJyTaskNum(linkNo,materialCode);
    }

    @Override
    public List<BusiTaskIm> getCountJyTasks(String linkNo, String materialCode) {
        return taskImMapper.getCountJyTasks(linkNo,materialCode);
    }

    @Override
    public void ngGenerateJyTask(BusiTaskIm taskIm) {
        // 先拿到所有的检验任务
        List<BusiTaskIm> jyTaskIms = getCountJyTasks(taskIm.getLinkNo(),taskIm.getMaterialCode());
        String stackNos = jyTaskIms.stream().map(BusiTaskIm::getStackNo).collect(Collectors.joining(","));

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
        qwTaskIm.eq(BusiTaskIm::getMaterialCode,taskIm.getMaterialCode());
        qwTaskIm.in(BusiTaskIm::getTaskType,CommonConstant.TASK_TYPE_PEISONG,CommonConstant.TASK_TYPE_SHANGJIA);
        qwTaskIm.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
        List<BusiTaskIm> list = list(qwTaskIm);
        // 拿到除了检验任务的所有的已收库存
//        List<BusiStock> stocks = stockService.getMergeJyStockByImNoGoodsNo 1(taskIm.getLinkNo(),taskIm.getMaterialCode());
        for (BusiTaskIm task : list) {
            if (stackNos.contains(task.getStackNo())){
                continue;
            }
            BusiTaskIm newJyTask = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm,newJyTask);
            newJyTask.setId(null);
            newJyTask.setCreateBy(null);
            newJyTask.setCreateTime(new Date());
            newJyTask.setUpdateBy(null);
            newJyTask.setUpdateTime(new Date());

            newJyTask.setTaskNo(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,CommonConstant.TASK_TYPE_JIANYAN));
            newJyTask.setSourceType(task.getSourceType());
            newJyTask.setSourceStorage(task.getTarStorage());
            newJyTask.setTarType(task.getSourceType());
            newJyTask.setTarStorage(task.getTarStorage());
            newJyTask.setTaskNum(task.getTaskNum());
            newJyTask.setAttr2(task.getTaskNum().intValue() + "");
            newJyTask.setCompleteNum(BigDecimal.ZERO);
            newJyTask.setReqUser(taskIm.getOperUser());
            newJyTask.setReqTime(new Date());
            newJyTask.setSongjianFlag("0");

            String lineItemNo = imService.generateTaskLineItemNo(taskIm.getLinkNo(),taskIm.getLinkType());

            newJyTask.setStackNo(task.getStackNo());
            newJyTask.setAttr4(task.getAttr4());
            newJyTask.setLineItemNo(lineItemNo);
            newJyTask.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            newJyTask.setFileId(null);
            newJyTask.setRemark(null);
            newJyTask.setIsYueku(task.getIsYueku());
            newJyTask.setConfirmNum(BigDecimal.ZERO);
            taskImService.save(newJyTask);

            // 生成检验任务工时计划表
            resourcePlanService.generateWorkPlan(newJyTask);

        }
    }


    /**
     * 重新开始任务
     * @param busiUnnormal
     */
    @Override
    public void startTask(BusiUnnormal busiUnnormal,String actStatus) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (busiUnnormal == null) {
            return;
        }
        BusiUnnaomalDeal unnaomalDeal = new BusiUnnaomalDeal();
        unnaomalDeal.setUnnarmalNo(busiUnnormal.getUnnarmalNo());
        unnaomalDeal.setDealUser(login.getWorkNo());
        unnaomalDeal.setDealTime(new Date());
        unnaomalDeal.setDealResult(actStatus);
        unnaomalDeal.setDealRemark("用户："+login.getWorkNo());
        unnaomalDeal.setIsUpper(0);
        BusiUnnaomalDeal unnaomalDeal1 = unnaomalDealService.getDescCreateTimeOne(busiUnnormal.getUnnarmalNo());
        Date createTime = null;
        if (unnaomalDeal1 != null) {
            createTime = unnaomalDeal1.getCreateTime();
        }else{
            createTime = busiUnnormal.getCreateTime();
        }
        long ll = DateUtil.diffMinute(createTime, unnaomalDeal.getDealTime());
        unnaomalDeal.setDealHour(Integer.parseInt(ll+""));
        unnaomalDealService.save(unnaomalDeal);

        if (CommonConstant.ACT_STATUS_SPTG.equals(actStatus)
        || CommonConstant.ACT_STATUS_BH.equals(actStatus)) {
            busiUnnormal.setStatus(UNNORMAL_STATUS_YCL);
            busiUnnormal.setApproUser(login.getWorkNo());
            busiUnnormal.setApproTime(new Date());
            long l = DateUtil.diffMinute(busiUnnormal.getCreateTime(), busiUnnormal.getApproTime());
            busiUnnormal.setSctHour(new BigDecimal(l));
            unnormalService.updateById(busiUnnormal);
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo,busiUnnormal.getLinkNo());
            qwTaskIm.eq(BusiTaskIm::getLineItemNo,busiUnnormal.getLinkLineItemNo());
            BusiTaskIm taskIm = this.getOne(qwTaskIm,false);
            if (taskIm != null) {
                String taskStatus = taskIm.getTaskStatus();
                if (!TASK_STATUS_YWC.equals(taskStatus)){
                    taskIm.setTaskStatus(TASK_STATUS_WWC);
                    if (TASK_TYPE_NARU.equals(taskIm.getTaskType())) {
                        taskIm.setTaskStatus(TASK_STATUS_YRC);
                    }
                    if (TASK_TYPE_SHANGJIA.equals(taskIm.getTaskType())) {
                        taskIm.setTaskStatus(TASK_STATUS_WWC);
                    }
                    if (TASK_TYPE_SHANGXIAN.equals(taskIm.getTaskType())) {
                        taskIm.setTaskStatus(TASK_STATUS_DSX);
                    }
                    taskImService.updateById(taskIm);
                }
            }
        }
    }

    @Override
    public int checkBinGroup(String linkNo, String stackNo, String binGroup) {
        return taskImMapper.checkBinGroup(linkNo,stackNo,binGroup);
    }

    @Override
    public List<BusiTaskIm> selectList(Wrapper queryWrapper) {
        return busiTaskImMapper.selectList(queryWrapper);
    }

    /**
     * 异常账实不符取消任务数量，同时重新生成一个新的任务
     * @param busiUnnormal
     */
    @Override
    public void cancelTaskNum(BusiUnnormal busiUnnormal,String taskTypeCheck) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BigDecimal taskNum = busiUnnormal.getTaskNum() != null ? busiUnnormal.getTaskNum() : BigDecimal.ZERO;
        // 实际数量
        BigDecimal unnormalNum = busiUnnormal.getUnnormalNum() != null ? busiUnnormal.getUnnormalNum() : BigDecimal.ZERO;
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo,busiUnnormal.getLinkNo());
        qwTaskIm.eq(BusiTaskIm::getLineItemNo,busiUnnormal.getLinkLineItemNo());
        BusiTaskIm taskIm = this.getOne(qwTaskIm,false);
        if (taskNum.compareTo(BigDecimal.ZERO) == 0) {
            taskNum = taskIm.getTaskNum();
        }
        if (CommonConstant.UNNORMAL_LOGIC_CKTZ.equals(taskTypeCheck)){
            BigDecimal big = taskNum.subtract(unnormalNum);
            if (big.compareTo(BigDecimal.ZERO) >= 0) {
                trimStock(taskIm,big);
            }else{
                taskIm.setTaskStatus(TASK_STATUS_WWC);
                this.updateById(taskIm);
                if (big.compareTo(BigDecimal.ZERO) < 0){
                    taskIm.setAttr1("");
                    // 查找对应出库详细信息
                    LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
                    qwStockWv1.eq(BusiStockWv::getUniqueNo,taskIm.getAttr4());
                    BusiStockWv stockWv = stockWvService.getOne(qwStockWv1);

                    BusiStock stock = stockService.getStockCountByBinNo(stockWv.getWarehouseCode(),stockWv.getStorageCode(),taskIm.getStackNo());
                    stockWv.setStockNum(stock.getStockNum());
                    stockWv.setUseableNum(stock.getUseableNum());

                    BigDecimal trimNum = unnormalNum.subtract(stock.getStockNum());

                    if (trimNum.compareTo(BigDecimal.ZERO) > 0){
                        BusiStockTrimLog stockTrimLog = new BusiStockTrimLog();
                        BeanUtils.copyProperties(stockWv,stockTrimLog);
                        stockTrimLog.setTrimStockNum(trimNum);
                        stockTrimLog.setStorageType(STOCK_STATUS_LP);

                        // 生成调账
                        stockService.changeStockNum(stockTrimLog);
                    }
                }
            }
        }else if (UNNORMAL_LOGIC_CKPFD.equals(taskTypeCheck)){
            if (unnormalNum.compareTo(taskNum) > 0){
                throw new JeecgBootException(String.format("S017(03):不良数量不能大于任务剩余数量:%s" , taskNum));
            }
            // 领料数量
            if (unnormalNum.compareTo(BigDecimal.ZERO) == 0){ // 不做操作
                taskIm.setTaskStatus(TASK_STATUS_WWC);
                this.updateById(taskIm);
            }else if (unnormalNum.compareTo(BigDecimal.ZERO) > 0){ // 取消任务数量新建领料
                // 如果出现账实不符，并且实际数量少于任务数量，那么当前托盘关联的其他发料任务应该也重新生成
                taskIm.setTaskNum(taskIm.getTaskNum().subtract(unnormalNum));
                taskIm.setTaskStatus(TASK_STATUS_WWC);
                if (unnormalNum.compareTo(taskNum) == 0) {
                    taskIm.setTaskStatus(TASK_STATUS_YWC);
                }

                // 生成领料
                otLyTaskService.generateLlByUnn(busiUnnormal,taskIm);

                this.updateById(taskIm);
            }
        }else if (UNNORMAL_LOGIC_RKTZ.equals(taskTypeCheck)){
            BigDecimal taskNum1 = taskIm.getTaskNum();
            BigDecimal completeNum = taskIm.getCompleteNum();
            BigDecimal big = unnormalNum.subtract(taskNum1);
            if (unnormalNum.compareTo(taskNum1) != 0 && TASK_TYPE_NARU.equals(taskIm.getTaskType())) {
                String attr4 = taskIm.getAttr4();
                List<BusiStockWv> stockWvs = stockWvService.getByUnique(attr4);
                if (stockWvs != null && stockWvs.size() > 0) {
                    BusiStockWv stockWv = stockWvs.get(0);
                    if (unnormalNum.compareTo(taskNum1) < 0){
                        if (unnormalNum.compareTo(completeNum) < 0){
                            throw new JeecgBootException(String.format("S017(04):实际数量不能小于任务已完成数量:%s" , completeNum.intValue()));
                        }else if (unnormalNum.compareTo(completeNum) == 0){
                            taskIm.setTaskNum(unnormalNum);
                            taskIm.setTaskStatus(TASK_STATUS_YWC);
                            taskIm.setRemark("收货异常数量:"+big);
                            this.updateById(taskIm);
                            BusiStock newStock = new BusiStock();
                            BeanUtils.copyProperties(stockWv,newStock);
                            newStock.setStockNum(big.negate());
                            stockService.save(newStock);

                            BusiImInfo imInfo = imInfoService.getByImNoLineItemNo(taskIm.getLinkNo(), taskIm.getLinkLineItemNo());
                            if (imInfo != null) {
                                imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                imInfoService.updateById(imInfo);
                            }
                            // 判断一下当前收货单的任务是否全部完成 更新一下车辆排队表的实际结束时间
                            LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
                            qwTaskIm1.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
                            qwTaskIm1.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
                            qwTaskIm1.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                            int count = taskImService.count(qwTaskIm1);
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
                            }
                        }else{
                            BusiStock newStock = new BusiStock();
                            BeanUtils.copyProperties(stockWv,newStock);
                            newStock.setStockNum(big);
                            stockService.save(newStock);
                            taskIm.setTaskNum(unnormalNum);
                            taskIm.setTaskStatus(TASK_STATUS_YRC);
                            taskIm.setRemark("收货异常数量:"+big);
                            this.updateById(taskIm);
                        }
                    }else{
                        BusiStock newStock = new BusiStock();
                        BeanUtils.copyProperties(stockWv,newStock);
                        newStock.setStockNum(big);
                        stockService.save(newStock);
                        taskIm.setTaskStatus(TASK_STATUS_YRC);
                        taskIm.setTaskNum(unnormalNum);
                        taskIm.setRemark("收货异常数量:"+big);
                        this.updateById(taskIm);
                    }
                }else{
                    taskIm.setTaskStatus(TASK_STATUS_YRC);
                    this.updateById(taskIm);
                }
            }else{
                if (TASK_TYPE_NARU.equals(taskIm.getTaskType())){
                    taskIm.setTaskStatus(TASK_STATUS_YRC);
                }else{
                    taskIm.setTaskStatus(TASK_STATUS_WWC);
                }
                this.updateById(taskIm);
            }
        }else if (CommonConstant.UNNORMAL_LOGIC_STYK.equals(taskTypeCheck)){
            wmsGenerateTaskUtil.generateYikuTask(taskIm.getStackNo());
        }else if (CommonConstant.UNNORMAL_LOGIC_WKSJ.equals(taskTypeCheck)){
            BigDecimal boxNum = new BigDecimal(taskIm.getBoxNum() != null ? taskIm.getBoxNum() : 0);
            if (boxNum.compareTo(BigDecimal.ZERO) == 0){
                BaseGoodsSupply goodsSup = wmsGoodsUtil.getGoodsSup(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode());
                if (goodsSup != null){
                    boxNum = new BigDecimal(StringUtils.isNotBlank(goodsSup.getEachDBoxNum()) ? goodsSup.getEachDBoxNum() : "0");
                }
            }
            if (boxNum.compareTo(BigDecimal.ZERO) == 0){
                boxNum = taskIm.getTaskNum();
            }
            BigDecimal taskNum1 = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());
            taskIm.setCompleteNum(taskIm.getTaskNum());
            taskIm.setTaskStatus(TASK_STATUS_YWC);
            taskIm.setRemark("无空盛具审批完成数量:"+ taskNum1);
            this.updateById(taskIm);
            resourseUseService.releaseResourceBin(taskIm);
            int j = taskNum1.divide(boxNum, 0, RoundingMode.UP).intValue();
            String dataiId = "";
            List<BusiImBox> boxs = new ArrayList<>();
            for (int i = 0; i < j; i++){
                String code = generateCodeUtil.generateCode(YBZXM, "10");
                BusiImBox busiImBox = new BusiImBox();
                busiImBox.setBoxNo(code);
                if (i == (j-1) && ((taskIm.getTaskNum().intValue()%boxNum.intValue()) > 0)) {
                    BigDecimal decimal = new BigDecimal(taskIm.getTaskNum().intValue() % boxNum.intValue());
                    busiImBox.setBoxNum(decimal);
                    busiImBox.setStackNum(decimal);
                }else{
                    busiImBox.setStackNum(boxNum);
                    busiImBox.setBoxNum(boxNum);
                }
                busiImBox.setWarehouseCode(taskIm.getWarehouseCode());
                busiImBox.setStackNo(code);
                busiImBox.setBoxNo(code);
                busiImBox.setLinkNo(taskIm.getLinkNo());
                busiImBox.setLinkType(taskIm.getTaskType());
                busiImBox.setAttr5(CommonConstant.TASK_TYPE_PRINT_YBZCK);
                busiImBox.setLineLinkItemNo(taskIm.getLineItemNo());
                busiImBox.setInfoId(taskIm.getId());
                busiImBox.setType(taskIm.getTaskType());
                busiImBox.setSupplierCode(taskIm.getSupplierCode());
                busiImBox.setSupplierName(taskIm.getSupplierName());
                busiImBox.setMaterialCode(taskIm.getMaterialCode());
                busiImBox.setMaterialName(taskIm.getMaterialName());
                busiImBox.setUnit(taskIm.getTaskUnit());
                busiImBox.setProcharg(taskIm.getProduceBatchNo());
                busiImBox.setCharg(taskIm.getImBatchNo());
                busiImBox.setAttr3(taskIm.getImGoodsType());
                busiImBox.setAssboxno(taskIm.getStackNo());
                busiImBox.setUpdateTime(taskIm.getApproTime());
                busiImBoxService.save(busiImBox);
                boxs.add(busiImBox);
                BaseContainerType containerType = new BaseContainerType();
                containerType.setContainerNo(code);
                containerType.setRfid(code);
                containerType.setContainerType(CommonConstant.BASE_YBZ);
                containerTypeService.save(containerType);
                if (StringUtils.isBlank(dataiId)){
                    dataiId = busiImBox.getId();
                }else{
                    dataiId = dataiId+","+busiImBox.getId();
                }
            }
            String s = null;
            if (TASK_TYPE_FALIAO.equals(taskIm.getTaskType())) {
                taskIm.setAttr9(dataiId);
                s = busiTaskImHisServeic.saveTaskImHis(taskIm, taskNum1);
            }
            // 这里自动拆包
            // 通过库存移库
            List<BusiTaskYiku> yikus = busiTaskYikuService.generateTaskYikuByUniqueNo(boxs, CommonConstant.UNNORMAL_LOGIC_WKSJ, taskIm.getStackNo(), taskIm.getTarStorage());
            for (BusiTaskYiku busiTaskYiku : yikus) {
                // 循环完成移库任务
                stockService.yikuUpdateStock(busiTaskYiku.getId(), "");
                stockService.fulfilYiku(busiTaskYiku.getId(), "");
            }
            // 循环生成下一任务
            for (BusiImBox box : boxs) {
                taskIm.setStackNo(box.getStackNo());
                if (!TASK_TYPE_FALIAO.equals(taskIm.getTaskType())) {
                    s = busiTaskImHisServeic.saveTaskImHis(taskIm, box.getBoxNum());
                }
                List<BusiStockWv> list = stockWvService.getByStackNo(box.getWarehouseCode(), box.getStackNo(),"");
                if (list == null || list.isEmpty()){
                    box.setAttr1("库存不存在！");
                    busiImBoxService.updateById(box);
                    continue;
                }
                BusiStockWv stockWv = list.get(0);
                taskIm.setAttr5(s);
                taskIm.setAttr4(stockWv.getUniqueNo());
                taskIm.setTaskNum(box.getBoxNum());
                taskIm.setCompleteNum(box.getBoxNum());
                taskIm.setStackNo(stockWv.getStackNo());
                taskIm.setSourceStackNo(taskIm.getStackNo());
                // 生成下一个任务
                BusiTaskIm newTaskIm = null;
                try {
                    taskIm.setAttr9(null);
                    newTaskIm = taskImService.generateTaskOm(taskIm);
                    if (newTaskIm.getTaskType().equals(CommonConstant.TASK_TYPE_FANBAO)) {
                        newTaskIm.setTarType(newTaskIm.getSourceType());
                        newTaskIm.setTarStorage(newTaskIm.getSourceStorage());
                        taskImService.updateById(newTaskIm);
                    }
                    // 生成仓位资源使用表
                    resourseUseService.generateResourceBin(newTaskIm);
                    // 生成盛具计划
                    resourcePlanService.generateStackPlan(newTaskIm);
                    // 生成任务工时计划
                    resourcePlanService.generateWorkPlan(newTaskIm);
                    // 生成仓位计划
                    resourcePlanService.generateBinPlan(newTaskIm);
                } catch (Exception e) {
                    log.info("YCWKSJ生成下一任务失败:"+taskIm.getLinkNo()+" 任务单号:"+taskIm.getTaskNo(),e);
                }
            }
        }

        busiUnnormal.setStatus("已处理");
        busiUnnormal.setApproUser(login.getWorkNo());
        busiUnnormal.setApproTime(new Date());
        long l = DateUtil.diffMinute(busiUnnormal.getCreateTime(), busiUnnormal.getApproTime());
        busiUnnormal.setSctHour(new BigDecimal(l));
        unnormalService.updateById(busiUnnormal);

        BusiUnnaomalDeal unnaomalDeal = new BusiUnnaomalDeal();
        unnaomalDeal.setUnnarmalNo(busiUnnormal.getUnnarmalNo());
        unnaomalDeal.setDealUser(login.getWorkNo());
        unnaomalDeal.setDealTime(new Date());
        unnaomalDeal.setDealResult(ACT_STATUS_SPTG);
        unnaomalDeal.setDealRemark("用户："+login.getWorkNo());
        unnaomalDeal.setIsUpper(0);
        BusiUnnaomalDeal unnaomalDeal1 = unnaomalDealService.getDescCreateTimeOne(busiUnnormal.getUnnarmalNo());
        Date createTime = null;
        if (unnaomalDeal1 != null) {
            createTime = unnaomalDeal1.getCreateTime();
        }else{
            createTime = busiUnnormal.getCreateTime();
        }
        long ll = DateUtil.diffMinute(createTime, unnaomalDeal.getDealTime());
        unnaomalDeal.setDealHour(Integer.parseInt(ll+""));
        unnaomalDealService.save(unnaomalDeal);
    }

    public void trimStock(BusiTaskIm taskIm,BigDecimal big){

        BigDecimal trimBig = BigDecimal.ZERO;
        // 如果出现账实不符，并且实际数量少于任务数量，那么当前托盘关联的其他发料任务应该也重新生成
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm1 = new LambdaQueryWrapper<>();
        qwTaskIm1.eq(BusiTaskIm::getAttr4,taskIm.getAttr4());
        qwTaskIm1.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
        List<BusiTaskIm> list1 = taskImService.list(qwTaskIm1);
        for (BusiTaskIm busiTaskIm : list1) {
            BigDecimal planNum = BigDecimal.ZERO;
            if (busiTaskIm.getTaskNo().equals(taskIm.getTaskNo())){
                taskIm.setAttr1("整托拣货");
                taskIm.setTaskNum(taskIm.getTaskNum().subtract(big));
                taskIm.setAttr2(taskIm.getTaskNum().intValue()+"");
                BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;
                if (completeNum.compareTo(taskIm.getTaskNum()) > 0){
                    taskIm.setCompleteNum(taskIm.getTaskNum());
                }
                if (taskIm.getTaskNum().compareTo(BigDecimal.ZERO) == 0 && !TASK_TYPE_JIPEI.equals(taskIm.getTaskType())) {
                    taskIm.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                }else{
                    taskIm.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
                }
                this.updateById(taskIm);
                planNum = big;
                trimBig = trimBig.add(big);
            }else{
                planNum = busiTaskIm.getTaskNum();
                trimBig = trimBig.add(planNum);
                busiTaskIm.setTaskNum(BigDecimal.ZERO);
                busiTaskIm.setTaskStatus(TASK_STATUS_YQX);
                busiTaskIm.setRemark("账实不符取消任务");
                this.updateById(busiTaskIm);
            }
            // 重新生成发料任务
            if (planNum.compareTo(BigDecimal.ZERO) > 0) {
                // 查找对应出库详细信息
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo1 = new LambdaQueryWrapper<>();
                qwOmInfo1.eq(BusiOmInfo::getOmNo,busiTaskIm.getLinkNo());
                qwOmInfo1.eq(BusiOmInfo::getLineItemNo,busiTaskIm.getLinkLineItemNo());
                BusiOmInfo omInfo1 = omInfoService.getOne(qwOmInfo1);
                omInfo1.setPlanNum(planNum);
                omInfo1.setBatchNo(null);

                String operUser1 = "";

                if (CommonConstant.TASK_TYPE_FALIAO.equals(busiTaskIm.getTaskType())){
                    operUser1 = busiTaskIm.getOperUser();
                }
                wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo1,operUser1,null);
            }
        }
        if (trimBig.compareTo(BigDecimal.ZERO) > 0) {
            // 发料对应的占用库存也要调账
            BusiStockWv unique = stockWvService.getByUnique(taskIm.getAttr4()).get(0);
            BusiStockTrimLog stockTrimLog1 = new BusiStockTrimLog();
            BeanUtils.copyProperties(unique,stockTrimLog1);
            stockTrimLog1.setTrimStockNum(trimBig.negate());

            stockTrimLog1.setReason("账实不符");
            // 生成调账
            stockService.changeStockNum(stockTrimLog1);
        }
    }



    @Override
    public void generateTaskShangjia(BusiStockWv stockWv, int i){
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
        BusiTaskIm yiku = new BusiTaskIm();
        yiku.setTaskNo(no);
        yiku.setTaskType(CommonConstant.TASK_TYPE_SHANGJIA);
        yiku.setLinkName("");


        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.eq(BaseGoods::getMaterialCode,stockWv.getMaterialCode());
        BaseGoods goods = goodsService.getOne(qwGoods);
        if (goods == null) {
            log.info("{}:物料不存在",stockWv.getMaterialCode());
            return;
        }
        String warehouseCode = stockWv.getWarehouseCode();

        yiku.setSourceType(stockWv.getStorTypeNo());
        yiku.setSourceStorage(stockWv.getStorageCode());

        yiku.setTaskNum(stockWv.getStockNum());
        yiku.setTaskUnit(stockWv.getUnit());
        yiku.setAttr4(stockWv.getUniqueNo());
        yiku.setCompleteNum(BigDecimal.ZERO);

        String bc = WmsUtil.getBc(new Date());
        yiku.setWorkClass(bc);

        yiku.setReqUser(login.getWorkNo());
        yiku.setReqTime(new Date());



        yiku.setStandardHour(BigDecimal.ZERO);

        BigDecimal workTime = imService.getWorkTime(stockWv.getStockNum(), stockWv.getMaterialCode(), warehouseCode,yiku.getTaskType());

        yiku.setLimitHour(workTime);
        yiku.setPriority(PRIORITY_0);

        yiku.setIsUnnormal(0);
        yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
        yiku.setImBatchNo(stockWv.getImBatchNo());

        yiku.setLinkType("lh");
        yiku.setLinkLineItemNo("");
        yiku.setLineItemNo(i + "");
        yiku.setStackNo(stockWv.getStackNo());
        yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);


        String binNo = wmsGoodsUtil.getFixedBinNoSup(warehouseCode, stockWv.getStorTypeNo(),stockWv.getMaterialCode(),stockWv.getSupplierCode(),null,null,null,null,null);
//        if (StringUtils.isBlank(binNo)) {
//            // 获取仓位方法
//            binNo = imService.getFixedBinNo(warehouseCode, stockWv.getStorTypeNo(),stockWv.getMaterialCode(),stockWv.getSupplierCode());
//
//            if (StringUtils.isBlank(binNo)){
//                binNo = "";
//                log.info("存储类型："+stockWv.getStorTypeNo()+"未找到对应仓位！");
////                throw new JeecgBootException("存储类型："+storeType+"未找到对应仓位！");
//            }
//        }

        yiku.setTarType(stockWv.getStorTypeNo());
        yiku.setTarStorage(binNo);

        yiku.setMaterialCode(stockWv.getMaterialCode());
        yiku.setMaterialName(stockWv.getMaterialName());


        yiku.setWarehouseCode(warehouseCode);
        yiku.setSupplierCode(stockWv.getSupplierCode());
        yiku.setSupplierName(stockWv.getSupplierName());
        yiku.setOperUser(imService.getOperUser(new Date(),bc,yiku.getTaskType(),yiku.getTaskNo(),goods.getMaterialCode(),CommonConstant.PRIORITY_0,workTime,yiku.getWarehouseCode(),yiku.getTarStorage(),yiku.getSupplierCode()));

        baseMapper.insert(yiku);
        // 生成仓位资源使用表
        resourseUseService.generateResourceBin(yiku);

    }

    @Override
    public BusiTaskIm getByTaskNo(String taskNo) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getTaskNo,taskNo);

        return this.getOne(qwTaskIm,false);
    }

    @Override
    public List<BusiTaskImVo> treeTaskImMenu(String taskType) {
        return taskImMapper.treeTaskImMenu(taskType);
    }

    @Override
    public Page<BusiTaskIm> getTaskList(Page<BusiTaskIm> page, BusiTaskImVo taskIm) {
        return taskImMapper.getTaskList(page,taskIm);
    }

    @Override
    public List<Map<String, String>> getByByllbl() {
        return taskImMapper.getByByllbl();
    }

    @Override
    public List<Map<String, String>> getCsrw() {
        return taskImMapper.getCsrw();
    }

    @Override
    public Map<String, String> getyczs() {
        return taskImMapper.getyczs();
    }

    @Override
    public IPage<BusiTaskIm> getTaskListexpressNo(Page<BusiTaskIm> page, HashMap<String, String> map) {
        return taskImMapper.getTaskListexpressNo(page,map);
    }

    @Override
    public List<BusiTaskIm> getTaskListexpressNo2(HashMap<String, String> map) {
        return taskImMapper.getTaskListexpressNo2(map);
    }

    @Override
    public List<BusiTaskIm> getTaskListecfj(HashMap<String, String> map) {
        return taskImMapper.getTaskListecfj(map);
    }

    @Override
    public List<BusiDayPlan> getTaskListecfjxq(HashMap<String, String> map) {
        return taskImMapper.getTaskListecfjxq(map);
    }

    @Override
    public List<BusiDayPlan> getTaskListecfjxq2(HashMap<String, String> map) {
        return taskImMapper.getTaskListecfjxq2(map);
    }

    @Override
    public IPage<BusiTaskIm> getAllChukuYwc(Page<BusiTaskIm> page, HashMap<String, String> map) {
        return taskImMapper.getAllChukuYwc(page,map);
    }

    @Override
    public IPage<BusiTaskIm> getTaskOccupation(Page<BusiTaskIm> page, HashMap<String, String> map) {
        return taskImMapper.getTaskOccupation(page,map);
    }



    public List<BusiTaskIm> getYuekuByTaskNoList(String taskNo,Integer pageSize) {
        BusiTaskIm taskIm = getByTaskNo(taskNo);
        if (taskIm != null) {
            BusiIm im = imService.getByImNo(taskIm.getLinkNo());
            if (im != null){
                if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())){

                    long time1=System.currentTimeMillis();

                    List<BusiTaskIm> records = getYuekuListByGoodsNo(taskIm.getMaterialCode(),taskIm.getSupplierCode(),im.getWarehouseCode(),pageSize,taskIm.getImGoodsType());

                    long time2=System.currentTimeMillis();
                    log.info("获取JSON数据 耗时："+(time2-time1)+"ms");
                    return records;
                }
            }
        }
        return null;
    }

    @Override
    public BusiTaskIm getYuekuByGoodsNo(String taskNo) {
        List<BusiTaskIm> yuekus = getYuekuByTaskNoList(taskNo, 1);

        BusiTaskIm yueku = null;
        if (!CollectionUtils.isEmpty(yuekus)){
            yueku = yuekus.get(0);
        }
        return yueku;
    }
    @Override
    public List<BusiTaskIm> getYuekuByGoodsNoBegin(String taskNo) {
        BusiTaskIm taskIm = getByTaskNo(taskNo);
        BusiTaskIm yueku = null;
        QueryWrapper<BusiTaskIm> qw1 = new QueryWrapper<>();
        qw1.eq("Is_Yueku",1);
        qw1.eq("Task_Type",CommonConstant.TASK_TYPE_YUEKU);
        qw1.eq("Goods_No",taskIm.getMaterialCode());
        qw1.eq("warehouse_code",taskIm.getWarehouseCode());

        qw1.eq("task_status", TASK_STATUS_WWC);
        qw1.apply("TASK_NUM > COMPLETE_NUM and TASK_NUM > CONFIRM_NUM");

        qw1.last("ORDER BY cast(priority as  DECIMAL (10, 0)) DESC,appro_time asc  ");

        Page<BusiTaskIm> page1 = new Page<BusiTaskIm>(1, 9999);

        return taskImService.page(page1, qw1).getRecords();
    }

    @Override
    public void generateJianyan(BusiImInfo imInfo,BusiIm im) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
        }
        if (login == null) {
            login = new LoginUser();
            login.setWorkNo(USER_DATA_AUTH_ADMIN);
        }
        BusiTaskIm jianyan = new BusiTaskIm();
        jianyan.setTaskNo(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_IM,CommonConstant.TASK_TYPE_JIANYAN));
        jianyan.setTaskType(TASK_TYPE_JIANYAN);
        jianyan.setLineItemNo(imInfo.getLineItemNo());
        jianyan.setSourceType("");
        jianyan.setSourceStorage("");
        jianyan.setTarType("");
        jianyan.setTarStorage("");
        jianyan.setTaskNum(imInfo.getPlanNum());
        jianyan.setTaskUnit(imInfo.getUnit());
        jianyan.setCompleteNum(new BigDecimal("0"));
        jianyan.setIsChange(0);
        jianyan.setWorkClass("");
        jianyan.setReqUser(login.getWorkNo());
        jianyan.setReqTime(new Date());
        String bc = WmsUtil.getBc(now());
        String operuser = imService.getOperUser(now(), bc, TASK_TYPE_JIANYAN, im.getImNo(), imInfo.getMaterialCode(), im.getPriority(), BigDecimal.ONE, im.getWarehouseCode(), null, imInfo.getSupplierCode());
        jianyan.setOperUser(operuser);
        jianyan.setStandardHour(new BigDecimal("0"));
        jianyan.setLimitHour(new BigDecimal("0"));
        jianyan.setPriority(im.getPriority());
        jianyan.setApproUser("");
        jianyan.setApproTime(new Date());
        jianyan.setDealStatus("");
        jianyan.setIsUnnormal(0);
        jianyan.setProduceBatchNo(imInfo.getBatchNo());
        jianyan.setImBatchNo(imInfo.getProductionTime());
        jianyan.setFileId("");
        jianyan.setRemark("");
        jianyan.setTaskStatus(TASK_STATUS_WWC);
        jianyan.setLinkNo(imInfo.getImNo());
        jianyan.setLinkLineItemNo(imInfo.getLineItemNo());
        jianyan.setSourceStackNo("");
        jianyan.setStackNo("");
        jianyan.setIsYueku("");
        jianyan.setMaterialCode("");
        jianyan.setMaterialName("");
        jianyan.setWarehouseCode(im.getWarehouseCode());
        jianyan.setSupplierCode(im.getSupplierCode());
        jianyan.setSupplierName(im.getSupplierName());
        jianyan.setConfirmNum(new BigDecimal("0"));
        jianyan.setLinkId("");
        jianyan.setSongjianFlag("");
        jianyan.setYuekuId("");
        jianyan.setFxFlag("");
        jianyan.setNgNum(new BigDecimal("0"));
        jianyan.setWorkClassDate(new Date());
        jianyan.setImGoodsType(imInfo.getImGoodsType());
        jianyan.setIsZd("");
        Integer boxNum = imInfo.getBoxNum() != null ? imInfo.getBoxNum().intValue() : 0;
        jianyan.setBoxNum(boxNum);
        jianyan.setImDate(DateUtils.date2Str(now(),DateUtils.date_sdf.get()));
        jianyan.setBoxCode("");
        jianyan.setSackCode("");
        jianyan.setExpressNo("");
        jianyan.setSumvolume("");
        jianyan.setSumztnw("");
        jianyan.setTs("");
        jianyan.setScanNum(new BigDecimal("0"));
        jianyan.setOmsOrderid("");
        jianyan.setUseType("");
        jianyan.setBdtKctype("");
        jianyan.setExamineStatus("");
        jianyan.setOrderIntercept("");
        jianyan.setCustomsClearance("");
        jianyan.setBarCode("");
        jianyan.setTypeoforder("");
        jianyan.setWarehouseCode("");
        jianyan.setProductLink("");
        this.save(jianyan);
    }

    @Override
    public BusiTaskIm generateShangjiaByBox(BusiStock stock,String lineItemNo) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
        }
        if (login == null) {
            login = new LoginUser();
            login.setWorkNo(USER_DATA_AUTH_ADMIN);
            login.setUsername(USER_DATA_AUTH_ADMIN);
        }
        String code = UUID.randomUUID().toString().replaceAll("-","");
        BusiTaskIm taskIm = new BusiTaskIm();
        taskIm.setTaskNo(code);
        taskIm.setTaskType(TASK_TYPE_SHANGJIA);
        taskIm.setLineItemNo(lineItemNo);
        taskIm.setLinkName("");
        taskIm.setSourceType(stock.getStorTypeNo());
        taskIm.setSourceStorage(stock.getStorageCode());

        String storeType = null;
        String binNo = null;
        QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
        qwTaskIm.select(" TOP 1 * ");
        qwTaskIm.eq("material_code",taskIm.getMaterialCode());
        qwTaskIm.eq("warehouse_code",taskIm.getWarehouseCode());
        qwTaskIm.eq("task_type",TASK_TYPE_SHANGJIA);
        qwTaskIm.eq("task_status",TASK_STATUS_YWC);
        qwTaskIm.ne("tar_storage","");
        qwTaskIm.orderByDesc("update_time");
        List<BusiTaskIm> list = taskImService.list(qwTaskIm);
        if (list != null && list.size() > 0) {
            BusiTaskIm taskIm1 = list.get(0);
            binNo = taskIm1.getTarStorage();
            storeType = taskIm1.getTarType();
        }
        taskIm.setTarType(storeType);
        taskIm.setTarStorage(binNo);
        taskIm.setTaskNum(stock.getStockNum());
        taskIm.setTaskUnit(stock.getUnit());
        taskIm.setCompleteNum(stock.getStockNum());
        taskIm.setIsChange(0);
        taskIm.setWorkClass("");
        taskIm.setReqUser(login.getWorkNo());
        taskIm.setReqTime(new Date());
        taskIm.setOperUser(login.getWorkNo());
        taskIm.setOperTime(new Date());
        taskIm.setStandardHour(stock.getStockNum());
        taskIm.setLimitHour(stock.getStockNum());
        taskIm.setPriority("0");
        taskIm.setApproUser("");
        taskIm.setApproTime(new Date());
        taskIm.setDealStatus("");
        taskIm.setIsUnnormal(0);
        taskIm.setProduceBatchNo(stock.getProduceBatchNo());
        taskIm.setImBatchNo(stock.getImBatchNo());
        taskIm.setFileId("");
        taskIm.setRemark("");
        taskIm.setTaskStatus(TASK_STATUS_WWC);
        taskIm.setLinkNo(stock.getImNo());
        taskIm.setLinkType("");
        taskIm.setLinkLineItemNo(lineItemNo);
        taskIm.setSourceStackNo(stock.getAttr2());
        taskIm.setStackNo(stock.getStackNo());
        taskIm.setIsYueku("");
        taskIm.setMaterialCode(stock.getMaterialCode());
        taskIm.setMaterialName(stock.getMaterialName());
        taskIm.setWarehouseCode(stock.getWarehouseCode());
        taskIm.setSupplierCode(stock.getSupplierCode());
        taskIm.setSupplierName(stock.getSupplierName());
        taskIm.setConfirmNum(new BigDecimal("0"));
        taskIm.setLinkId("");
        taskIm.setSongjianFlag("");
        taskIm.setYuekuId("");
        taskIm.setFxFlag("");
        taskIm.setNgNum(new BigDecimal("0"));
        taskIm.setWorkClassDate(new Date());
        taskIm.setImGoodsType(stock.getUseType());
        taskIm.setIsZd("");
        taskIm.setBoxNum(stock.getStockNum().intValue());
        taskIm.setImDate(stock.getImDate());
        taskIm.setBoxCode(stock.getStackNo());
        taskIm.setSackCode("");
        taskIm.setExpressNo("");
        taskIm.setSumvolume("");
        taskIm.setSumztnw("");
        taskIm.setTs("");
        taskIm.setScanNum(new BigDecimal("0"));
        taskIm.setOmsOrderid("");
        taskIm.setUseType("");
        taskIm.setBdtKctype("");
        taskIm.setExamineStatus("");
        taskIm.setOrderIntercept("");
        taskIm.setCustomsClearance("");
        taskIm.setBarCode("");
        taskIm.setTypeoforder("");
        taskIm.setWarehouseCode("");
        taskIm.setProductLink("");
        taskIm.setBinv(stock.getBinv());
        return taskIm;
    }

    @Override
    public void generateTaskXbShangjia(String boxNo,BusiTaskIm taskIm1) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {

        }
        if (login == null) {
            login = new LoginUser();
            SysUser admin = sysUserService.getUserByName("admin");
            BeanUtils.copyProperties(admin, login);
        }

        BusiStockWv stock = stockWvService.getByStackNo(boxNo,null).get(0);
        String code = generateCodeUtil.generateCode(TABLE_NAME_BUSI_TASK_IM, "10");
        BusiTaskIm taskIm = new BusiTaskIm();
        BeanUtils.copyProperties(taskIm1,taskIm);
        taskIm.setId(null);
        taskIm.setCreateBy(null);
        taskIm.setCreateTime(null);
        taskIm.setUpdateBy(null);
        taskIm.setUpdateTime(null);
        taskIm.setTaskNo(code);
        taskIm.setTaskType(CommonConstantLW.TASK_TYPE_JIPEI);
        String lineItemNo = imService.generateTaskLineItemNo(taskIm.getLinkNo(),taskIm.getLinkType());
        taskIm.setLineItemNo(lineItemNo);
        if(StringUtil.isNotEmpty(stock.getStorTypeNo())){
            taskIm.setSourceType(stock.getStorTypeNo());
        }
        if(StringUtil.isNotEmpty(stock.getStorageCode())) {
            taskIm.setSourceStorage(stock.getStorageCode());
        }
        BaseGoods goods = goodsService.getByGoodsNo(stock.getMaterialCode());
        if(goods==null){
            throw new JeecgBootException(String.format("S017(05):%s-物料主数据不存在",goods.getMaterialCode()));

        }
        String storeType = null;
        String binNo = null;
        List<BusiTaskIm> list = new ArrayList<>();
        //Oracle：TOP
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            list = busiTaskImMapper.getTaskImO(taskIm.getMaterialCode(), taskIm.getWarehouseCode(), TASK_TYPE_JIPEI, TASK_STATUS_YWC);
        }else {
            QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
            qwTaskIm.select(" TOP 1 * ");
            qwTaskIm.eq("material_code",taskIm.getMaterialCode());
            qwTaskIm.eq("warehouse_code",taskIm.getWarehouseCode());
            qwTaskIm.eq("task_type",TASK_TYPE_JIPEI);
            qwTaskIm.eq("task_status",TASK_STATUS_YWC);
            qwTaskIm.ne("tar_storage","");
            qwTaskIm.orderByDesc("update_time");
            list = taskImService.list(qwTaskIm);
        }
        if (list != null && list.size() > 0) {
            BusiTaskIm taskIm3 = list.get(0);
            binNo = taskIm3.getTarStorage();
            storeType = taskIm3.getTarType();
        }
        if (wmsCheckUtil.getProdHL()){
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOm::getOmNo,taskIm1.getLinkNo());
            BusiOm one = busiOmService.getOne(wrapper);
            if (Objects.nonNull(one)){
                //优先级
                taskIm.setPriority(StringUtils.isNotBlank(one.getPriority()) ? one.getPriority() : "0");
                if (one.getOmType().equals(TASK_OM_HPD)){
                    taskIm.setSourceStorage(taskIm1.getTarStorage());
                    taskIm.setTarType(TASK_300);
                    binNo = wmsGoodsUtil.getFixedBinNoSup(stock.getWarehouseCode(), TASK_300,stock.getMaterialCode(),stock.getSupplierCode(),null,TASK_BIN_H,"1",null,null);
                    taskIm.setTarStorage(binNo);
                    //HL 设备
                    if (StringUtils.isNotEmpty(binNo)){
                        String substring = binNo.substring(0, 3);
                        if (substring.equals("001") || substring.equals("002")){
                            taskIm.setEquipmentcode("SC1");
                        }if (substring.equals("003") || substring.equals("004")){
                            taskIm.setEquipmentcode("SC2");
                        }if (substring.equals("005") || substring.equals("006")){
                            taskIm.setEquipmentcode("SC3");
                        }
                    }else {
                        log.info(code+":该任务好集配申请储位失败！");
                    }
                    taskIm.setAttr7(TASK_BIN_S);
                    taskIm.setAttr8(TASK_BIN_H);
                }
            }
        }else {
            String orderTypeDict = dictService.getTextByCode("is_express_no_tar_storage", "Y");
            if (orderTypeDict.equals(TASK_OM_DBCK2B)){
                if (StringUtil.isNotEmpty(taskIm1.getExpressNo())){
                    taskIm.setTarStorage(taskIm1.getExpressNo());
                }else {
                    taskIm.setTarStorage(binNo);
                }
            }else {
                taskIm.setTarStorage(binNo);
            }
            taskIm.setPriority("0");
            taskIm.setTarType(storeType);
        }
        taskIm.setTaskNum(stock.getStockNum());
        taskIm.setTaskUnit(stock.getUnit());
        taskIm.setCompleteNum(new BigDecimal("0"));
        taskIm.setIsChange(0);
        taskIm.setReqUser(USER_DATA_AUTH_ADMIN);
        taskIm.setOperUser(USER_DATA_AUTH_ADMIN);

        String isfupan = sysDictService.getTextByCode("TaskImPeizhi", "isChuangJianRen");
        if ("Y".equals(isfupan)) {
            taskIm.setOperUser(login.getUsername());
            taskIm.setReqUser(login.getUsername());
        }
        taskIm.setReqTime(new Date());
        taskIm.setOperTime(new Date());
        taskIm.setDealStatus("");
        taskIm.setIsUnnormal(0);
        taskIm.setProduceBatchNo(stock.getProduceBatchNo());
        taskIm.setImBatchNo(stock.getImBatchNo());
        taskIm.setFileId("");
        taskIm.setRemark("");
        taskIm.setTaskStatus(TASK_STATUS_WWC);
        taskIm.setSourceStackNo(stock.getStackNo());
        taskIm.setStackNo(stock.getStackNo());
        taskIm.setIsYueku("");
        taskIm.setMaterialCode(stock.getMaterialCode());
        taskIm.setMaterialName(stock.getMaterialName());
        taskIm.setWarehouseCode(stock.getWarehouseCode());
        taskIm.setSupplierCode(stock.getSupplierCode());
        taskIm.setSupplierName(stock.getSupplierName());
        taskIm.setConfirmNum(new BigDecimal("0"));
        taskIm.setLinkId(taskIm1.getId());
        taskIm.setSongjianFlag("");
        taskIm.setYuekuId("");
        taskIm.setFxFlag("");
        taskIm.setWorkClassDate(new Date());
        taskIm.setImGoodsType(stock.getUseType());
        taskIm.setBoxNum(stock.getStockNum().intValue());
        taskIm.setImDate(stock.getImDate());
        taskIm.setBoxCode(stock.getStackNo());
        taskIm.setBinv(stock.getBinv());
        this.save(taskIm);
    }

    @Override
    public List<BusiTaskIm> getYuekuListByGoodsNo(String materialCode,String supplierCode,String warehouseCode) {
        List<BusiTaskIm> yuekus = getYuekuListByGoodsNo(materialCode,supplierCode,warehouseCode, 9999,null);
        return yuekus;
    }

    public List<BusiTaskIm> getYuekuListByGoodsNo(String materialCode,String supplierCode,String warehouseCode,Integer pageSize,String imGoodsType) {
        BusiTaskIm yueku = null;
        QueryWrapper<BusiTaskIm> qw1 = new QueryWrapper<>();
        qw1.eq("Is_Yueku",1);
        qw1.eq("Task_Type",CommonConstant.TASK_TYPE_YUEKU);
        qw1.eq("Goods_No",materialCode);
        if (StringUtils.isNotBlank(supplierCode)) {
            qw1.eq("suply_code",supplierCode);
        }
        qw1.eq("warehouse_code",warehouseCode);
        if (StringUtils.isNotBlank(imGoodsType)) {
            qw1.eq("im_goods_type",imGoodsType);
        }

        qw1.eq("task_status", TASK_STATUS_WWC);
        qw1.apply("TASK_NUM > COMPLETE_NUM");

        qw1.last("ORDER BY cast(priority as  DECIMAL (10, 0)) DESC,appro_time asc  ");

        Page<BusiTaskIm> page1 = new Page<BusiTaskIm>(1, pageSize);

        return taskImService.page(page1, qw1).getRecords();
    }

    @Override
    public List<BusiTaskIm> getYuekuListByTaskNo(String taskNo) {
        List<BusiTaskIm> yuekus = getYuekuByTaskNoList(taskNo, 9999);

        if (yuekus == null){
            yuekus = new ArrayList<>();
        }
        return yuekus;
    }

    @Override
    public int getJianyanByStackNo(String stackNo) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getStackNo,stackNo);
        qwTaskIm.eq(BusiTaskIm::getTaskType,TASK_TYPE_JIANYAN);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
        return count(qwTaskIm);
    }

    @Override
    public List<BusiTaskIm> getTaskListByUnique(String uniqueNo) {
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getAttr4,uniqueNo);
        qwTask.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
        return list(qwTask);
    }


    public void generateJianyanByTaskHisId(String taskId){

        BusiTaskIm taskIm = getById(taskId);
        if (taskIm == null || CommonConstant.TASK_TYPE_JIANYAN.equals(taskIm.getTaskType()) || CommonConstant.TASK_TYPE_NARU.equals(taskIm.getTaskType())) {
            return;
        }
        String taskType = taskIm.getTaskType();

        BaseGoods goods = baseGoodsService.getByGoodsNo(taskIm.getMaterialCode());

        if (goods == null) {
            return;
        }

        String goodsType = goods.getGoodsType();
        BaseCheckitem checkitem = checkitemService.getByTaskType(goodsType, taskType);

        if (checkitem == null) {
            return;
        }

        String checkCode = checkitem.getCheckCode();
        List<BaseCheckDesc> checkDescs = checkDescService.getByCheckCode(checkCode);

        if (CollectionUtils.isEmpty(checkDescs)){
            return;
        }
        // 生成检验任务
        generateTaskJianyan(taskIm,CommonConstant.TASK_TYPE_JIANYAN,CommonConstant.STOCK_STATUS_JY);

    }
    @Override
    public synchronized void BatchOpTaskType(String LinkNo,String userName,String taskType){
        String code = LinkNo;
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo, code);
        qwTaskIm.eq(BusiTaskIm::getTaskType, taskType);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
        List<BusiTaskIm> list = busiTaskImMapper.selectList(qwTaskIm);
        if(CollectionUtils.isEmpty(list)){
            return;
//            throw new JeecgBootException("任务不存在，请检查");
        }
        for (BusiTaskIm busiTaskIm : list) {
            BusiTaskIm byId1 = busiTaskImMapper.selectById(busiTaskIm.getId());
            if(!TASK_STATUS_WWC.equals(byId1.getTaskStatus())){
                continue;
            }
            ApiEntity apiEntity = buildEntity(busiTaskIm,userName)  ;
            try{
                log.info("手工投料单自动完成任务开始："+busiTaskIm.getTaskNo());
                wmsPdaService.updaeTaskType01(apiEntity);
                log.info("手工投料单自动完成任务结束："+busiTaskIm.getTaskNo());
            }catch (Exception e){
                log.info("手工投料单自动完成任务操作错误:"+busiTaskIm.getTaskNo(),e);
            }
        }
    }

    @Override
    public BusiTaskIm getByLineItemNo(String linkNo) {
        return busiTaskImMapper.getByLineItemNo(linkNo);
    }

    private ApiEntity buildEntity(BusiTaskIm busiTaskIm,String userName){
        ApiEntity apiEntity = new ApiEntity();
        apiEntity.setListType(busiTaskIm.getTaskType());
        apiEntity.setUserNO(userName);
        apiEntity.setQuery01(busiTaskIm.getLinkNo());
        apiEntity.setQuery02(busiTaskIm.getSupplierCode());
        apiEntity.setQuery03(busiTaskIm.getSupplierName());
        apiEntity.setQuery04(busiTaskIm.getMaterialCode());
        apiEntity.setQuery05(busiTaskIm.getMaterialName());
        apiEntity.setQuery06(busiTaskIm.getSourceStorage());
        apiEntity.setQuery07(busiTaskIm.getTaskNum().toString());
        apiEntity.setQuery08(busiTaskIm.getTaskUnit());
        apiEntity.setQuery09(busiTaskIm.getBinv());
        apiEntity.setQuery10(busiTaskIm.getImBatchNo());
        apiEntity.setQuery11(busiTaskIm.getSourceStackNo());
        apiEntity.setQuery12(busiTaskIm.getImGoodsType());
        apiEntity.setQuery29(busiTaskIm.getTaskType());
        if(TASK_TYPE_JIPEI.equals(busiTaskIm.getTaskType())){
            apiEntity.setQuery03(busiTaskIm.getSourceStorage());
            apiEntity.setQuery27(busiTaskIm.getSourceStackNo());
        }
        if(TASK_TYPE_FALIAO.equals(busiTaskIm.getTaskType())){
            apiEntity.setListType("xiajia");
            apiEntity.setQuery29("xiajia");
            apiEntity.setQuery08(busiTaskIm.getSourceStackNo());
            apiEntity.setQuery11(busiTaskIm.getSourceStackNo());
        }
        apiEntity.setQuery30("确认");
        return apiEntity;
    }

}
