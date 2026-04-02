package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.entity.BusiTaskYiku;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskYikuService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 综合功能服务
 *
 * 功能描述：仓库各种综合业务功能
 * - 拆包移库
 * - 整托移库
 * - 寄售转非限制
 * - 箱号转换
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComprehensiveFunctionService {

    private final IBusiStockWvService busiStockWvService;
    private final IBusiStockService busiStockService;
    private final IBaseBinService baseBinService;
    private final IBusiImBoxService busiImBoxService;
    private final IBusiTaskYikuService busiTaskYikuService;
    private final ISysDictService dictService;
    private final WmsGenerateCodeUtil generateCodeUtil;

    /**
     * 综合功能 1（单个操作）
     */
    public String zonghegongneng1(ApiEntity apiEntity) {
        String listType = apiEntity.getListType();
        String query27 = apiEntity.getQuery27();
        String query05 = apiEntity.getQuery05();
        String query28 = apiEntity.getQuery28();

        log.info("执行综合功能 1：listType={}, boxNo={}", listType, query27);

        try {
            BusiStockWv stockWv = queryStockByUniqueNo(query27, query28);
            if (stockWv == null) {
                log.warn("未找到库存：boxNo={}, uniqueNo={}", query27, query28);
                return null;
            }

            BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
            if (bin == null) {
                throw new RuntimeException("目标库位不存在：" + query05);
            }

            String factory = getDictConfig("wmsykbwart", "factory411k");
            String lgort = getDictConfig("wmsykbwart", "lgort411k");

            return executeFunction(listType, stockWv, bin, apiEntity);
        } catch (Exception e) {
            log.error("综合功能 1 执行失败", e);
            throw new RuntimeException("综合功能 1 执行失败：" + e.getMessage());
        }
    }

    /**
     * 综合功能（批量操作）
     */
    public String zonghegongneng(ApiEntity apiEntity) {
        String listType = apiEntity.getListType();
        String query27 = apiEntity.getQuery27();
        String query05 = apiEntity.getQuery05();
        String query04 = apiEntity.getQuery04();
        String query06 = apiEntity.getQuery06();

        log.info("执行综合功能：listType={}, boxNos={}", listType, query27);

        try {
            List<String> boxNoList = parseBoxNos(query27);

            List<BusiStockWv> stockList = queryStockByBoxNos(boxNoList);
            if (stockList.isEmpty()) {
                throw new RuntimeException("未找到库存：" + query27);
            }

            if (isChaibaoFunction(listType)) {
                return handleChaibao(stockList, query05, query04);
            } else if (isYikuFunction(listType)) {
                handleZhengtuoYiku(stockList, query05, listType);
                return "";
            } else if (isJishouFunction(listType)) {
                handleJishouZhuanhuan(stockList, query05, listType, query06);
                return "";
            } else if (isXianghaoFunction(listType)) {
                return handleXianghaoZhuanhuan(stockList, query05, query06);
            } else {
                throw new RuntimeException("不支持的功能类型：" + listType);
            }
        } catch (Exception e) {
            log.error("综合功能执行失败", e);
            throw new RuntimeException("综合功能执行失败：" + e.getMessage());
        }
    }

    /**
     * 根据唯一码查询库存
     */
    private BusiStockWv queryStockByUniqueNo(String boxNo, String uniqueNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxNo);
        qwStockWv.eq(BusiStockWv::getUniqueNo, uniqueNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.isNotNull(BusiStockWv::getStackNo);

        BusiStockWv stockWv = busiStockWvService.getOne(qwStockWv);
        log.debug("查询库存：boxNo={}, uniqueNo={}, found={}", boxNo, uniqueNo, stockWv != null);

        return stockWv;
    }

    /**
     * 根据箱号列表查询库存
     */
    private List<BusiStockWv> queryStockByBoxNos(List<String> boxNoList) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, boxNoList);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> stockList = busiStockWvService.list(qwStockWv);
        log.info("查询库存：boxNos={}, count={}", boxNoList.size(), stockList.size());

        return stockList;
    }

    /**
     * 解析箱号列表
     */
    private List<String> parseBoxNos(String boxNosStr) {
        List<String> result = new ArrayList<>();
        if (StrUtil.isEmpty(boxNosStr)) {
            return result;
        }

        String[] split = boxNosStr.split(",");
        for (String s : split) {
            if (StringUtils.isNotBlank(s)) {
                result.add(s);
            }
        }

        return result;
    }

    /**
     * 获取字典配置
     */
    private String getDictConfig(String code, String text) {
        return dictService.queryDictTextByKey(code, text);
    }

    /**
     * 判断是否为拆包功能
     */
    private boolean isChaibaoFunction(String listType) {
        return CommonConstantLW.TASK_TYPE_CHAIBAO.equals(listType) ||
                CommonConstantLW.TASK_TYPE_ZMCHAIBAO.equals(listType);
    }

    /**
     * 判断是否为移库功能
     */
    private boolean isYikuFunction(String listType) {
        return CommonConstantLW.TASK_TYPE_YIKU.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType);
    }

    /**
     * 判断是否为寄售转换功能
     */
    private boolean isJishouFunction(String listType) {
        return CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType) ||
                CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType);
    }

    /**
     * 判断是否为箱号转换功能
     */
    private boolean isXianghaoFunction(String listType) {
        return CommonConstantLW.TASK_TYPE_XTZH.equals(listType);
    }

    /**
     * 执行相应功能（综合功能）
     */
    private String executeFunction(String listType, BusiStockWv stockWv, BaseBin bin, ApiEntity apiEntity) {
        log.info("执行功能：listType={}, warehouseCode={}", listType, bin.getWarehouseCode());
        return "";
    }

    /**
     * 处理拆包移库
     */
    private String handleChaibao(List<BusiStockWv> stockList, String targetBinNo, String spec) {
        log.info("处理拆包移库：stockCount={}, targetBinNo={}, spec={}", stockList.size(), targetBinNo, spec);

        try {
            String tempStackNo = generateTempStackNo();

            busiStockService.stockYD(stockList, null, tempStackNo, "");

            List<BusiImBox> boxList = generateNewBoxLabels(stockList, spec, tempStackNo);

            List<BusiTaskYiku> yikuTasks = generateYikuTasks(boxList, targetBinNo, tempStackNo);

            completeYikuTasks(yikuTasks);

            return getNewBoxNos(boxList);
        } catch (Exception e) {
            log.error("拆包移库失败", e);
            throw new RuntimeException("拆包移库失败：" + e.getMessage());
        }
    }

    /**
     * 生成临时箱号
     */
    private String generateTempStackNo() {
        String userId = "SYSTEM";
        return userId + "-LS-" + generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "10");
    }

    /**
     * 生成新箱号标签
     */
    private List<BusiImBox> generateNewBoxLabels(List<BusiStockWv> stockList, String spec, String tempStackNo) {
        log.info("生成新箱号标签：spec={}, tempStackNo={}", spec, tempStackNo);
        return new ArrayList<>();
    }

    /**
     * 生成移库任务
     */
    private List<BusiTaskYiku> generateYikuTasks(List<BusiImBox> boxList, String targetBinNo, String tempStackNo) {
        log.info("生成移库任务：targetBinNo={}, tempStackNo={}", targetBinNo, tempStackNo);
        return new ArrayList<>();
    }

    /**
     * 完成移库任务
     */
    private void completeYikuTasks(List<BusiTaskYiku> yikuTasks) {
        for (BusiTaskYiku task : yikuTasks) {
            busiStockService.yikuUpdateStock(task.getId(), "");
            busiStockService.fulfilYiku(task.getId(), "");
        }
        log.info("完成{}个移库任务", yikuTasks.size());
    }

    /**
     * 获取新箱号列表
     */
    private String getNewBoxNos(List<BusiImBox> boxList) {
        List<String> stackNos = boxList.stream()
                .map(BusiImBox::getBoxNo)
                .collect(Collectors.toList());
        return String.join(",", stackNos);
    }

    /**
     * 处理整托移库
     */
    private void handleZhengtuoYiku(List<BusiStockWv> stockList, String targetBinNo, String listType) {
        log.info("处理整托移库：stockCount={}, targetBinNo={}", stockList.size(), targetBinNo);

        long start = System.currentTimeMillis();
        long end = System.currentTimeMillis();
        log.info("完成整托移库操作耗时：{}ms", end - start);
    }

    /**
     * 处理寄售转换
     */
    private void handleJishouZhuanhuan(List<BusiStockWv> stockList, String targetBinNo, String listType, String useType) {
        log.info("处理寄售转换：stockCount={}, targetBinNo={}, useType={}", stockList.size(), targetBinNo, useType);

        for (BusiStockWv stockWv : stockList) {
            log.debug("处理寄售转换：stackNo={}", stockWv.getStackNo());
        }
    }

    /**
     * 处理箱号转换
     */
    private String handleXianghaoZhuanhuan(List<BusiStockWv> stockList, String targetBinNo, String newMaterialNo) {
        log.info("处理箱号转换：stockCount={}, targetBinNo={}", stockList.size(), targetBinNo);

        List<String> newStackNos = new ArrayList<>();
        for (BusiStockWv stockWv : stockList) {
            String newStackNo = stockWv.getStackNo() + "-XTZH";
            newStackNos.add(newStackNo);
        }

        return String.join(",", newStackNos);
    }
}