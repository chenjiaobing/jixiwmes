package com.base.modules.wms.aspect;

import com.alibaba.fastjson.JSON;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiStockHis;
import com.base.modules.wms.busi.entity.BusiStockSeq;
import com.base.modules.wms.busi.service.IBusiStockHisService;
import com.base.modules.wms.busi.service.IBusiStockSeqService;
import org.apache.commons.lang.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


/**
 * 库存切面，每次操作库存的时候都在历史库存表插入一条记录
 *
 * @Author base-boot
 * @email baseos@163.com
 * @Date 2018年1月14日
 */
@Aspect
@Component
public class StockHisAspect {

    @Resource
    private IBusiStockHisService stockHisService;
    @Resource
    private IBusiStockSeqService stockSeqService;
    @Resource
    private IBaseBinService baseBinService;

    @Pointcut("execution (* com.base.*.wms.busi.mapper.BusiStockMapper.insert(..))")
    public void logPointCut() {

    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();

        //执行方法
        Object result = point.proceed();

        //执行时长(毫秒)
        long time = System.currentTimeMillis() - beginTime;

        //保存日志
        saveStockHis(point, time, result);

        return result;
    }

    private void saveStockHis(ProceedingJoinPoint joinPoint, long time, Object obj) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        //获取请求参数
        List<Object> objects = Arrays.asList(joinPoint.getArgs());



        if (!CollectionUtils.isEmpty(objects)){

            String jsonString = JSON.toJSONString(objects);

            try {
                BusiStock stock = (BusiStock) objects.get(0);
                if (stock == null) {
                    return;
                }

                BusiStockHis stockHis = new BusiStockHis();
                BeanUtils.copyProperties(stock,stockHis);
                stockHis.setBakTime(new Date());
                stockHis.setBakDate(DateUtils.date2Str(new Date(),DateUtils.date_sdf.get()));
                stockHis.setBakUser(CommonConstant.USER_DATA_AUTH_ADMIN);
                //保存历史库存
                stockHisService.save(stockHis);
                if (StringUtils.isNotBlank(stockHis.getStackNo())
                        && StringUtils.isNotBlank(stockHis.getStorageCode())
                        && CommonConstant.STOCK_STATUS_LP.equals(stockHis.getStorageType())
                        && stockHis.getStockNum().compareTo(BigDecimal.ZERO) > 0){
                    // 更新库存排序表
                    BusiStockSeq stockSeq = stockSeqService.getByBinNoAndStackNo(stockHis.getStackNo(),stockHis.getStorageCode());
                    if (stockSeq == null) {
                        BusiStockSeq seq = new BusiStockSeq();
                        seq.setBinNo(stockHis.getStorageCode());
                        seq.setStackNo(stockHis.getStackNo());
                        seq.setUpdateTime(new Date());
                        stockSeqService.save(seq);
                    }else{
                        stockSeq.setUpdateTime(new Date());
                        stockSeqService.updateById(stockSeq);
                    }

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
