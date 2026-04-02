package com.base.boot.basecloud.wms.inbound.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.boot.basecloud.wms.inbound.entity.*;
import com.base.boot.basecloud.wms.inbound.mapper.BusiShouhuoConfirmMapper;
import com.base.boot.basecloud.wms.inbound.service.*;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsStockUtil;
import com.base.modules.wms.util.WmsUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 收货确认表
 * @Author: base-boot
 * @Date: 2022-07-27
 * @Version: V1.0
 */
@Service
public class BusiShouhuoConfirmServiceImpl extends ServiceImpl<BusiShouhuoConfirmMapper, BusiShouhuoConfirm> implements IBusiShouhuoConfirmService {

    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private BusiShouhuoConfirmMapper shouhuoConfirmMapper;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private IBusiStockService busiStockService;

    @Override
    public void generateShouConfirm(String taskImHisId, String tarTypein) {
        BusiTaskImHis taskIm1 = taskImHisService.getById(taskImHisId);

        String tarType = taskIm1.getTarType();
        if (StringUtil.isNotEmpty(tarTypein)) {
            tarType = tarTypein;
        }
        ConfStorType confStorType = wmsRedisUtil.queryStorType(tarType, taskIm1.getWarehouseCode());
        if (confStorType == null) {
            return;
        }
        String stockType = confStorType.getStockType();
        int logicStorTypeIs = confStorType.getLogicStorTypeIs() != null ? confStorType.getLogicStorTypeIs() : 0;
        BaseGoodsTransportStor tar = wmsGoodsUtil.getGoodsTrans(taskIm1.getWarehouseCode(), taskIm1.getMaterialCode(), taskIm1.getSupplierCode(), tarType);

        // 通过存储类型的库存类型来区分不同的确认交接单是否操作库存下线
        if (STOCK_STATUS_XX.equals(stockType)
                && logicStorTypeIs == 0){
            if (tar != null && BUSI_STATUS_ONE.equals(tar.getIsConfirm())) {
                // 此种物料需要交接的生成交接单在交接单确认时下线库存
                String linkNo = taskIm1.getLinkNo();
                String lineItemNo = taskIm1.getLinkLineItemNo();
                BusiOmInfo omInfo = omInfoService.getByLineItemNo(linkNo, lineItemNo);
                if (omInfo != null) {
                    BusiShouhuoConfirm shouhuoConfirm = this.getByLinkNo(linkNo, lineItemNo);
                    if (shouhuoConfirm == null) {
                        shouhuoConfirm = new BusiShouhuoConfirm();
                        shouhuoConfirm.setAttr1(taskIm1.getTaskType());
                        shouhuoConfirm.setAttr2(BUSI_STATUS_ONE);
                        shouhuoConfirm.setTaskNo(omInfo.getOmNo());
                        shouhuoConfirm.setTaskNum(omInfo.getPlanNum());
                        shouhuoConfirm.setShNum(new BigDecimal("0"));
                        shouhuoConfirm.setMaterialCode(omInfo.getMaterialCode());
                        shouhuoConfirm.setMaterialName(omInfo.getMaterialName());
                        shouhuoConfirm.setSupplyNo(omInfo.getSupplierCode());
                        shouhuoConfirm.setSupplierName(omInfo.getSupplierName());
                        shouhuoConfirm.setSourceStorage(taskIm1.getSourceStorage());
                        shouhuoConfirm.setTarStorage(taskIm1.getTarStorage());
                        shouhuoConfirm.setWorkClass(taskIm1.getWorkClass());
                        shouhuoConfirm.setWorkClassDate(taskIm1.getWorkClassDate());
                        shouhuoConfirm.setLinkNo(omInfo.getOmNo());
                        shouhuoConfirm.setLinkType(taskIm1.getLinkType());
                        shouhuoConfirm.setLinkLineItemNo(omInfo.getLineItemNo());

                        String bc = WmsUtil.getBc(new Date());
                        String operuser = imService.getOperUser(new Date(), bc, CommonConstant.TASK_TYPE_JJDRW, taskIm1.getLinkNo(), taskIm1.getMaterialCode(), CommonConstant.PRIORITY_0, null, taskIm1.getWarehouseCode(), taskIm1.getTarStorage(), taskIm1.getSupplierCode());

                        shouhuoConfirm.setOperUser(operuser);
                        shouhuoConfirm.setStatus("未确认");
                        shouhuoConfirm.setStackNo(taskIm1.getStackNo());
                        this.save(shouhuoConfirm);
                    }
                }
            }else{
                // 此种物料不需要交接的 送到下线区域直接下线
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.gt(BusiStockWv::getStockNum,0);
                qwStockWv.eq(BusiStockWv::getStackNo,taskIm1.getStackNo());
                qwStockWv.eq(BusiStockWv::getMaterialCode,taskIm1.getMaterialCode());
                List<BusiStockWv> stockWvs = busiStockWvService.list(qwStockWv);
                for (BusiStockWv stockWv : stockWvs) {
                    // 抵消库存
                    BusiStock fkc = new BusiStock();
                    BeanUtils.copyProperties(stockWv,fkc);
                    fkc.setStockNum(stockWv.getStockNum().negate());
                    fkc.setUseableNum(stockWv.getUseableNum().negate());
                    busiStockService.save(fkc);

                    // 下线库存
                    BusiStock xx = new BusiStock();
                    BeanUtils.copyProperties(stockWv,xx);
                    xx.setStockNum(stockWv.getStockNum());
                    xx.setUseableNum(BigDecimal.ZERO);
                    xx.setStorageCode(stockWv.getStorTypeNo());
                    xx.setStorageType(STOCK_STATUS_XX);
                    xx.setStackNo("xx00001");
                    xx.setStorTypeNo(stockWv.getStorTypeNo());
                    String stockNo = WmsStockUtil.getUniqueNo(xx);
                    xx.setUniqueNo(stockNo);
                    busiStockService.save(xx);
                }
            }
        }else{
            // 其他交接方式不操作库存只记录交接人与交接数量
            if (tar != null && BUSI_STATUS_ONE.equals(tar.getIsConfirm())) {
                BusiShouhuoConfirm shouhuoConfirm = new BusiShouhuoConfirm();
                shouhuoConfirm.setAttr1(taskIm1.getTaskType());
                shouhuoConfirm.setTaskNo(taskIm1.getLinkNo());
                shouhuoConfirm.setTaskNum(taskIm1.getCompleteNum());
                shouhuoConfirm.setShNum(new BigDecimal("0"));
                shouhuoConfirm.setMaterialCode(taskIm1.getMaterialCode());
                shouhuoConfirm.setMaterialName(taskIm1.getMaterialName());
                shouhuoConfirm.setSupplyNo(taskIm1.getSupplierCode());
                shouhuoConfirm.setSupplierName(taskIm1.getSupplierName());
                shouhuoConfirm.setSourceStorage(taskIm1.getSourceStorage());
                shouhuoConfirm.setTarStorage(taskIm1.getTarStorage());
                shouhuoConfirm.setWorkClass(taskIm1.getWorkClass());
                shouhuoConfirm.setWorkClassDate(taskIm1.getWorkClassDate());
                shouhuoConfirm.setLinkNo(taskIm1.getLinkNo());
                shouhuoConfirm.setLinkType(taskIm1.getLinkType());
                shouhuoConfirm.setLinkLineItemNo(taskIm1.getLineItemNo());

                String bc = WmsUtil.getBc(new Date());
                String operuser = imService.getOperUser(new Date(), bc, CommonConstant.TASK_TYPE_JJDRW, taskIm1.getLinkNo(), taskIm1.getMaterialCode(), CommonConstant.PRIORITY_0, null, taskIm1.getWarehouseCode(), taskIm1.getTarStorage(), taskIm1.getSupplierCode());
                shouhuoConfirm.setOperUser(operuser);
                shouhuoConfirm.setStatus("未确认");
                shouhuoConfirm.setStackNo(taskIm1.getStackNo());
                this.save(shouhuoConfirm);
            }
        }
    }

    @Override
    public Map<String, String> getJjdTotalNum(String workNo) {
        return shouhuoConfirmMapper.getJjdTotalNum(workNo);
    }

    @Override
    public BusiShouhuoConfirm getByLinkNo(String linkNo, String linkLineItemNo) {
        LambdaQueryWrapper<BusiShouhuoConfirm> qwShouhuo = new LambdaQueryWrapper<>();
        qwShouhuo.eq(BusiShouhuoConfirm::getLinkNo, linkNo);
        qwShouhuo.eq(BusiShouhuoConfirm::getLinkLineItemNo, linkLineItemNo);
        return this.getOne(qwShouhuo, false);
    }
}
