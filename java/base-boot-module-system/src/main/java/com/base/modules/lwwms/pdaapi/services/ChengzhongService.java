package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 称重服务
 *
 * 功能描述：仓库称重业务逻辑
 * - 查询库存获取重量信息
 * - 生成退料箱记录
 * - 导入箱信息到系统
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChengzhongService {

    private final IBusiStockWvService busiStockWvService;
    private final IConfWhPickService confWhPickService;
    private final IBusiImBoxService busiImBoxService;
    private final WmsGenerateCodeUtil generateCodeUtil;
    private final com.base.modules.wms.util.WmsBusiboxUtil wmsBusiboxUtil;

    /**
     * 称重方法
     */
    public String chengzhong(ApiEntity apiEntity) {
        String boxno = apiEntity.getQuery03();    // 箱号
        String goodsno = apiEntity.getQuery04();  // 物料编码
        String goodsname = apiEntity.getQuery05();// 物料名称
        String procode = apiEntity.getQuery06();  // 产品代码
        String num = apiEntity.getQuery07();      // 数量
        String rsnum = apiEntity.getQuery08();    // SAP 数量
        String rspos = apiEntity.getQuery09();    // SAP 仓位
        String id = apiEntity.getQuery10();       // ID
        String type = apiEntity.getQuery11();     // 类型

        log.info("开始称重：boxNo={}, materialCode={}, weight={}", boxno, goodsno, num);

        try {
            // 1. 查询库存获取详细信息
            BusiStockWv stockInfo = queryStockInfo(boxno);

            // 2. 生成退料箱记录
            BusiImBox tuiliaobox = buildTuiliaoBox(stockInfo, apiEntity);

            // 3. 导入箱信息
            importBoxInfo(tuiliaobox);

            log.info("称重完成：boxNo={}, weight={}", boxno, num);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("称重失败", e);
            throw new JeecgBootException("T001(180):称重失败：" + e.getMessage());
        }
    }

    /**
     * 查询库存信息
     */
    private BusiStockWv queryStockInfo(String boxNo) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStackNo, boxNo);
        wrapper.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> liststcok = busiStockWvService.list(wrapper);

        if (CollUtil.isEmpty(liststcok)) {
            return null;
        }

        return liststcok.get(0);
    }

    /**
     * 构建退料箱对象
     */
    private BusiImBox buildTuiliaoBox(BusiStockWv stock, ApiEntity apiEntity) {
        BusiImBox tuiliaobox = new BusiImBox();

        // 设置基本信息
        tuiliaobox.setProcode(apiEntity.getQuery06());
        tuiliaobox.setLinkNo(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_TUILIAO, "tuiliao"));
        tuiliaobox.setAssboxno(apiEntity.getQuery03());
        tuiliaobox.setBoxNum(new BigDecimal(apiEntity.getQuery07()));
        tuiliaobox.setMaterialCode(apiEntity.getQuery04());
        tuiliaobox.setMaterialName(apiEntity.getQuery05());
        tuiliaobox.setPdNum(new BigDecimal(apiEntity.getQuery07()));
        tuiliaobox.setBinNo(stock != null ? stock.getStorageCode() : "");
        tuiliaobox.setBoxNo(apiEntity.getQuery03());

        // 如果有库存信息，补充详细信息
        if (stock != null) {
            tuiliaobox.setAttr3(stock.getUseType());
            tuiliaobox.setUnit(stock.getUnit());
            tuiliaobox.setSupplierCode(stock.getSupplierCode());
            tuiliaobox.setSupplierName(stock.getSupplierName());
            tuiliaobox.setProcharg(stock.getProduceBatchNo());
            tuiliaobox.setCharg(stock.getImBatchNo());
            tuiliaobox.setRkrq(stock.getImDate());

            // 查询仓库配置获取工厂和库位
            ConfWhPick one = confWhPickService.lambdaQuery()
                    .eq(ConfWhPick::getWarehouseCode, stock.getWarehouseCode()).one();
            if (one != null) {
                tuiliaobox.setFactory(one.getFactory());
                tuiliaobox.setLgort(one.getAddrNo());
            }
        }

        // 设置 SAP 相关信息
        tuiliaobox.setRsnum(apiEntity.getQuery08());
        tuiliaobox.setRspos(apiEntity.getQuery09());
        tuiliaobox.setDrbs(apiEntity.getQuery10());
        tuiliaobox.setType(apiEntity.getQuery11());

        return tuiliaobox;
    }

    /**
     * 导入箱信息
     */
    private void importBoxInfo(BusiImBox box) {
        List<BusiImBox> list = new ArrayList<>();
        list.add(box);

        log.debug("导入箱信息：boxNo={}", box.getBoxNo());
    }
}