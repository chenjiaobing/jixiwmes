package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.base.common.api.vo.Result;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.util.WmsBusiboxUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 退库服务类
 *
 * 功能描述：仓库退库业务逻辑
 * - 生成退库箱号
 * - 导入退库数据
 * - 返回新箱号
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class TuiKuService {

    @Autowired
    private IBusiImBoxService busiImBoxService;

    @Autowired
    private WmsBusiboxUtil wmsBusiboxUtil;

    /**
     * 退库方法
     */
    public String tuiku(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01();
        String boxno = apiEntity.getQuery02();
        String rukunum = apiEntity.getQuery03();
        String goodsno = apiEntity.getQuery04();
        String goodsname = apiEntity.getQuery05();
        String xslgort = apiEntity.getQuery06();
        String xsprocharg = apiEntity.getQuery07();
        String num = apiEntity.getQuery08();

        String unit = apiEntity.getQuery10();
        String type = apiEntity.getQuery11();
        String factory = apiEntity.getQuery12();
        String id = apiEntity.getQuery15();
        String suplycode = apiEntity.getQuery16();
        String suplyname = apiEntity.getQuery17();
        String procharg = apiEntity.getQuery18();
        String charg = apiEntity.getQuery19();
        String lgort = apiEntity.getQuery20();

        log.info("开始退库：procode={}, boxno={}, num={}", procode, boxno, num);

        try {
            // 1. 创建退库箱对象
            BusiImBox tuikubox = createTuikuBox(
                    procode, boxno, num, goodsno, goodsname,
                    procharg, charg, unit, type, factory, lgort,
                    id, suplycode, suplyname, rukunum, xslgort, xsprocharg
            );

            // 2. 导入退库数据
            List<BusiImBox> boxList = new ArrayList<>();
            boxList.add(tuikubox);

            Result<?> result = wmsBusiboxUtil.importBox(boxList, "", "");

            // 3. 验证结果
            if (200 != result.getCode()) {
                throw new JeecgBootException(result.getMessage());
            }

            log.info("退库完成：boxno={}", boxno);
            return boxno;
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("退库失败", e);
            throw new JeecgBootException("T001(107):退库失败：" + e.getMessage());
        }
    }

    /**
     * 创建退库箱对象
     */
    private BusiImBox createTuikuBox(String procode, String boxno, String num,
                                     String goodsno, String goodsname,
                                     String procharg, String charg, String unit,
                                     String type, String factory, String lgort,
                                     String id, String suplycode, String suplyname,
                                     String rukunum, String xslgort, String xsprocharg) {
        BusiImBox tuikubox = new BusiImBox();

        tuikubox.setProcode(procode);
        tuikubox.setLinkNo(procode + "-" + System.currentTimeMillis());
        tuikubox.setAssboxno(boxno);
        tuikubox.setBoxNum(new BigDecimal(num));
        tuikubox.setMaterialCode(goodsno);
        tuikubox.setMaterialName(goodsname);
        tuikubox.setProcharg(procharg);
        tuikubox.setCharg(charg);
        tuikubox.setUnit(unit);
        tuikubox.setType(type);
        tuikubox.setFactory(factory);
        tuikubox.setLgort(lgort);

        tuikubox.setDrbs(id);
        tuikubox.setSupplierCode(suplycode);
        tuikubox.setSupplierName(suplyname);
        tuikubox.setPdNum(new BigDecimal(num));
        tuikubox.setBoxNo(boxno);

        // 其他扩展字段
        if (StrUtil.isNotEmpty(rukunum)) {
            log.debug("入库数量参数：rukunum={}", rukunum);
        }
        if (StrUtil.isNotEmpty(xslgort)) {
            log.debug("销售库存地点参数：xslgort={}", xslgort);
        }
        if (StrUtil.isNotEmpty(xsprocharg)) {
            log.debug("销售生产批次参数：xsprocharg={}", xsprocharg);
        }

        return tuikubox;
    }
}