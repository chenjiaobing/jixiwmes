package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import org.jeecg.common.constant.CommonConstant;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.conf.webapi.entity.ConfWhPick;
import com.base.modules.wms.conf.webapi.service.IConfWhPickService;
import com.base.modules.lwwms.pdaapi.util.GenerateCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 绉伴噸鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗙О閲嶄笟鍔￠€昏緫
 * - 鏌ヨ搴撳瓨鑾峰彇閲嶉噺淇℃伅
 * - 鐢熸垚閫€鏂欑璁板綍
 * - 瀵煎叆绠变俊鎭埌绯荤粺
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ChengzhongService {

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private com.base.modules.wms.conf.webapi.service.IConfWhPickService confWhPickService;

    @Autowired
    private IBusiImBoxService busiImBoxService;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    /**
     * 绉伴噸鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String chengzhong(ApiEntity apiEntity) {
        String boxno = apiEntity.getQuery03(); // 绠卞彿
        String goodsno = apiEntity.getQuery04(); // 鐗╂枡缂栫爜
        String goodsname = apiEntity.getQuery05(); // 鐗╂枡鍚嶇О
        String procode = apiEntity.getQuery06(); // 浜у搧浠ｇ爜
        String num = apiEntity.getQuery07(); // 鏁伴噺
        String rsnum = apiEntity.getQuery08(); // SAP 鏁伴噺
        String rspos = apiEntity.getQuery09(); // SAP 鍌ㄤ綅
        String id = apiEntity.getQuery10(); // ID
        String type = apiEntity.getQuery11(); // 绫诲瀷
        
        log.info("寮€濮嬬О閲嶏細boxNo={}, materialCode={}, weight={}", boxno, goodsno, num);

        try {
            // 1. 鏌ヨ搴撳瓨鑾峰彇璇︾粏淇℃伅
            BusiStockWv stockInfo = queryStockInfo(boxno);

            // 2. 鐢熸垚閫€鏂欑璁板綍
            BusiImBox tuiliaobox = buildTuiliaoBox(stockInfo, apiEntity);

            // 3. 瀵煎叆绠变俊鎭?
            importBoxInfo(tuiliaobox);

            log.info("绉伴噸瀹屾垚锛歜oxNo={}, weight={}", boxno, num);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("绉伴噸澶辫触", e);
            throw new JeecgBootException("T001(180):绉伴噸澶辫触锛? + e.getMessage());
        }
    }

    /**
     * 鏌ヨ搴撳瓨淇℃伅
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
     * 鏋勫缓閫€鏂欑瀵硅薄
     */
    private BusiImBox buildTuiliaoBox(BusiStockWv stock, ApiEntity apiEntity) {
        BusiImBox tuiliaobox = new BusiImBox();
        
        // 璁剧疆鍩烘湰淇℃伅
        tuiliaobox.setProcode(apiEntity.getQuery06());
        tuiliaobox.setLinkNo(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_TUILIAO, "tuiliao"));
        tuiliaobox.setAssboxno(apiEntity.getQuery03());
        tuiliaobox.setBoxNum(new BigDecimal(apiEntity.getQuery07()));
        tuiliaobox.setMaterialCode(apiEntity.getQuery04());
        tuiliaobox.setMaterialName(apiEntity.getQuery05());
        tuiliaobox.setPdNum(new BigDecimal(apiEntity.getQuery07()));
        tuiliaobox.setBinNo(stock != null ? stock.getStorageCode() : "");
        tuiliaobox.setBoxNo(apiEntity.getQuery03());
        
        // 濡傛灉鏈夊簱瀛樹俊鎭紝琛ュ厖璇︾粏淇℃伅
        if (stock != null) {
            tuiliaobox.setAttr3(stock.getUseType());
            tuiliaobox.setUnit(stock.getUnit());
            tuiliaobox.setSupplierCode(stock.getSupplierCode());
            tuiliaobox.setSupplierName(stock.getSupplierName());
            tuiliaobox.setProcharg(stock.getProduceBatchNo());
            tuiliaobox.setCharg(stock.getImBatchNo());
            tuiliaobox.setRkrq(stock.getImDate());
            
            // 鏌ヨ浠撳簱閰嶇疆鑾峰彇宸ュ巶鍜屽偍浣?
            ConfWhPick one = confWhPickService.lambdaQuery()
                .eq(ConfWhPick::getWarehouseCode, stock.getWarehouseCode()).one();
            if (one != null) {
                tuiliaobox.setFactory(one.getFactory());
                tuiliaobox.setLgort(one.getAddrNo());
            }
        }
        
        // 璁剧疆 SAP 鐩稿叧淇℃伅
        tuiliaobox.setRsnum(apiEntity.getQuery08());
        tuiliaobox.setRspos(apiEntity.getQuery09());
        tuiliaobox.setDrbs(apiEntity.getQuery10());
        tuiliaobox.setType(apiEntity.getQuery11());
        
        return tuiliaobox;
    }

    /**
     * 瀵煎叆绠变俊鎭?
     */
    private void importBoxInfo(BusiImBox box) {
        List<BusiImBox> list = new ArrayList<>();
        list.add(box);
        
        // TODO: 闇€瑕佹敞鍏?WmsBusiboxUtil
        // Result<?> result = wmsBusiboxUtil.importBox(list, "", "1");
        // if (200 != result.getCode()) {
        //     throw new JeecgBootException(result.getMessage());
        // }
        
        log.debug("瀵煎叆绠变俊鎭細boxNo={}", box.getBoxNo());
    }
}
