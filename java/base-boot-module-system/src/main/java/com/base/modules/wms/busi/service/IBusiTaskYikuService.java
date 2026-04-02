package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskYiku;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.ot.entity.OtLyTask;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 移库任务
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
public interface IBusiTaskYikuService extends IService<BusiTaskYiku> {

    BusiTaskYiku generateTaskYiku(OtLyTask lyId);

    void generateTaskYikuByUniqueNo(BusiStockWv stockWv);
    List<BusiTaskYiku> generateTaskYikuByUniqueNo(List<BusiImBox> boxes, String type,String stackNo,String binNo );
    List<BusiTaskYiku> generateTaskYikuByUniqueNo1(List<BusiImBox> boxes, String type,String stackNo,String binNo );

    void generateTaskYikuByStock(BusiStock busiStock);
    void generateTaskImByStock(String warehouseCode,String storTypeNo,String linkNo,String stackNo,BigDecimal taskNum);
    void generateTaskYikuByStock(BusiStockWv stockWv);
    void generateTaskYikuByStockWv(BusiStockWv busiStock, BigDecimal big, Integer i, BusiTaskIm taskIm,String yikuType);

    void generateTaskYikuByImNo(String linkNo);

    void addZTyiku(String stackNo, String binNo);
    void addZTyiku(String stackNo, String binNo,String type,String useType);
    void addZTyiku3(String stackNo, String binNo,String type,String useType,String warehouseCode);
    void addZTyiku2(String stackNo, String binNo,String type,String useType,String stockNum, String uniqueno, String newBoxNo,String linkno);
    void addZTyiku(String stackNo, String binNo,String type,String useType,String newGoodsNo);

    void cancelYiku(String linkNo, String stackNo, BigDecimal taskNum);

    void addZTyikuLw(List<BusiStockWv> list, String query05, String listType);
}
