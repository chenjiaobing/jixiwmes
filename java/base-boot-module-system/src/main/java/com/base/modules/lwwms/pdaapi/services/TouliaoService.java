package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.entity.BusiWork;
import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import com.base.modules.wms.busi.service.IBusiWorkService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 投料服务
 *
 * 功能描述：仓库投料业务逻辑
 * - 工单投料
 * - 物料验证
 * - 预留号获取
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class TouliaoService {

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiWorkInfoService workInfoService;

    @Autowired
    private IBusiWorkService busiWorkService;

    @Autowired
    private ISysDictService dictService;

    /**
     * 投料方法
     */
    public void touliao(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01();
        String boxno = apiEntity.getQuery02();
        String num = apiEntity.getQuery06();

        log.info("投料开始：procode={}, boxno={}, num={}", procode, boxno, num);

        try {
            // 1. 查询库存信息
            List<BusiStockWv> liststcok = queryStockByBoxNo(boxno);
            if (liststcok.isEmpty()) {
                throw new JeecgBootException("T001(118):未找到箱号对应的库存：" + boxno);
            }

            BusiStockWv busiStockWv = liststcok.get(0);

            // 2. 提取库存信息
            String type = "touliao";

            // 3. 查询工单和物料信息，获取预留号和预留行
            ReserveInfo reserveInfo = getReserveInfo(procode, busiStockWv.getMaterialCode(), busiStockWv);

            // 如果有错误信息，根据配置决定是否继续
            if (StrUtil.isNotEmpty(reserveInfo.getErrorMsg())) {
                type = handleMaterialMismatch(busiStockWv.getMaterialCode(), procode);
            }

            // 4. 构建投料数据
            TouliaoData touliaoData = buildTouliaoData(
                    apiEntity, busiStockWv, reserveInfo, type, num
            );

            // 5. 调用导入方法
            importTouliaoData(touliaoData);

            log.info("投料完成：procode={}, boxno={}, type={}", procode, boxno, type);
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("投料失败", e);
            throw new JeecgBootException("T001(119):投料失败！" + e.getMessage());
        }
    }

    /**
     * 根据箱号查询库存
     */
    private List<BusiStockWv> queryStockByBoxNo(String boxno) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxno);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        return busiStockWvService.list(qwStockWv);
    }

    /**
     * 获取预留信息
     */
    private ReserveInfo getReserveInfo(String procode, String goodsno, BusiStockWv stockWv) {
        ReserveInfo info = new ReserveInfo();

        try {
            // 查询工单物料信息
            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, procode);
            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, goodsno);
            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);

            if (workInfo != null) {
                // 查询工单信息
                BusiWork busiWork = busiWorkService.lambdaQuery()
                        .eq(BusiWork::getWorkNo, procode)
                        .one();

                if (busiWork != null) {
                    info.setRsnum(busiWork.getAttr4());
                    info.setRspos(workInfo.getAttr2());
                    info.setSuccess(true);
                }
            } else {
                info.setErrorMsg("扫描箱码物料与工单不符！");
                info.setSuccess(false);
            }
        } catch (Exception e) {
            log.warn("查询预留信息失败", e);
            info.setErrorMsg("查询预留信息失败！" + e.getMessage());
            info.setSuccess(false);
        }

        return info;
    }

    /**
     * 处理物料不匹配情况
     */
    private String handleMaterialMismatch(String goodsno, String procode) {
        // 检查是否启用物料校验
        String isCheckGoodsNo = "";
        try {
            isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");
        } catch (Exception e) {
            log.warn("获取字典配置失败，默认启用校验");
            isCheckGoodsNo = "true";
        }

        if ("true".equals(isCheckGoodsNo)) {
            // 启用校验，抛出异常
            throw new JeecgBootException("T001(117):扫描箱码物料与工单不符！");
        } else {
            // 不启用校验，使用计划外投料类型
            log.warn("物料不匹配但允许投料：goodsno={}, procode={}", goodsno, procode);
            return "jhwtouliao";
        }
    }

    /**
     * 构建投料数据
     */
    private TouliaoData buildTouliaoData(ApiEntity apiEntity, BusiStockWv stockWv,
                                         ReserveInfo reserveInfo, String type, String num) {
        TouliaoData data = new TouliaoData();

        data.setProcode(apiEntity.getQuery01());
        data.setBoxno(apiEntity.getQuery02());
        data.setNum(new BigDecimal(num));
        data.setUnit(stockWv.getUnit());
        data.setType(type);
        data.setMaterialCode(stockWv.getMaterialCode());
        data.setMaterialName(stockWv.getMaterialName());
        data.setRsnum(reserveInfo.getRsnum());
        data.setRspos(reserveInfo.getRspos());

        data.setSupplierCode(stockWv.getSupplierCode());
        data.setSupplierName(stockWv.getSupplierName());
        data.setProcharg(stockWv.getProduceBatchNo());
        data.setCharg(stockWv.getImBatchNo());
        data.setImdate(stockWv.getImDate());
        data.setBinno(stockWv.getStorageCode());

        return data;
    }

    /**
     * 导入投料数据
     */
    private void importTouliaoData(TouliaoData data) {
        log.info("导入投料数据：procode={}, boxno={}, num={}, type={}",
                data.getProcode(), data.getBoxno(), data.getNum(), data.getType());
        log.info("投料数据导入逻辑待实现，当前为简化版");
    }

    /**
     * 预留信息内部类
     */
    private static class ReserveInfo {
        private boolean success;
        private String rsnum;
        private String rspos;
        private String errorMsg;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getRsnum() {
            return rsnum;
        }

        public void setRsnum(String rsnum) {
            this.rsnum = rsnum;
        }

        public String getRspos() {
            return rspos;
        }

        public void setRspos(String rspos) {
            this.rspos = rspos;
        }

        public String getErrorMsg() {
            return errorMsg;
        }

        public void setErrorMsg(String errorMsg) {
            this.errorMsg = errorMsg;
        }
    }

    /**
     * 投料数据内部类
     */
    private static class TouliaoData {
        private String procode;
        private String boxno;
        private BigDecimal num;
        private String unit;
        private String type;
        private String goodsno;
        private String goodsname;
        private String rsnum;
        private String rspos;
        private String suplycode;
        private String suplyname;
        private String procharg;
        private String charg;
        private String imdate;
        private String binno;

        public String getProcode() {
            return procode;
        }

        public void setProcode(String procode) {
            this.procode = procode;
        }

        public String getBoxno() {
            return boxno;
        }

        public void setBoxno(String boxno) {
            this.boxno = boxno;
        }

        public BigDecimal getNum() {
            return num;
        }

        public void setNum(BigDecimal num) {
            this.num = num;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getMaterialCode() {
            return goodsno;
        }

        public void setMaterialCode(String goodsno) {
            this.goodsno = goodsno;
        }

        public String getMaterialName() {
            return goodsname;
        }

        public void setMaterialName(String goodsname) {
            this.goodsname = goodsname;
        }

        public String getRsnum() {
            return rsnum;
        }

        public void setRsnum(String rsnum) {
            this.rsnum = rsnum;
        }

        public String getRspos() {
            return rspos;
        }

        public void setRspos(String rspos) {
            this.rspos = rspos;
        }

        public String getSupplierCode() {
            return suplycode;
        }

        public void setSupplierCode(String suplycode) {
            this.suplycode = suplycode;
        }

        public String getSupplierName() {
            return suplyname;
        }

        public void setSupplierName(String suplyname) {
            this.suplyname = suplyname;
        }

        public String getProcharg() {
            return procharg;
        }

        public void setProcharg(String procharg) {
            this.procharg = procharg;
        }

        public String getCharg() {
            return charg;
        }

        public void setCharg(String charg) {
            this.charg = charg;
        }

        public String getImdate() {
            return imdate;
        }

        public void setImdate(String imdate) {
            this.imdate = imdate;
        }

        public String getBinno() {
            return binno;
        }

        public void setBinno(String binno) {
            this.binno = binno;
        }
    }
}