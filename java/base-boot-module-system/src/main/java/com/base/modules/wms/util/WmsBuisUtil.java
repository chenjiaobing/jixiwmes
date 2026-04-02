package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.busi.mapper.BusiTaskImHisMapper;
import com.base.modules.wms.busi.mapper.BusiTaskImMapper;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.service.IBusiUnnormalService;
import com.base.modules.wms.busi.service.impl.BusiStockServiceImpl;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.di.entity.DiItLog;
import com.base.modules.wms.di.service.IDiItLogService;
import com.base.modules.wms.ot.entity.OtRecheckTask;
import com.base.modules.wms.ot.service.IOtRecheckTaskService;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsBuisUtil {
    @Autowired
    private  WmsRedisUtil wmsRedisUtil;
    @Resource
    private BusiTaskImHisMapper busiTaskImHisMapper;
    @Autowired
    private IOtRecheckTaskService otRecheckTaskService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiUnnormalService busiUnnormalService;
    @Resource
    private BusiTaskImMapper taskImMapper;
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IDiItLogService diItLogService;
    @Autowired
    private BusiStockServiceImpl busiStockService;
    @Async
    public void genrecheckBytaskid(String taskid) {
        boolean res = true;
        LoginUser sysUser = null;
        try {
            sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            sysUser = new LoginUser();
            sysUser.setWorkNo(BUSI_DEFAULT_CREATE_BY);
            sysUser.setUsername(BUSI_DEFAULT_CREATE_BY);
            sysUser.setRealname(BUSI_DEFAULT_CREATE_BY);
        }
        BusiTaskImHis busiTaskImHis = busiTaskImHisMapper.selectById(taskid);
        if (busiTaskImHis != null) {
            LambdaQueryWrapper<BaseGoods> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BaseGoods::getMaterialCode, busiTaskImHis.getMaterialCode());
            List<BaseGoods> list = baseGoodsService.list(queryWrapper);
            boolean isrecheck = true;
            for (BaseGoods baseGoods : list) {
                if (baseGoods.getIsRecheck() == null) {
                    isrecheck = false;
                    break;
                }
                if (!(1 == baseGoods.getIsRecheck())) {
                    isrecheck = false;
                    break;
                }
            }
            if (!isrecheck) {
                return ;
            }
            OtRecheckTask otRecheckTask = new OtRecheckTask();
            String taskNo = generateCodeUtil.generateCode("otinsp_task", CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
            //稽核任务相关
            otRecheckTask.setTaskNo(taskNo);
            otRecheckTask.setTaskType(CommonConstant.TASK_TYPE_RECHECH);
            otRecheckTask.setItemTaskNo("10");
            otRecheckTask.setItemTaskType(CommonConstant.TASK_TYPE_RECHECH);
            //关联信息
            otRecheckTask.setLinkNo(busiTaskImHis.getLinkNo());
            otRecheckTask.setLinkType(busiTaskImHis.getLinkType());
            otRecheckTask.setLinkLineItemNo(busiTaskImHis.getLinkLineItemNo());
            //用户相关
            otRecheckTask.setReqUser(busiTaskImHis.getReqUser());
            otRecheckTask.setReqUserName(busiTaskImHis.getReqUser());
            try {
                //查找操作人
                otRecheckTask.setOperUser(sysUser.getUsername());
                otRecheckTask.setOperUserName(sysUser.getRealname());
            } catch (Exception e) {
                e.printStackTrace();
            }
            otRecheckTask.setTaskStartTime(new Date());
            otRecheckTask.setTaskEndTime(new Date());
            otRecheckTask.setSourceType(busiTaskImHis.getTarType());
            otRecheckTask.setSourceStorage(busiTaskImHis.getTarStorage());
            otRecheckTask.setSupplierCode(busiTaskImHis.getSupplierCode());
            otRecheckTask.setSupplierName(busiTaskImHis.getSupplierName());
            otRecheckTask.setMaterialCode(busiTaskImHis.getMaterialCode());
            otRecheckTask.setMaterialName(busiTaskImHis.getMaterialName());
            otRecheckTask.setContainerCode(busiTaskImHis.getStackNo());
            otRecheckTask.setUnit(busiTaskImHis.getTaskUnit());
            otRecheckTask.setImBatchNo(busiTaskImHis.getImBatchNo());
            otRecheckTask.setTaskNum(busiTaskImHis.getCompleteNum());
            otRecheckTask.setRecheckUser(BUSI_DEFAULT_CREATE_BY);
            try {
                String bc = WmsUtil.getBc(new Date());
                String operuser = imService.getOperUser(new Date(), bc, CommonConstant.TASK_TYPE_RECHECH, taskNo,busiTaskImHis.getMaterialCode(),CommonConstant.PRIORITY_0,null,otRecheckTask.getWarehouseCode(),otRecheckTask.getSourceStorage(),otRecheckTask.getSupplierCode());
                otRecheckTask.setRecheckUser(operuser);
            } catch (Exception e) {

            }
            //形成稽核明细
            String checkcont = "";
            checkcont = "件号：" + otRecheckTask.getMaterialCode() + "-" + otRecheckTask.getMaterialName();
            checkcont += ";数量：" + busiTaskImHis.getTaskNum().toString();
            otRecheckTask.setRecheckName(checkcont); //核查明细
            //设置默认值
            otRecheckTask.setRecheckNo("");
            otRecheckTask.setRecheckDesc("");
            otRecheckTask.setRecheckRemark("");
            otRecheckTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
            //保存稽核任务
            otRecheckTaskService.save(otRecheckTask);

        }

    }

    public boolean genrecheckByUnnormalid(String unnormalid) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean res = true;
        BusiUnnormal busiUnnormal = busiUnnormalService.getById(unnormalid);
        if (busiUnnormal != null) {
            OtRecheckTask otRecheckTask = new OtRecheckTask();
            String taskNo = generateCodeUtil.generateCode("otinsp_task", CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
            //稽核任务相关
            otRecheckTask.setTaskNo(taskNo);
            otRecheckTask.setTaskType(CommonConstant.TASK_TYPE_RECHECH);
            otRecheckTask.setItemTaskNo("10");
            otRecheckTask.setItemTaskType(CommonConstant.TASK_TYPE_RECHECH);
            //关联信息
            otRecheckTask.setLinkNo(busiUnnormal.getLinkNo());
            otRecheckTask.setLinkType(busiUnnormal.getLinkType());
            otRecheckTask.setLinkLineItemNo(busiUnnormal.getLinkLineItemNo());
            //用户相关
            otRecheckTask.setReqUser(busiUnnormal.getReportUser());
            otRecheckTask.setReqUserName(busiUnnormal.getReportUser());
            try {
                //查找操作人
                otRecheckTask.setOperUser(sysUser.getUsername());
                otRecheckTask.setOperUserName(sysUser.getRealname());
            } catch (Exception e) {
                e.printStackTrace();
            }
            otRecheckTask.setTaskStartTime(new Date());
            otRecheckTask.setTaskEndTime(new Date());
            LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BusiTaskIm::getLinkNo, busiUnnormal.getLinkNo());
            queryWrapper.eq(BusiTaskIm::getLinkType, busiUnnormal.getLinkType());
            queryWrapper.eq(BusiTaskIm::getLineItemNo, busiUnnormal.getLinkLineItemNo());
            List<BusiTaskIm> list = taskImMapper.selectList(queryWrapper);
            boolean ishastask = false;
            for (BusiTaskIm busiTaskIm : list) {
                otRecheckTask.setContainerCode(busiTaskIm.getStackNo());
                otRecheckTask.setUnit(busiTaskIm.getTaskUnit());
                otRecheckTask.setImBatchNo(busiTaskIm.getImBatchNo());
                otRecheckTask.setTaskNum(busiTaskIm.getCompleteNum());

                otRecheckTask.setSourceType(busiTaskIm.getSourceType());
                otRecheckTask.setSourceStorage(busiTaskIm.getSourceStorage());
                otRecheckTask.setSupplierCode(busiTaskIm.getSupplierCode());
                otRecheckTask.setSupplierName(busiTaskIm.getSupplierName());
                otRecheckTask.setMaterialCode(busiTaskIm.getMaterialCode());
                otRecheckTask.setMaterialName(busiTaskIm.getMaterialName());
                otRecheckTask.setWarehouseCode(busiTaskIm.getWarehouseCode());
                ishastask = true;
            }
            otRecheckTask.setRecheckUser(BUSI_DEFAULT_CREATE_BY);
            try {
                String bc = WmsUtil.getBc(new Date());
                String operuser = imService.getOperUser(new Date(), bc, CommonConstant.TASK_TYPE_RECHECH, taskNo,otRecheckTask.getMaterialCode(),CommonConstant.PRIORITY_0,null,otRecheckTask.getWarehouseCode(),otRecheckTask.getSourceStorage(),otRecheckTask.getSupplierCode());
                otRecheckTask.setRecheckUser(operuser);
            } catch (Exception e) {
            }
            //形成稽核明细
            String checkcont = "";
            if (ishastask){
                checkcont = "件号：" + otRecheckTask.getMaterialCode() + "-" + otRecheckTask.getMaterialName();
                checkcont = ";数量：" + otRecheckTask.getTaskNum().toString();
            }else{
                checkcont = busiUnnormal.getUnnarmalDesc();
            }
            otRecheckTask.setRecheckName(checkcont); //核查明细
            //设置默认值
            otRecheckTask.setRecheckNo("");
            otRecheckTask.setRecheckDesc("");
            otRecheckTask.setRecheckRemark("");
            otRecheckTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
            //保存稽核任务
            otRecheckTaskService.save(otRecheckTask);
        }
        return res;
    }


    public void changeStockFreezeStatus(String stackNo,String freezeStatus){
        if(StringUtil.isEmpty(stackNo)||StringUtil.isEmpty(freezeStatus)){
            return;
        }
        LambdaUpdateWrapper<BusiStock> busiStockLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        busiStockLambdaUpdateWrapper.eq(BusiStock::getStackNo, stackNo);
        busiStockLambdaUpdateWrapper.set(BusiStock::getFreezeStatus, freezeStatus);
        busiStockService.update(busiStockLambdaUpdateWrapper);
    }




    public  List<String>   getBinsByGoodsStorTypeNo(String GoodsStorTypeNo){
        List<String> binNos = new ArrayList<>();
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getGoodsStorTypeNo, GoodsStorTypeNo);
        qwBin.orderByAsc(BaseBin::getBinNo);
        List<BaseBin> bins = binService.list(qwBin);
        for (BaseBin bin : bins) {
            String binNo = bin.getBinNo();
            if (binNo.endsWith("L")){
                binNo = binNo.substring(0,binNo.lastIndexOf("L"));
            }else if (binNo.endsWith("R")){
                binNo = binNo.substring(0,binNo.lastIndexOf("R"));
            }
            if (!binNos.contains(binNo)){
                binNos.add(binNo);
            }
        }
        return binNos;
    }
     //通过BOM更新物料车型信息
    public  void  changeBaseGoodsCarType(String materialCode,String carType){
        LambdaQueryWrapper<BaseGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BaseGoods::getMaterialCode, materialCode);
        List<BaseGoods> list = baseGoodsService.list(queryWrapper);
        for (BaseGoods baseGoods : list) {
            String oldCarType = baseGoods.getGoodsGroupOut();//车型
            if(StringUtil.isEmpty(oldCarType)){
                if(StringUtil.isNotEmpty(carType)){
                    baseGoods.setGoodsGroupOut(carType);
                }else{
                    continue;
                }
            }else{
              boolean isexistcartype=   StringUtil.strPos(oldCarType,carType);
              if (isexistcartype){
                  continue;
              }else {
                  oldCarType =oldCarType +","+carType;
                  baseGoods.setGoodsGroupOut(oldCarType);
              }
            }
            baseGoodsService.updateById(baseGoods);
        }
    }


    public  void savelog(String diitno,String
            diitname,
                         String data,String res){

        try{
            DiItLog diItLog = new DiItLog();
            diItLog.setCreateTime(new Date());
            diItLog.setDiItNo(diitno);
            diItLog.setDiItName(diitname);
            diItLog.setRemark("");
            diItLog.setDiSdata(data );
            diItLog.setDiSstatus("");
            diItLog.setDiDrundata(res);
            diItLog.setDiDrunstatus("");
            diItLogService.save(diItLog);
        }catch (Exception e){

        }
    }

    public String getDefaultUnit(String warehouseCode){

        ConfWhControl whControl = (ConfWhControl) wmsRedisUtil.queryConfTableType("conf_wh_control",warehouseCode,null, null, null, null, null, null, null, null, null);
        String defaultUnit = whControl.getTimeUnit();
        if (StringUtils.isBlank(defaultUnit)){
            defaultUnit = DATE_UNIT_MM;
        }
        return defaultUnit;
    }
}
