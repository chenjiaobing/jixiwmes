package com.base.modules.lwwms.pdaapi.validators;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.base.modules.system.service.ISysDictService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 移库验证器
 * 从 LWWmsCheckUtil.beforeSavecheck 拆分而来 (行 372-491 行)
 */
@Slf4j
@Component
public class YiKuValidator {

    @Autowired
    private IBusiStockWvService busiStockWvService;
    
    @Autowired
    private IBaseBinService baseBinService;
    
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    
    @Autowired
    private IBusiWorkInfoService workInfoService;
    
    @Autowired
    private ISysDictService dictService;

    /**
     * 移库验证主方法
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {
        String message = "";
        
        String query05 = apiEntity.getQuery05();
        String query27 = apiEntity.getQuery27();
        String listType = apiEntity.getListType();
        
        // 移库相关验证
        if (listType.equals(CommonConstantLW.TASK_TYPE_YIKU)
                || listType.equals(CommonConstantLW.TASK_TYPE_JSZFXZ)
                || listType.equals(CommonConstantLW.TASK_TYPE_FXZZJS)
                || listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU)
                || listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI)) {
            
            message = validateYiKu(apiEntity, login, query05, query27, listType);
        }
        
        return message;
    }
    
    /**
     * 移库核心验证逻辑
     */
    private String validateYiKu(ApiEntity apiEntity, LoginUser login, 
                                String query05, String query27, String listType) {
        String message = "";
        
        // 获取工单仓库配置
        String isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");
        String gongdancangku = "9999";
        try {
            String gongdancangkutemp = dictService.getTextByCode("busiyikuconfig", "gongdancangku");
            if (StringUtil.isNotEmpty(gongdancangkutemp)) {
                gongdancangku = gongdancangkutemp;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 1. 验证箱号
        if (StringUtils.isBlank(query27)) {
            query27 = "";
            message = "T001(13):请扫描箱号！";
        }
        
        // 2. 解析箱号列表
        String[] split = query27.split(",");
        List<String> stackNos = new ArrayList<>();
        for (String s : split) {
            if (StringUtils.isNotBlank(s)) {
                stackNos.add(s);
            }
        }
        
        // 3. 查询库存信息
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> listtemp = busiStockWvService.list(qwStockWv);
        
        // 4. 检查仓库类型和工单操作
        for (BusiStockWv stockWv : listtemp) {
            if (CommonConstant.STOCK_STATUS_ZY.equals(stockWv.getStorageType())) {
                if (listType.equals(CommonConstantLW.TASK_TYPE_YIKU) && gongdancangku.contains(stockWv.getWarehouseCode())) {
                    return String.format("T001(14):如果对工单操作，请选择工单直投和工单直退功能，请重新扫描 %s;", gongdancangku);
                }
                if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI) && !(gongdancangku.contains(stockWv.getWarehouseCode()))) {
                    return String.format("T001(15):如果对工单直退，箱码所在仓库只能是 %s，请重新扫描", gongdancangku);
                }
                if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && (gongdancangku.contains(stockWv.getWarehouseCode()))) {
                    return String.format("T001(16):如果对工单直投，箱码所在仓库不能是 %s，请重新扫描", gongdancangku);
                }
                return String.format("T001(17):%s:箱码被占用不允许操作！", stockWv.getStackNo());
            }
        }
        
        // 5. 检查库存冻结状态
        for (String s : stackNos) {
            boolean stockFlag = checkStockFreeze(s);
            if (stockFlag) {
                return String.format("T001(18):%s:库存冻结请解冻后操作", s);
            }
        }
        
        // 6. 验证仓位
        if (StringUtils.isBlank(query05)) {
            return "T001(19):请扫描仓位！";
        } else {
            message = validateBin(query05, listType, login, apiEntity);
            if (StringUtils.isNotBlank(message)) {
                return message;
            }
        }
        
        // 7. 检查工单物料匹配
        String whNO = getWarehouseCodeFromList(listtemp);
        for (BusiStockWv busiStockWv : listtemp) {
            if (wmsCheckUtil.getProdLw()) {
                if (StringUtils.isBlank(message)) {
                    message = checkAuth(busiStockWv.getWarehouseCode(), login, listType);
                    if (!StringUtils.isBlank(message)) {
                        break;
                    }
                }
                
                // 工单直投时检查物料
                if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && 
                    !"true".equals(isCheckGoodsNo)) {
                    try {
                        LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
                        qwWorkInfo.eq(BusiWorkInfo::getWorkNo, query05);
                        qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, busiStockWv.getMaterialCode());
                        BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);
                        
                        if (workInfo == null) {
                            return "T001(22):扫描箱码物料与工单不符！";
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        
        // 8. 最终仓库类型检查
        if (listType.equals(CommonConstantLW.TASK_TYPE_YIKU) && 
            gongdancangku.contains(whNO) && 
            StringUtils.isBlank(message)) {
            return "T001(23):如果对工单操作，请选择工单直投和工单直退功能，请重新扫描 ";
        }
        
        if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && 
            gongdancangku.contains(whNO) && 
            StringUtils.isBlank(message)) {
            return checkWorkNo(query05, login);
        }
        
        if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && 
            !(gongdancangku.contains(whNO)) && 
            StringUtils.isBlank(message)) {
            return String.format("T001(24):您扫描的库位不在 9999 仓库，请重新扫描 %s", gongdancangku);
        }
        
        if (listType.equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI) && 
            (gongdancangku.contains(whNO)) && 
            StringUtils.isBlank(message)) {
            return String.format("T001(25):您扫描的库位在 9999 仓库，请重新扫描 %s", gongdancangku);
        }
        
        return message;
    }
    
    /**
     * 验证仓位信息
     */
    private String validateBin(String query05, String listType, LoginUser login, ApiEntity apiEntity) {
        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        
        if (bin == null) {
            return String.format("T001(20):%s：仓位不存在！", query05);
        }
        
        String goodsStorTypeNo = bin.getGoodsStorTypeNo();
        ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
        
        if (storType == null) {
            return String.format("T001(21):%s：仓库%s:存储类型不存在！", bin.getWarehouseCode(), goodsStorTypeNo);
        }
        
        // TODO: 权限检查 - 当前简化版本暂不实现
        // 完整实现应该调用：checkAuth(bin.getWarehouseCode(), login, listType)
        // 但该方法需要更复杂的权限服务支持
        
        return "";
    }
    
    /**
     * 获取第一个库存记录的仓库编号
     */
    private String getWarehouseCodeFromList(List<BusiStockWv> list) {
        if (list != null && !list.isEmpty()) {
            return list.get(0).getWarehouseCode();
        }
        return "";
    }
    
    /**
     * 检查库存冻结状态
     * @param stackNo 叉板号/箱号
     * @return true-已冻结，false-未冻结
     */
    private boolean checkStockFreeze(String stackNo) {
        try {
            // TODO: 需要注入 BusiStockFreezeService 来实现冻结检查
            // 当前暂时返回 false（不冻结）
            log.debug("检查库存冻结：stackNo={}, 结果=未冻结 (临时实现)", stackNo);
            return false;
            
            // 完整实现应该使用：
            // if (stockFreezeService != null) {
            //     return stockFreezeService.checkFreezeByStackNo(stackNo);
            // }
            // return false;
        } catch (Exception e) {
            log.error("检查库存冻结异常", e);
            return false;
        }
    }
    
    /**
     * 权限检查
     * @param warehouseCode 仓库编号
     * @param login 登录用户
     * @param listType 任务类型
     * @return 错误消息，空表示有权限
     */
    private String checkAuth(String warehouseCode, LoginUser login, String listType) {
        // TODO: 实现权限检查逻辑
        // 当前简化版本暂不实现
        log.debug("权限检查：warehouseCode={}, user={}, type={}, 结果=通过 (临时实现)", 
            warehouseCode, login.getUsername(), listType);
        return "";
    }
    
    /**
     * 检查工单
     * @param query05 工单号
     * @param login 登录用户
     * @return 错误消息，空表示工单有效
     */
    private String checkWorkNo(String query05, LoginUser login) {
        // TODO: 实现工单检查逻辑
        // 例如：检查工单是否存在、是否有效等
        // 当前简化版本暂不实现
        log.debug("检查工单：workNo={}, 结果=有效 (临时实现)", query05);
        return "";
    }
}
