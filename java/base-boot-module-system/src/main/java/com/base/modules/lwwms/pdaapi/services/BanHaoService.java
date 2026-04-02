package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 板号生成服务
 *
 * 功能描述：仓库各类板号生成逻辑
 * - 生成插板板号
 * - 生成合板板号
 * - 支持不同仓库的板号规则
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class BanHaoService {

    @Resource
    private IBusiImBoxService busiImBoxService;

    @Resource
    private IBusiStockWvService busiStockWvService;

    @Resource
    private WmsGenerateCodeUtil wmsGenerateCodeUtil;

    /**
     * 生成插板板号
     */
    public String sxshengchengchaban(String isFull, String imDate, String goodsid, String warehouseCode) {
        String str = "Y".equals(isFull) ? "00" : "99";

        // PMZ 仓库特殊处理
        if ("PMZ".equals(warehouseCode)) {
            String xh = wmsGenerateCodeUtil.generateGoodsNoSeq(str + goodsid, null, 4);
            return str + xh + goodsid;
        }

        // 其他仓库处理
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateStr = today.format(formatter);
        str += dateStr;

        QueryWrapper<BusiImBox> querywrapper = new QueryWrapper<>();
        querywrapper.lambda().eq(BusiImBox::getWarehouseCode, warehouseCode);

        // 按月查询
        String monthStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        querywrapper.lambda().like(BusiImBox::getRkrq, monthStr);
        querywrapper.lambda().eq(BusiImBox::getMaterialCode, goodsid);

        String prefix = "Y".equals(isFull) ? "00" : "99";
        querywrapper.lambda().likeRight(BusiImBox::getBoxNo, prefix);
        querywrapper.lambda().select(BusiImBox::getBoxNo)
                .groupBy(BusiImBox::getBoxNo)
                .orderByDesc(BusiImBox::getBoxNo);

        List<BusiImBox> list = busiImBoxService.list(querywrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            String boxNo = list.get(0).getBoxNo();
            String seq = boxNo.substring(10, 14);
            int nextSeq = Integer.parseInt(seq) + 1;
            str += String.format("%04d", nextSeq) + goodsid;
        } else {
            str += String.format("%04d", 1) + goodsid;
        }

        return str;
    }

    /**
     * 生成合板板号（理货）
     */
    public String sxLihuoshengchengbanhao(ApiEntity apiEntity) {
        String warehouseCode = apiEntity.getQuery01();
        String xh = wmsGenerateCodeUtil.generateCode(warehouseCode, "LIUSHUI");
        String[] split = xh.split("-");
        String seq = split[1].substring(6, 12);

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "88" + dateStr + seq + warehouseCode;
    }

    /**
     * 理货保存
     */
    public String sxlihuobaocun(ApiEntity apiEntity) {
        String sourceStack = apiEntity.getQuery02();
        String targetStack = apiEntity.getQuery03();
        String warehouse = apiEntity.getQuery06();

        // 查询原栈板
        LambdaQueryWrapper<BusiImBox> sourceQuery = new LambdaQueryWrapper<>();
        sourceQuery.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
        sourceQuery.eq(BusiImBox::getWarehouseCode, warehouse);
        sourceQuery.eq(BusiImBox::getCharg, sourceStack);

        List<BusiImBox> sourceList = busiImBoxService.list(sourceQuery);
        if (CollectionUtil.isEmpty(sourceList)) {
            throw new JeecgBootException("T001(127):原栈板查询无数据，请确认扫描是否正确");
        }

        // 校验目标插板是否已上架
        if (StringUtils.isNotBlank(targetStack)) {
            LambdaQueryWrapper<BusiStockWv> stockQuery = new LambdaQueryWrapper<>();
            stockQuery.isNotNull(BusiStockWv::getStorageCode);
            stockQuery.ne(BusiStockWv::getStorageCode, "");
            stockQuery.gt(BusiStockWv::getStockNum, 0);
            stockQuery.eq(BusiStockWv::getImBatchNo, targetStack);

            int count = busiStockWvService.count(stockQuery);
            if (count > 0) {
                throw new JeecgBootException("T001(128):目标插板已上架");
            }
        }

        // 后续理货保存完整业务可继续扩展
        return "";
    }
}
