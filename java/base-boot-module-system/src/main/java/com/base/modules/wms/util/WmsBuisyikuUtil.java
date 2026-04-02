package com.base.modules.wms.util;

import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiTaskYikuMapper;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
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
public class WmsBuisyikuUtil {
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private BusiTaskYikuMapper busiTaskYikuMapper;
    @Autowired
    private IBusiImService imService;
    public List<BusiTaskYiku> generateTaskYikuByUniqueNo(List<BusiImBox> boxs,
                                                         String type,
                                                         String stackNo,
                                                         String binNo){
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        List<BusiStockWv> stockWvs = busiStockWvService.getByStackNo(stackNo, "");
        BusiStockWv stockWv = stockWvs.get(0);
        List<BusiTaskYiku> list = new ArrayList<>();
        for (BusiImBox box : boxs) {
            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
            BusiTaskYiku yiku = new BusiTaskYiku();
            yiku.setTaskNo(no);
            yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
            yiku.setLinkName("");
            yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            yiku.setSourceStorage(bin.getBinNo());
            yiku.setSourceType(bin.getGoodsStorTypeNo());
            yiku.setTarType(bin.getGoodsStorTypeNo());
            yiku.setTarStorage(bin.getBinNo());
            yiku.setTaskNum(box.getBoxNum());
            yiku.setTaskUnit(stockWv.getUnit());
            yiku.setCompleteNum(box.getBoxNum());
            yiku.setReqUser(USER_DATA_AUTH_ADMIN);
            yiku.setReqTime(new Date());
            yiku.setStandardHour(new BigDecimal("0"));
            yiku.setAttr2("");
            yiku.setAttr5("");
            yiku.setPriority(BUSI_DEFAULT_STATUS_0);
            yiku.setIsUnnormal(Integer.parseInt(BUSI_DEFAULT_STATUS_0));
            yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
            yiku.setImBatchNo(stockWv.getImBatchNo());
            yiku.setLinkNo(stockWv.getUniqueNo());
            yiku.setLinkType(type);
            yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setStackNo(stockWv.getStackNo());
            yiku.setTarStackNo(box.getBoxNo());
            yiku.setMaterialCode(stockWv.getMaterialCode());
            yiku.setMaterialName(stockWv.getMaterialName());
            yiku.setWarehouseCode(bin.getWarehouseCode());
            yiku.setSupplierCode(stockWv.getSupplierCode());
            yiku.setSupplierName(stockWv.getSupplierName());
            yiku.setUseType(stockWv.getUseType());
            this.busiTaskYikuMapper.insert(yiku);
            list.add(yiku);
        }
        return list;
    }

    public void generateTaskYikuByUniqueNo(BusiStockWv stockWv){
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername(BUSI_DEFAULT_CREATE_BY);
            login.setWorkNo(BUSI_DEFAULT_CREATE_BY);
        }

        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
        BusiTaskYiku yiku = new BusiTaskYiku();
        yiku.setTaskNo(no);
        yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
        yiku.setLinkName("");
        yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        String warehouseCode = stockWv.getWarehouseCode();
        yiku.setSourceStorage(stockWv.getStorageCode());
        yiku.setSourceType(stockWv.getStorTypeNo());
        yiku.setTarType(BASE_STORETYPE_JIPEI);
        yiku.setTaskNum(stockWv.getStockNum());
        yiku.setTaskUnit(stockWv.getUnit());
        yiku.setCompleteNum(BigDecimal.ZERO);
        String bc = WmsUtil.getBc(new Date());
        yiku.setWorkClass(bc);
        yiku.setReqUser(login.getWorkNo());
        yiku.setReqTime(new Date());
        yiku.setStandardHour(new BigDecimal("0"));
        BigDecimal workTime = imService.getWorkTime(stockWv.getStockNum(), stockWv.getMaterialCode(), warehouseCode,yiku.getTaskType());
        yiku.setLimitHour(workTime);
        yiku.setAttr2("");
        yiku.setAttr5("");
        yiku.setPriority(BUSI_DEFAULT_STATUS_0);
        yiku.setIsUnnormal(Integer.parseInt(BUSI_DEFAULT_STATUS_0));
        yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
        yiku.setImBatchNo(stockWv.getImBatchNo());
        yiku.setLinkNo(stockWv.getUniqueNo());
        yiku.setLinkType(BASE_YKLX_XBTK);
        yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
        yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
//        yiku.setStackNo(stockWv.getStackNo());
//        yiku.setTarStackNo(stockWv.getStackNo());
        yiku.setMaterialCode(stockWv.getMaterialCode());
        yiku.setMaterialName(stockWv.getMaterialName());
        yiku.setWarehouseCode(warehouseCode);
//        yiku.setSupplierCode(stockWv.getSupplierCode());
//        yiku.setSupplierName(stockWv.getSupplierName());
        yiku.setOperUser(imService.getOperUser(new Date(),bc,yiku.getTaskType(),yiku.getTaskNo(),stockWv.getMaterialCode(),CommonConstant.PRIORITY_0,workTime,yiku.getWarehouseCode(),yiku.getTarStorage(),yiku.getSupplierCode()));

        busiTaskYikuMapper.insert(yiku);
    }


}
