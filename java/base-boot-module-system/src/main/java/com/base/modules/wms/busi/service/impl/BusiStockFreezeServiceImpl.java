package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.mapper.BusiStockFreezeMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsBuisUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activiti.service.IActBusinessService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.base.common.constant.CommonConstant.BUSI_STATUS_ONE;
import static com.base.common.constant.CommonConstant.IS_ACT_BIN_FREEZE_ACTIVE;

/**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
@Service
public class BusiStockFreezeServiceImpl extends ServiceImpl<BusiStockFreezeMapper, BusiStockFreeze> implements IBusiStockFreezeService {

    @Autowired
    private ILwPushItemService lwPushItemService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IActBusinessService actBusinessService;
    @Autowired
    private BusiStockFreezeMapper stockFreezeMapper;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBaseBinService binService;

    @Override
    public BusiStockFreeze querySumNum(ApiEntity busiStock) {
        return stockFreezeMapper.querySumNum(busiStock);
    }

    @Override
    public boolean checkFreezeByStackNo(String stackNo) {
        return stockFreezeMapper.checkStockFreeze(stackNo);
    }

    @Override
    public void addStockFreezelw(BusiStockFreeze stockFreeze) {
        List<BusiStock> stocks = stockFreeze.getStocks();
        if (stocks != null && stocks.size() > 0) {
            // 这里冻结选中的
            for (BusiStock stock : stocks) {
                generateStockFreeze("-1",stock,stockFreeze.getFreezeType());
            }
        }else{
            // 这里冻结全部
            String materialCode = stockFreeze.getMaterialCode();
            String supplierCode = stockFreeze.getSupplierCode();
            Page<BusiStock> page = new Page<>(1,999999);
            BusiStock busiStock = new BusiStock();
            busiStock.setMaterialCode(materialCode);
            busiStock.setSupplierCode(supplierCode);
            List<BusiStock> list = stockService.getStockListPage(page, busiStock).getRecords();
            for (BusiStock stock : list) {
                generateStockFreeze("-1",stock,stockFreeze.getFreezeType());
            }
        }
    }
    @Override
    public void addStockFreeze(BusiStockFreeze stockFreeze) {
        List<BusiStock> stocks = stockFreeze.getStocks();
        if (stocks != null && stocks.size() > 0) {

            // 这里冻结选中的
            for (BusiStock stock : stocks) {
                String s = generateStockFreeze2("0", stock, stockFreeze.getFreezeType());
                Result<?> result = lwPushItemService.postDataTosxSap(s,"dj",null,null,null);
            }
        }else{
            // 这里冻结全部
            String materialCode = stockFreeze.getMaterialCode();
            String supplierCode = stockFreeze.getSupplierCode();
            Page<BusiStock> page = new Page<>(1,999999);
            BusiStock busiStock = new BusiStock();
            busiStock.setMaterialCode(materialCode);
            busiStock.setSupplierCode(supplierCode);
            List<BusiStock> list = stockService.getStockListPage(page, busiStock).getRecords();
            for (BusiStock stock : list) {
                generateStockFreeze("0",stock,stockFreeze.getFreezeType());
                Result<?> result = lwPushItemService.postDataTosxSap(stock.getImBatchNo(),null,null,null,null);
            }
        }
    }

    /**
     *
     * @param taskIm 查询条件
     * @return 返回true为当前库存已冻结 不可操作
     */
    @Override
    public boolean checkStockFreeze(BusiTaskIm taskIm) {
        String materialCode = taskIm.getMaterialCode();
        String supplierCode = taskIm.getSupplierCode();
        String sourceStorage = taskIm.getSourceStorage();
        String stackNo = taskIm.getStackNo();
        String binv = taskIm.getBinv();
        String produceBatchNo = taskIm.getProduceBatchNo();

        LambdaQueryWrapper<BusiStockFreeze> qwFreeze = new LambdaQueryWrapper<>();
        qwFreeze.eq(BusiStockFreeze::getMaterialCode,materialCode);
        if (StringUtils.isNotBlank(supplierCode)) {
            qwFreeze.eq(BusiStockFreeze::getSupplierCode,supplierCode);
        }
        if (StringUtils.isNotBlank(binv)) {
            qwFreeze.eq(BusiStockFreeze::getStorageCode,binv);
        }
        if (StringUtils.isNotBlank(sourceStorage)) {
            qwFreeze.eq(BusiStockFreeze::getStorageCode,sourceStorage);
        }
        if (StringUtils.isNotBlank(produceBatchNo)) {
            qwFreeze.eq(BusiStockFreeze::getProduceBatchNo,produceBatchNo);
        }
        if (StringUtils.isNotBlank(stackNo)){
            qwFreeze.eq(BusiStockFreeze::getStackNo, stackNo);
        }
        qwFreeze.eq(BusiStockFreeze::getFreezeStatus,"0");
        qwFreeze.eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG);

        int count = this.count(qwFreeze);
        if (count > 0){
            return true;
        }else {
            if (isActBin(null,sourceStorage)){
                return true;
            }
        }
        return isActSpread(stackNo);
    }

    /**
     *
     * @return 返回true为当前库存已冻结 不可操作
     */
    @Override
    public boolean checkStockFreeze(String stackNo) {
        if (StringUtils.isBlank(stackNo)){
            return false;
        }
        int count = 0;
        LambdaQueryWrapper<BusiStockFreeze> qwFreeze = new LambdaQueryWrapper<>();
        qwFreeze.eq(BusiStockFreeze::getFreezeStatus,"0");
        qwFreeze.eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG);
        qwFreeze.in(BusiStockFreeze::getStackNo, Arrays.asList(stackNo.split(",")));
        count = this.count(qwFreeze);
        if (count > 0){
            return true;
        }else {
            if (isActBin(stackNo, null)) {
                return true;
            }
        }

        return isActSpread(stackNo);
    }

    private boolean isActSpread(String stackNo){
        boolean flag = false;
        String spread = sysDictService.queryDictTextByKey(CommonConstant.IS_ACT_BIN_FREEZE, CommonConstant.IS_ACT_FREEZE_SPREAD);
        if (StringUtils.isNotBlank(spread)){
            String[] split = spread.split(",");
            int length = split.length;
            if (length >= 7){
                String isWhNo = split[0];
                String isBinNo = split[0];
                String isSup = split[0];
                String isGoods = split[0];
                String isStackNo = split[0];
                String isImBath = split[0];
                String isProBath = split[0];
                List<BusiStockWv> list = stockWvService.getListByStackNoNotNullBin(stackNo);
                if (list != null && !list.isEmpty()){
                    BusiStockWv stockWv = list.get(0);
                    LambdaQueryWrapper<BusiStockFreeze> qwFreeze = new LambdaQueryWrapper<>();
                    qwFreeze.eq(BusiStockFreeze::getFreezeStatus,"0");
                    qwFreeze.eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG);
                    if (BUSI_STATUS_ONE.equals(isWhNo)){
                        if (StringUtils.isNotBlank(stockWv.getWarehouseCode())) {
                            qwFreeze.eq(BusiStockFreeze::getWarehouseCode, stockWv.getWarehouseCode());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isBinNo)){
                        if (StringUtils.isNotBlank(stockWv.getStorageCode())) {
                            qwFreeze.eq(BusiStockFreeze::getStorageCode, stockWv.getStorageCode());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isSup)){
                        if (StringUtils.isNotBlank(stockWv.getSupplierCode())) {
                            qwFreeze.eq(BusiStockFreeze::getSupplierCode, stockWv.getSupplierCode());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isGoods)){
                        if (StringUtils.isNotBlank(stockWv.getMaterialCode())) {
                            qwFreeze.eq(BusiStockFreeze::getMaterialCode, stockWv.getMaterialCode());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isStackNo)){
                        if (StringUtils.isNotBlank(stockWv.getStackNo())) {
                            qwFreeze.eq(BusiStockFreeze::getStackNo, stockWv.getStackNo());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isImBath)){
                        if (StringUtils.isNotBlank(stockWv.getImBatchNo())) {
                            qwFreeze.eq(BusiStockFreeze::getImBatchNo, stockWv.getImBatchNo());
                        }
                    }
                    if (BUSI_STATUS_ONE.equals(isProBath)){
                        if (StringUtils.isNotBlank(stockWv.getProduceBatchNo())) {
                            qwFreeze.eq(BusiStockFreeze::getProduceBatchNo, stockWv.getProduceBatchNo());
                        }
                    }
                    int count = this.count(qwFreeze);
                    if (count > 0){
                        flag = true;
                    }
                }
            }
        }
        return flag;
    }

    private boolean isActBin(String stackNo,String sourceStorage){
        String text = sysDictService.queryDictTextByKey(CommonConstant.IS_ACT_BIN_FREEZE, IS_ACT_BIN_FREEZE_ACTIVE);
        if (StringUtils.isNotBlank(text)){
            if (StringUtils.isNotBlank(stackNo)){
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                qwStockWv.ne(BusiStockWv::getStorageCode, "");
                qwStockWv.isNotNull(BusiStockWv::getStorageCode);
                List<BusiStockWv> list = stockWvService.list(qwStockWv);
                for (BusiStockWv stockWv : list) {
                    String code = stockWv.getStorageCode();
                    BaseBin bin = binService.getByBinNoOrRfid(code);
                    if (bin != null){
                        int stopUsing = bin.getStopUsing() != null ? bin.getStopUsing() : 0;
                        if (1 == stopUsing){
                            return true;
                        }
                    }
                }
            }else{
                if (StringUtils.isNotBlank(sourceStorage)) {
                    BaseBin bin = binService.getByBinNoOrRfid(sourceStorage);
                    if (bin != null){
                        int stopUsing = bin.getStopUsing() != null ? bin.getStopUsing() : 0;
                        return 1 == stopUsing;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void stockThaw(BusiStockFreeze busiStockFreeze) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String[] ids = busiStockFreeze.getId().split(",");
        List<String> arr = new ArrayList<>();
        String code = generateCodeUtil.generateCode(CommonConstant.BUSI_STOCK_FREEZE,"SXJD");
        for (String id : ids) {
            BusiStockFreeze freeze = this.getById(id);
            arr.add(freeze.getAttr1());
            // 解除冻结
            if ("1".equals(freeze.getFreezeStatus()) || "审批中".equals(freeze.getActStatus())){
                // 已解除冻结的不在操作
                continue;
            }
            freeze.setFreezeStatus("1");
            try{
                wmsBuisUtil.changeStockFreezeStatus(busiStockFreeze.getStackNo(),busiStockFreeze.getFreezeStatus());
            }catch (Exception e){
                e.printStackTrace();
            }
            freeze.setJdDesc(busiStockFreeze.getJdDesc());
            freeze.setJdRemark(busiStockFreeze.getJdRemark());
            freeze.setJdTime(new Date());
            freeze.setJdUser(login.getWorkNo());
            freeze.setAttr3(code);
            this.updateById(freeze);
            // TODO 解除冻结的同时发起工作流审批
            actBusinessService.startAct(CommonConstant.ACT_LC_KEY_JDKC,CommonConstant.TABLE_NAME_BUSI_STOCK_FREEZE,freeze.getId(),0,null);
        }
            Result<?> result = lwPushItemService.postDataTosxSap(code,"jd",null,null,null);

    }

    @Override
    public Map<String, String> getStatusTotal() {
        return stockFreezeMapper.getStatusTotal();
    }


    private void generateStockFreeze(String status ,BusiStock stock, String freezeType){
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiStockFreeze freeze = new BusiStockFreeze();
        BeanUtils.copyProperties(stock,freeze);
        String code = generateCodeUtil.generateCode(CommonConstant.BUSI_STOCK_FREEZE,"SXZBDJ");
        freeze.setId(null);
        freeze.setCreateBy(null);
        freeze.setCreateTime(null);
        freeze.setUpdateBy(null);
        freeze.setUpdateTime(null);
        freeze.setSysOrgCode(null);

        freeze.setFreezeStatus(status);
        freeze.setFreezeType(freezeType);
        freeze.setFreezeTime(new Date());
        freeze.setFreezeUser(login.getWorkNo());
        freeze.setActStatus("审批通过");
        freeze.setAttr1(code);
        this.save(freeze);
        if(freeze.getActStatus().equals("审批中")){
            this.save(freeze);
            if(status.equals("0")){
                actBusinessService.startAct(CommonConstant.ACT_LC_KEY_KCDJ,CommonConstant.TABLE_NAME_BUSI_STOCK_FREEZE,freeze.getId(),0,null);
            }
        }
    }
    private String generateStockFreeze2(String status ,BusiStock stock, String freezeType){
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiStockFreeze freeze = new BusiStockFreeze();
        BeanUtils.copyProperties(stock,freeze);
        String code = generateCodeUtil.generateCode(CommonConstant.BUSI_STOCK_FREEZE,"SXZBDJ");
        freeze.setId(null);
        freeze.setCreateBy(null);
        freeze.setCreateTime(null);
        freeze.setUpdateBy(null);
        freeze.setUpdateTime(null);
        freeze.setSysOrgCode(null);

        freeze.setFreezeStatus(status);
        freeze.setFreezeType(freezeType);
        freeze.setFreezeTime(new Date());
        freeze.setFreezeUser(login.getWorkNo());
        freeze.setActStatus("审批通过");
        freeze.setAttr1(code);
        this.save(freeze);
        if(freeze.getActStatus().equals("审批中")){
            this.save(freeze);
            if(status.equals("0")){
                actBusinessService.startAct(CommonConstant.ACT_LC_KEY_KCDJ,CommonConstant.TABLE_NAME_BUSI_STOCK_FREEZE,freeze.getId(),0,null);
            }
        }
        return code;
    }
}
