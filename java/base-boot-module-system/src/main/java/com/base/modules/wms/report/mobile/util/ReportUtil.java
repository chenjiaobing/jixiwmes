package com.base.modules.wms.report.mobile.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.base.common.constant.CommonConstant.*;

@Slf4j
@Component
public  class ReportUtil {


    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiTaskImService busiTaskImService;

    public   String getstocksumbytype(String warehouseCode,String stocktype,String materialCode){
        String stocksum = "0";
        // TODO: 2022/4/10
        /** 库存类型*/
        String STOCK_API_STATUS_ZY = "zy";  //正在使用

        String STOCK_API_STATUS_WL = "wl";//未来计划需求
        //获取在线任务的
        String STOCK_API_STATUS_ZT = "zt";//在途库存
        /** 库存类型*/
        String STOCK_API_STATUS_ZK = "zk";//在库库存
        String STOCK_API_STATUS_YC = "yc";//在库库存

        if (STOCK_API_STATUS_ZY.equals(stocktype)){
            // 查询所有占用库存
            QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
            qwStockWv.select(" SUM(STOCK_NUM) stock_num");
            qwStockWv.eq("material_code",materialCode);
            if(StringUtil.isNotEmpty(warehouseCode)){
                qwStockWv.eq("wh_NO",warehouseCode);
            }

            qwStockWv.eq("STORAGE_TYPE",STOCK_STATUS_ZY);
            BusiStockWv stockWv = stockWvService.getOne(qwStockWv);
            if (stockWv != null){
                return stockWv.getStockNum().toString();
            }
        }

        if (STOCK_API_STATUS_WL.equals(stocktype)){
            /** 库存类型*/
            QueryWrapper<BusiTaskIm> qwTaskIm = new QueryWrapper<>();
            qwTaskIm.select(" SUM(task_num) task_num" );
            qwTaskIm.eq("task_type",TASK_TYPE_YUEKU);
            qwTaskIm.eq("task_status",TASK_STATUS_WWC);
            qwTaskIm.eq("material_code",materialCode);
            if(StringUtil.isNotEmpty(warehouseCode)){
                qwTaskIm.eq("wh_NO",warehouseCode);
            }

            BusiTaskIm taskIm = busiTaskImService.getOne(qwTaskIm);

            if (taskIm != null){
                return taskIm.getTaskNum().toString();
            }
        }

        if (STOCK_API_STATUS_ZT.equals(stocktype)){
            // 查询所有占用库存
            QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
            qwStockWv.select(" SUM(STOCK_NUM) stock_num");
            qwStockWv.eq("material_code",materialCode);
            if(StringUtil.isNotEmpty(warehouseCode)){
                qwStockWv.eq("wh_NO",warehouseCode);
            }

            qwStockWv.eq("STORAGE_TYPE",STOCK_STATUS_ZT);
            BusiStockWv stockWv = stockWvService.getOne(qwStockWv);
            if (stockWv != null){
                return stockWv.getStockNum().toString();
            }
        }

        if (STOCK_API_STATUS_ZK.equals(stocktype)){
            // 查询所有占用库存
            QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
            qwStockWv.select(" SUM(STOCK_NUM) stock_num");
            qwStockWv.eq("material_code",materialCode);
            if(StringUtil.isNotEmpty(warehouseCode)){
                qwStockWv.eq("wh_NO",warehouseCode);
            }


            qwStockWv.eq("STORAGE_TYPE",STOCK_STATUS_LP);
            BusiStockWv stockWv = stockWvService.getOne(qwStockWv);
            if (stockWv != null){
                return stockWv.getStockNum().toString();
            }
        }
        if (STOCK_API_STATUS_YC.equals(stocktype)){
            // 查询所有占用库存
            QueryWrapper<BusiStockWv> qwStockWv = new QueryWrapper<>();
            qwStockWv.select(" SUM(STOCK_NUM) stock_num");
            qwStockWv.eq("material_code",materialCode);
            if(StringUtil.isNotEmpty(warehouseCode)){
                qwStockWv.eq("wh_NO",warehouseCode);
            }

            qwStockWv.eq("STORAGE_TYPE",STOCK_STATUS_LP);
            BusiStockWv stockWv = stockWvService.getOne(qwStockWv);
            if (stockWv != null){
                return stockWv.getStockNum().toString();
            }
        }


        return  stocksum;
    }


}
