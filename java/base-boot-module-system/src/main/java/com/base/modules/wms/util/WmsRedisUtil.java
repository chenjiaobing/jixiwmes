package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.config.entity.*;
import com.base.modules.wms.config.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * redis 工具类
 * @Author base-boot
 *
 */
@Component
@Slf4j
public class WmsRedisUtil {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private IConfWhControlService whControlService;

    @Autowired
    private IConfStrategyWhService strategyWhService;
    @Autowired
    private IBaseWorkTimeService workTimeService;
    @Autowired
    private IConfStrategyGrOrderByService strategyGrOrderByService;
    @Autowired
    private IConfStrategyGiOrderByService strategyGiOrderByService;

    @Autowired
    private IConfStorTypeService storTypeService;
    @Autowired
    private IConfCodeService codeService;
    @Autowired
    private IConfWhService whService;
    @Autowired
    private IBaseScheduleInfoService scheduleInfoService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseUserConfService userConfService;

    @Autowired
    private ISysDictService sysDictService;


    public Object queryConfTableType(String confType,String key1,String key2,String key3,String key4,String key5,String key6,String key7,String key8,String key9,String key10){
        StringBuilder sb = new StringBuilder(CommonConstant.PREFIX_REDIS_CONF);
        if ("conf_wh_control".equals(confType)){
            sb.append(confType).append("_").append(key1);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfWhControl> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            obj = whControlService.getOne(qw, false);
            if (obj == null) {
                ConfWhControl whControl = new ConfWhControl();
                whControl.setTimeUnit(DATE_UNIT_MM);
                obj = whControl;
            }
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;

        }else if (CommonConstant.GET_CONF_CODE.equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfCode> qw = new QueryWrapper<>();
            qw.eq("table_name",key1);
            if(StringUtil.isNotEmpty(key2)){
                qw.eq("code_type",key2);
            }else{
                qw.eq("code_type","default");
            }
            List<ConfCode> list = codeService.list(qw);
            if (list != null && list.size() > 0) {
                obj = list.get(0);
            }
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;

        }else if ("conf_strategy_wh".equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2).append("_").append(key3).append("_").append(key4);
            if (StringUtils.isNotEmpty(sysDictService.queryDictTextByKey(DICT_CODE_HL_PROD, BASE_PROD_HL))){
                key5 = "0";
            }else {
                if(StringUtils.isBlank(key5)){
                    key5 = "0";
                }
            }
            sb.append("_").append(key5);

            if(StringUtils.isNotBlank(key6)){
                sb.append("_").append(key6);
            }

            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfStrategyWh> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            qw.eq("task_op",key2);
            qw.eq("mat_stor_type_no",key3);
            qw.eq("stock_type",key4);
            qw.eq("priority",key5);
            if(StringUtils.isNotBlank(key6)){
                qw.like("order_type",key6);
            }
            obj = strategyWhService.getOne(qw,false);
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;
        }else if (CommonConstant.TABLE_NAME_CONF_STORE_TYPE.equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfStorType> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            qw.eq("stor_type_no",key2);
            obj = storTypeService.getOne(qw,false);
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;
        }else if ("base_work_time".equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2).append("_").append(key3);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }

            QueryWrapper<BaseWorkTime> qw = new QueryWrapper<>();
            qw.eq("material_code",key1);
            qw.eq("flow_type",key3);
            obj = workTimeService.getOne(qw,false);

            if (obj == null){
                qw = new QueryWrapper<>();
                qw.eq("gtype_code",key2);
                qw.eq("flow_type",key3);
                obj = workTimeService.getOne(qw,false);
            }

            if (obj == null){//获取标准工时
                qw = new QueryWrapper<>();
                qw.eq("flow_type","stand");
                obj = workTimeService.getOne(qw,false);
            }

            if (obj == null){
                BaseWorkTime time = new BaseWorkTime();
                time.setStandardHour(BigDecimal.ONE);
                obj = time;
            }

            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;
        }else if ("conf_strategy_gr_order_by".equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfStrategyGrOrderBy> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            qw.eq("stor_type_no",key2);
            obj = strategyGrOrderByService.getOne(qw, false);
            if (obj == null) {
                ConfStrategyGrOrderBy grOrderBy = new ConfStrategyGrOrderBy();
                grOrderBy.setGrOrderBy1("1");
                grOrderBy.setGrOrderBy1("2");
                obj = grOrderBy;
            }

            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;

        }else if ("conf_strategy_gi_order_by".equals(confType)){
            sb.append(confType).append("_").append(key1).append("_").append(key2);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfStrategyGiOrderBy> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            qw.eq("stor_type_no",key2);
            obj = strategyGiOrderByService.getOne(qw, false);

            if (obj == null) {
                ConfStrategyGiOrderBy grOrderBy = new ConfStrategyGiOrderBy();
                grOrderBy.setGiOrderBy1("1");
                grOrderBy.setGiOrderBy1("2");
                obj = grOrderBy;
            }
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;

        }else if ("conf_wh".equals(confType)){
            sb.append(confType).append("_").append(key1);
            Object obj = redisUtil.get(sb.toString());
            if (obj != null){
                return obj;
            }
            QueryWrapper<ConfWh> qw = new QueryWrapper<>();
            qw.eq("warehouse_code",key1);
            obj = whService.getOne(qw, false);
            redisUtil.set(sb.toString(), obj);
            log.info("存入缓存：{}",sb);
            return obj;

        }
        return null;
    }

    public BaseWorkTime queryWorkTime(String code,String type, String taskType){
        return (BaseWorkTime) queryConfTableType("base_work_time", code, type, taskType, null, null, null, null, null, null, null);
    }
    public ConfWhControl queryConfWhControl(String warehouseCode){
        return (ConfWhControl) queryConfTableType("conf_wh_control", warehouseCode, null, null, null, null, null, null, null, null, null);
    }

    /**
     *
     * @param confType
     * @param key1 班次
     * @param key2 操作
     * @param key3 单号
     * @param materialCode
     * @param priority
     * @param gzr 工作日
     * @param warehouseCode
     * @param binNo
     * @param supplierCode
     * @return
     */
    public List<Object> queryRedisList(String confType, String key1, String key2, String key3, String goodsGroup, String priority, Date gzr,String warehouseCode,String binNo,String supplierCode){

        StringBuilder sb = new StringBuilder(CommonConstant.PREFIX_REDIS_CONF);
        if ("get_oper_user".equals(confType)){
            if (StringUtils.isBlank(priority)){
                priority = "0";
            }
            sb.append(confType).append("_").append(key3);
            List<Object> obj;
//            List<Object> obj = redisUtil.lGet(sb.toString(),0,-1);
//            if (!obj.isEmpty()){
//                return obj;
//            }
            if (gzr == null) {
                gzr = new Date();
            }

            int day = DateUtil.getDay(gzr);
            String month = DateUtil.convert2String(gzr, "yyyy-MM");

            LambdaQueryWrapper<BaseScheduleInfo> qwSchedule = new LambdaQueryWrapper<>();

            qwSchedule.eq(BaseScheduleInfo::getPbType,key1); // 班次，排班类型
            qwSchedule.eq(BaseScheduleInfo::getPlanDate,month); // 月
            qwSchedule.eq(BaseScheduleInfo::getPlanDay,day); // 日
            qwSchedule.gt(BaseScheduleInfo::getFreeTime,0); // 空闲时间
            List<BaseScheduleInfo> scheduleInfos = scheduleInfoService.list(qwSchedule);

            List<Object> useUserConfs = new ArrayList<>();

            if (!CollectionUtils.isEmpty(scheduleInfos)){

                List<String> userNos = scheduleInfos.stream().map(BaseScheduleInfo::getUserNo).collect(Collectors.toList());

                LambdaQueryWrapper<BaseUserConf> qwUserConf = new LambdaQueryWrapper<>();
                qwUserConf.in(BaseUserConf::getUserNo,userNos);
                qwUserConf.eq(BaseUserConf::getConfItem,key2); // 操作
                qwUserConf.eq(BaseUserConf::getPriority,priority); // 优先级
                if (StringUtils.isNotBlank(warehouseCode)){ // 仓库编号
                    qwUserConf.like(BaseUserConf::getWarehouseCode,warehouseCode);
                }
                if (StringUtils.isNotBlank(goodsGroup)){    // 物料组
                    qwUserConf.and(q -> {
                        q.like(BaseUserConf::getGoodsGroup,goodsGroup).or().isNull(BaseUserConf::getGoodsGroup);
                    });
                }

                if (StringUtils.isNotBlank(supplierCode)){ // 关联供应商
                    qwUserConf.and(q -> {
                        q.like(BaseUserConf::getSupplyNo,supplierCode).or()
                                .isNull(BaseUserConf::getSupplyNo);
                    });
                }
                if (StringUtils.isNotBlank(binNo)){ // 仓位组
                    BaseBin bin = binService.getByBinNoOrRfid(binNo);
                    if (bin != null) {
                        String binGroup = bin.getBinGroup();
                        if (StringUtils.isNotBlank(binGroup)){
                            qwUserConf.and(q -> {
                                q.like(BaseUserConf::getBinGroup,binGroup).or().isNull(BaseUserConf::getBinGroup);
                            });
                        }
                    }
                }

                List<BaseUserConf> userConfs = userConfService.list(qwUserConf);

                // 根据占用时间排序
                scheduleInfos = scheduleInfos.stream().sorted(Comparator.comparing(BaseScheduleInfo::getOccupyTime)).collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(userConfs)){
                    for (BaseScheduleInfo scheduleInfo : scheduleInfos) {
                        Optional<BaseUserConf> first = userConfs.stream().filter(q -> q.getUserNo().equals(scheduleInfo.getUserNo())).findFirst();
                        if (first.isPresent()){
                            useUserConfs.add(scheduleInfo);
                            break;
                        }
                    }
                }

            }

            if (CollectionUtils.isEmpty(useUserConfs)) {
                BaseUserConf info = new BaseUserConf();
                info.setUserNo("admin");
                useUserConfs.add(info);
            }
            obj = useUserConfs;
//            redisUtil.lSet(sb.toString(), obj, 1000 * 60);
//            log.info("存入缓存：{}",sb);
            return obj;

        }
        return null;
    }

    public void del(String confType,String key1,String key2,String key3){
        StringBuilder sb = new StringBuilder(CommonConstant.PREFIX_REDIS_CONF);
        if ("get_oper_user".equals(confType)){
            sb.append(confType).append("_").append(key3);
        }
        log.info("删除缓存：{}",sb);
        redisUtil.del(sb.toString());
    }


    public ConfStorType queryStorType(String storTypeNo, String warehouseCode) {

        return  (ConfStorType) queryConfTableType("conf_store_type", warehouseCode, storTypeNo, null, null, null, null, null, null, null, null);

    }

    public BigDecimal getWorkTime(String materialCode, String goodsType,String taskType) {

        BaseWorkTime workTime = (BaseWorkTime) queryConfTableType("base_work_time", materialCode, goodsType, taskType, null, null, null, null, null, null, null);
        if (workTime == null) {
            workTime = new BaseWorkTime();
            workTime.setStandardHour(BigDecimal.ONE);
        }
        // 每工时能做的基础数量
        return workTime.getStandardHour();
    }
}
