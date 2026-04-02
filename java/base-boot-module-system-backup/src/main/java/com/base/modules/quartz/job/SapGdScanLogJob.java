package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.BusiGdScanLog;
import com.base.modules.wms.busi.entity.BusiPlan;
import com.base.modules.wms.busi.entity.BusiXxScanLog;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.sps.service.ISpsTaskService;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * 读取过点扫描定时器，更新线边库存
 *
 * @Author base-boot
 */
@Slf4j
public class SapGdScanLogJob implements Job {


    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiPoHService poHService;
    @Autowired
    private IBusiPoIService poIService;
    @Autowired
    private IBaseBomService bomService;
    @Autowired
    private IBaseBomChildrenService bomChildrenService;
    @Autowired
    private IBusiGdScanLogService gdScanLogService;
    @Autowired
    private IBusiPlanService planService;

    @Autowired
    private PlanManageJob planManageJob;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBaseGoodsTransportStorService goodsTransportStorService;
    @Autowired
    private IBusiTaskShengjuService taskShangjuService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBaseSupplyService supplyService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiTaskYikuService yikuService;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiXxScanLogService xxScanLogService;
    @Autowired
    private ISpsTaskService spsTaskService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        readGdScanLog();
        log.info(String.format(" Base-Boot 下线扫描定时任务执行 !  时间:" + DateUtils.getTimestamp()));
    }

    public void readGdScanLog() {

        String byKey = sysDictService.queryDictTextByKey(SAP_GD_SCAN_DICT, SAP_GD_SCAN_DICT_KEY_SCAN_TYPE);

        if (SAP_GD_SCAN_TYPE_SCAN.equals(byKey)) {
			List<BusiXxScanLog> list;

			synchronized (SapGdScanLogJob.class) {
				LambdaQueryWrapper<BusiXxScanLog> qwXx = new LambdaQueryWrapper<>();
				qwXx.eq(BusiXxScanLog::getAttr1, BUSI_DEFAULT_STATUS_0);
				qwXx.eq(BusiXxScanLog::getScanType, BUSI_SCAN_TYPE_RBGD);
				qwXx.orderByAsc(BusiXxScanLog::getCreateTime);
				list = xxScanLogService.list(qwXx);

				for (BusiXxScanLog busiXxScanLog : list) {
					// 全部更新为已扣
					busiXxScanLog.setAttr1(BUSI_DEFAULT_STATUS_1);
					xxScanLogService.updateById(busiXxScanLog);
				}
			}

            LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
            qwGoods.isNotNull(BaseGoods::getMaterialCode);
            qwGoods.isNotNull(BaseGoods::getMaterialType);
            List<BaseGoods> goodsList = goodsService.list();

            Map<String, List<BaseGoods>> goodsNoMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));

			for (BusiXxScanLog busiXxScanLog : list) {
                try {
					// 通过设备编号找到绑定的仓位
					String macNo = busiXxScanLog.getBinNo();

					BaseBin bin = binService.getByMacNo(macNo);
					if (bin == null) {
						continue;
					}
                    ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(bin.getWarehouseCode());

                    // SPS物料随车移动
                    spsTaskService.transferStock(bin.getBinNo(), busiXxScanLog.getVin());

                    String binNo = bin.getBinNo();
                    binNo = StringUtil.replaceLR(binNo);

                    // 执行下线扫描
                    stockService.updateXbStock(busiXxScanLog.getAttr4(), binNo, macNo,goodsNoMap,whControl.getIsActSps());

                    String lastBinNo = sysDictService.queryDictTextByKey(DICT_XIANBIAN_BIN,BUSI_XIANBIAN_LAST_BIN);
                    if (StringUtils.isBlank(lastBinNo)){
                        lastBinNo = BUSI_XIANBIAN_BIN_LAST;
                    }
                    if (lastBinNo.equals(binNo)){
                        // 计算总下线数量，更新计划
                        LambdaQueryWrapper<BusiXxScanLog> qwXX = new LambdaQueryWrapper<>();
                        qwXX.eq(BusiXxScanLog::getBinNo,macNo);
                        qwXX.eq(BusiXxScanLog::getAttr4,busiXxScanLog.getAttr4());
                        int count = xxScanLogService.count();

                        BusiPlan plan = planService.getByMesNo(busiXxScanLog.getAttr4());
                        int attr4 = StringUtils.isNotBlank(plan.getAttr4()) ? Integer.parseInt(plan.getAttr4()) : 0;
                        if (count >= attr4){
                            plan.setStatus(TASK_DAYPLAN_STATUS_YWC);
                            planService.updateById(plan);
                        }
                    }

                    busiXxScanLog.setAttr1(BUSI_DEFAULT_STATUS_2);
                    xxScanLogService.updateById(busiXxScanLog);
                } catch (Exception e) {
					busiXxScanLog.setRemark("库存扣除失败");
					busiXxScanLog.setAttr1(BUSI_DEFAULT_STATUS_2);
					xxScanLogService.updateById(busiXxScanLog);
                    log.info("线边扣料异常："+e.getMessage());
                }
            }


        } else {
            // 计算模式把过点模式的记录置为已读   TODO 废弃
            LambdaUpdateWrapper<BusiXxScanLog> upXx = new LambdaUpdateWrapper<>();
            upXx.eq(BusiXxScanLog::getAttr1, BUSI_DEFAULT_STATUS_0);
            upXx.eq(BusiXxScanLog::getScanType, BUSI_SCAN_TYPE_RBGD);
            upXx.set(BusiXxScanLog::getAttr1, BUSI_DEFAULT_STATUS_1);
            xxScanLogService.update(upXx);

            LambdaQueryWrapper<BusiGdScanLog> qwGd5 = new LambdaQueryWrapper<>();
            qwGd5.eq(BusiGdScanLog::getIsRead, BUSI_DEFAULT_STATUS_0);
            qwGd5.in(BusiGdScanLog::getDtype, BUSI_XIAXIAN_GONGWEI_D01, BUSI_XIAXIAN_GONGWEI_D02);
            qwGd5.last(" order by concat(cdate,ctime) asc ");
            List<BusiGdScanLog> list = gdScanLogService.list(qwGd5);

            List<String> binNos = wmsBuisUtil.getBinsByGoodsStorTypeNo(CommonConstant.BASE_STORETYPE_XIANBIAN);

            if (!CollectionUtils.isEmpty(list)) {
                for (int i = 0; i < list.size(); i++) {
                    BusiGdScanLog nextScanLog = list.get(i);
                    String dtype = nextScanLog.getDtype(); //扫描点
                    // 不同站点独立维护一个自增序号
                    setSeqNum(nextScanLog, dtype);
                    nextScanLog.setIsRead(BUSI_DEFAULT_STATUS_1);
                    // 保存过站信息
                    gdScanLogService.updateById(nextScanLog); // 保存过点信息
                    // 当扫描点未 D01 时为总装上线
                    if (BUSI_XIAXIAN_GONGWEI_D01.equalsIgnoreCase(dtype)) {
                        log.info("过站信息D01开始执行总装上线逻辑；生产订单号:{}", nextScanLog.getAufnr());

                        String aufnr = nextScanLog.getAufnr();

                        LambdaQueryWrapper<BusiPlan> qwPlan = new LambdaQueryWrapper<>();
                        qwPlan.eq(BusiPlan::getMesNo, aufnr);
                        BusiPlan plan = planService.getOne(qwPlan, false);
                        if (plan != null) {
                            BigDecimal actualNum = plan.getActualNum() != null ? plan.getActualNum() : BigDecimal.ZERO;
                            plan.setActualNum(actualNum.add(BigDecimal.ONE));
                            planService.updateById(plan);
                        }

                        // 获取上一个过点信息的记录
                        LambdaQueryWrapper<BusiGdScanLog> qwGd1 = new LambdaQueryWrapper<>();
                        qwGd1.eq(BusiGdScanLog::getDtype, dtype);
                        qwGd1.eq(BusiGdScanLog::getSeq, nextScanLog.getSeq() - 79);
                        qwGd1.eq(BusiGdScanLog::getFlag, BUSI_DEFAULT_STATUS_1);
                        int preD02 = gdScanLogService.count(qwGd1);
                        if (true) { // 无法计算，只走D02下线扣减
                            continue;
                        }

                        // 证明上一个过点已下线
//							LambdaQueryWrapper<BusiGdScanLog> qwGd6 = new LambdaQueryWrapper<>();
//							qwGd6.eq(BusiGdScanLog::getAufnr,pre.getAufnr());
//							qwGd6.eq(BusiGdScanLog::getSernr,pre.getSernr());
//							qwGd6.eq(BusiGdScanLog::getDtype,BUSI_XIAXIAN_GONGWEI_D01);
//							qwGd6.eq(BusiGdScanLog::getFlag,BUSI_DEFAULT_STATUS_1);
//							int preD02 = gdScanLogService.count(qwGd6);
                        log.info("开始循环72工位扣减对应工位库存");
                        log.info("当前过点信息===》》{}", nextScanLog);
                        // 72个工位
                        int index = 0;
                        for (int j = 0; j < binNos.size(); j++) {
                            // 获取上一个过点信息的记录
                            Integer seq = nextScanLog.getSeq() - j;
                            LambdaQueryWrapper<BusiGdScanLog> qwGd7 = new LambdaQueryWrapper<>();
                            qwGd7.eq(BusiGdScanLog::getDtype, dtype);
                            qwGd7.eq(BusiGdScanLog::getSeq, seq);
                            qwGd7.eq(BusiGdScanLog::getFlag, BUSI_DEFAULT_STATUS_0);
                            BusiGdScanLog scanLog = gdScanLogService.getOne(qwGd7);

                            log.info("上一个过点信息===》》{}", scanLog);

                            // 是否要执行上线扣减
                            if (scanLog == null) {
                                break;
                            }

                            String bin = binNos.get(index);
                            index++;

                            // 执行下线扫描
                            try {
//									stockService.updateXbStock(scanLog,bin);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                        log.info("循环工位扣减对应工位库存结束");

                        log.info("过站信息执行总装上线逻辑结束！更新上线排序计划实际上线数量！");
                    }

                    // 当扫描点未 D02 时为总装下线
                    if ("D02".equalsIgnoreCase(dtype)) {
                        nextScanLog.setFlag(BUSI_DEFAULT_STATUS_1);
                        gdScanLogService.updateById(nextScanLog);
                        //
                        LambdaQueryWrapper<BusiGdScanLog> qwGd2 = new LambdaQueryWrapper<>();
                        qwGd2.eq(BusiGdScanLog::getAufnr, nextScanLog.getAufnr());
                        qwGd2.eq(BusiGdScanLog::getSernr, nextScanLog.getSernr());
                        qwGd2.eq(BusiGdScanLog::getDtype, BUSI_XIAXIAN_GONGWEI_D01);
                        BusiGdScanLog scanLog1 = gdScanLogService.getOne(qwGd2);
                        log.info("过站信息D02执行总装上线逻辑！{}", scanLog1);

                        if (scanLog1 == null) {
                            continue;
                        }

                        scanLog1.setFlag(BUSI_DEFAULT_STATUS_1);
                        gdScanLogService.updateById(scanLog1);

                        Integer seq = scanLog1.getSeq();

                        // 72个工位
                        for (int j = binNos.size() - 1; j >= 0; j--) {
                            // 获取除第72工位外的其他工位
                            LambdaQueryWrapper<BusiGdScanLog> qwGd1 = new LambdaQueryWrapper<>();
                            qwGd1.eq(BusiGdScanLog::getDtype, BUSI_XIAXIAN_GONGWEI_D01);
                            qwGd1.eq(BusiGdScanLog::getSeq, seq++);
                            qwGd1.eq(BusiGdScanLog::getFlag, BUSI_DEFAULT_STATUS_0);

                            BusiGdScanLog scanLog = gdScanLogService.getOne(qwGd1);

                            if (scanLog == null) {
                                break;
                            }

                            String binNo = binNos.get(j);

                            // 执行下线扫描
                            try {
//									stockService.updateXbStock(scanLog.getAufnr(),binNo,null);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 不同站点独立维护一个自增序号
     *
     * @param nextScanLog
     * @param dtype
     */
    private void setSeqNum(BusiGdScanLog nextScanLog, String dtype) {
        LambdaQueryWrapper<BusiGdScanLog> qwGd1 = new LambdaQueryWrapper<>();
        qwGd1.eq(BusiGdScanLog::getDtype, dtype);
        qwGd1.orderByDesc(BusiGdScanLog::getSeq);
        Page<BusiGdScanLog> page = new Page<>(1, 1);
        List<BusiGdScanLog> scanLogs = gdScanLogService.page(page, qwGd1).getRecords();
        if (!CollectionUtils.isEmpty(scanLogs)) {
            BusiGdScanLog scanLog = scanLogs.get(0);
            int seq = scanLog.getSeq() != null ? scanLog.getSeq() : 1;
            nextScanLog.setSeq(++seq);
        } else {
            nextScanLog.setSeq(1);
        }
    }

}
