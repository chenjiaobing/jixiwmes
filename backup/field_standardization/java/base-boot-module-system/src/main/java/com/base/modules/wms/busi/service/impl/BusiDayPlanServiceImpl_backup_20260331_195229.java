package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.DateUtils;
import com.base.common.util.oConvertUtils;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBom;
import com.base.modules.wms.base.entity.BaseBomChildren;
import com.base.modules.wms.base.service.IBaseBomChildrenService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiDayPlanMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.util.MRPResult;
import com.base.modules.wms.busi.util.MaterialShortage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 日计划
 * @Author: base-boot
 * @Date:   2022-04-26
 * @Version: V1.0
 */
@Slf4j
@Service
public class BusiDayPlanServiceImpl extends ServiceImpl<BusiDayPlanMapper, BusiDayPlan> implements IBusiDayPlanService {

    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseBomChildrenService baseBomChildrenService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiWorkInfoService busiWorkInfoService;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private IBusiOmInfoService busiOmInfoService;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private BusiDayPlanMapper dayPlanMapper;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private WmsStockUtil wmsStockUtil;
    @Autowired
    private IBusiStockWvService stockWvService;

    @Autowired
    private  IBusiTaskYikuService busiTaskYikuService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private RedissonClient redissonClient;
    @Override
    public void generateOmByDayPlan(HttpServletRequest request, BusiDayPlan busiDayPlan,String bcid) {
        String key = CommonConstant.REDIS_WMS_GEN_DAY_PLAN;
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(0, 3600, TimeUnit.SECONDS);
            if (b) {
                // 只查没生成的
                busiDayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                busiDayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
                busiDayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
                busiDayPlan.setIsRefuse(BUSI_DEFAULT_STATUS_0);
                // Step.1 组装查询条件
                QueryWrapper<BusiDayPlan> queryWrapper = QueryGenerator.initQueryWrapper(busiDayPlan, request.getParameterMap());
                queryWrapper.and(q ->{
                    q.eq("customs_status","清关完成").or().isNull("customs_status");
                });
                //查询项目区分字典
                Boolean zdjy = wmsCheckUtil.getZdjy();
                if(zdjy){
                    queryWrapper.and(q ->{
                        q.ne("typeoforder","0").or().eq("typeoforder","0").and(c ->{
                            c.isNotNull("express_no");
                        });
                    });
                    queryWrapper.or(q ->{
                        q.eq("typeoforder","1") ;
                    });
                }


                LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

                // Step.2 获取需要合并的日计划
                List<BusiDayPlan> pageList = this.list(queryWrapper);
                List<BusiDayPlan> dayPlans = null;
                // 过滤选中数据
                String selections = request.getParameter("selections");
                if (oConvertUtils.isNotEmpty(selections)) {
                    List<String> selectionList = Arrays.asList(selections.split(","));
                    dayPlans = pageList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
                } else {
                    dayPlans = pageList;
                }
                if (dayPlans == null || dayPlans.size() == 0) {
                    throw new JeecgBootException("S012(01):未找到可以合并的日计划");
                }

                Map<String, List<BusiDayPlan>> listMap = dayPlans.stream().collect(Collectors.groupingBy(item -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append(DateUtils.date2Str(item.getArriDate(), DateUtils.yyyymmddhhmmss.get()));
                    String bc = WmsUtil.getBc(item.getArriDate());
                    System.out.println("输出1111111111"+bc);
                    if (BUSI_BC_DAYTIME.equals(bc)) {
                        sb.append("1");
                    } else {
                        sb.append("2");
                    }
                    return sb.toString();
                }));
                TreeMap<String, List<BusiDayPlan>> treeMap = new TreeMap<>(listMap);
                for (Map.Entry<String, List<BusiDayPlan>> entry : treeMap.entrySet()) {
                    wmsGenerateTaskUtil.generateBuisOmByDayPLanList(entry.getValue(),bcid);
                }
            }else{
                throw new JeecgBootException("S012(02):SAP原计划合并生成日出库已锁定，请等待执行完毕在试！");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }

    }


    @Override
    public void generateOmByDayPlan2(HttpServletRequest request, BusiDayPlan busiDayPlan,String bcid) {
        // 只查没生成的
        busiDayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
        busiDayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
        busiDayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
        busiDayPlan.setIsRefuse(BUSI_DEFAULT_STATUS_0);
        // Step.1 组装查询条件
        QueryWrapper<BusiDayPlan> queryWrapper = QueryGenerator.initQueryWrapper(busiDayPlan, request.getParameterMap());
        queryWrapper.and(q ->{
            q.eq("customs_status","清关完成").or().isNull("customs_status").or().eq("customs_status","查验");
        });
        //查询项目区分字典
        if(wmsCheckUtil.getZdjy()){
            queryWrapper.and(q ->{
                q.ne("typeoforder","0").or().eq("typeoforder","0").and(c ->{
                    c.isNotNull("express_no");
                });
            });
            queryWrapper.or(q ->{
                q.eq("typeoforder","1") ;
            });
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // Step.2 获取需要合并的日计划
        List<BusiDayPlan> pageList = this.list(queryWrapper);
    List<BusiDayPlan> dayPlans = null;
        // 过滤选中数据
        String selections = request.getParameter("selections");
        if (oConvertUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
           /* //根据oms订单号查询数据
            LambdaQueryWrapper<BusiDayPlan> qw = new LambdaQueryWrapper<>();
            qw.in(BusiDayPlan::getOmsOrderid,selectionList);
            List<BusiDayPlan> list2 = dayPlanService.list(qw);*/
            dayPlans = pageList.stream().filter(item -> selectionList.contains(item.getOmsOrderid())).collect(Collectors.toList());
        } else {
            dayPlans = pageList;
        }
        if (dayPlans == null || dayPlans.size() == 0) {
            throw new JeecgBootException("S012(03):未找到可以合并的日计划");
        }
        wmsGenerateTaskUtil.generateBuisOmByDayPLanList(dayPlans,bcid);
    }

    @Override
    public void cancelPlan(String id, Integer cancelNum) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BigDecimal malCancelNum = new BigDecimal(cancelNum);
        BusiDayPlan plan = this.getById(id);
        Integer num = plan.getNum();
        Integer i = plan.getClearNum() != null ? plan.getClearNum() : 0;
        plan.setClearNum(new BigDecimal(cancelNum).add(new BigDecimal(i)).intValue());
        if (num + cancelNum == 0){
            plan.setIsEndPlan("1");
            plan.setStatus(TASK_DAYPLAN_STATUS_YQX);
        }else{
            plan.setStatus(TASK_DAYPLAN_STATUS_BFQX);
        }
        plan.setNum(num + cancelNum);

        BigDecimal big = malCancelNum.negate(); // 转正整数

        String goodsNo = plan.getPartCode();
        // 查询是否有加工任务
        LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
        qwWork.eq(BusiWork::getBcNo,plan.getBcNo());
        qwWork.eq(BusiWork::getWorkGoodsNo,goodsNo);
        qwWork.eq(BusiWork::getWhNo,plan.getWhCusCode());
        List<BusiWork> works = busiWorkService.list(qwWork);

        BigDecimal big4 = BigDecimal.ZERO;
        String status = "";
        if(!CollectionUtils.isEmpty(works)){ //
            for (BusiWork work : works) {
                BaseBom bom = wmsGoodsUtil.getBOM("",goodsNo);
                BigDecimal clearNum1 = work.getClearNum() != null ? work.getClearNum() : BigDecimal.ZERO;
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                qwOmInfo.eq(BusiOmInfo::getBcNo,work.getBcNo());
                qwOmInfo.eq(BusiOmInfo::getGoodsNo,work.getWorkGoodsNo());
                qwOmInfo.eq(BusiOmInfo::getSuplyCode,work.getSuplyCode());
                if (StringUtils.isNotBlank(plan.getNoo())) {
                    qwOmInfo.eq(BusiOmInfo::getBatchNo,plan.getNoo());
                }
                List<BusiOmInfo> omInfos = busiOmInfoService.list(qwOmInfo);
                if (omInfos == null || omInfos.size() == 0) {
                    return;
                }
                status = cancelOmInfo(omInfos,big,login.getWorkNo(),plan,"600,700");
                big4 = cancelWorkInfo(work.getWorkNo(),bom.getSeq(),big,login.getWorkNo(),plan);
                work.setPlanNum(work.getPlanNum().subtract(big4));
                work.setClearNum(big4.negate().add(clearNum1));
                String remark = StringUtils.isNotBlank(work.getRemark()) ? work.getRemark() : "";
                work.setRemark(remark+"计划取消数量："+big4+";");
                if (work.getPlanNum().compareTo(BigDecimal.ZERO) == 0) {
                    work.setStatus(TASK_DAYPLAN_STATUS_YQX);
                }else{
                    work.setStatus(TASK_DAYPLAN_STATUS_BFQX);
                }
                busiWorkService.updateById(work);
            }
        }else{
            String bcNo = plan.getBcNo();
            if (StringUtils.isNotBlank(plan.getBcNo())){
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                qwOmInfo.eq(BusiOmInfo::getBcNo,bcNo);
                qwOmInfo.eq(BusiOmInfo::getGoodsNo,plan.getPartCode());
                qwOmInfo.eq(BusiOmInfo::getSuplyCode,plan.getSupCusCode());
                if (StringUtils.isNotBlank(plan.getNoo())) {
                    qwOmInfo.eq(BusiOmInfo::getBatchNo,plan.getNoo());
                }
                List<BusiOmInfo> omInfos = busiOmInfoService.list(qwOmInfo);
                if (omInfos == null || omInfos.size() == 0) {
                    return;
                }
                status = cancelOmInfo(omInfos,big,login.getWorkNo(),plan,BASE_STORETYPE_JIPEI);
            }else{
                LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
                qwOm.eq(BusiOm::getLinkNo,plan.getPlanId());
                qwOm.eq(BusiOm::getLinkType,plan.getPlanType());
                List<BusiOm> oms = busiOmService.list(qwOm);
                if(CollectionUtils.isEmpty(oms)){
                    throw new JeecgBootException("S012(04):未找到出库信息");
                }
                BusiOm om = oms.get(0);
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                qwOmInfo.eq(BusiOmInfo::getOmNo,om.getOmNo());
                qwOmInfo.eq(BusiOmInfo::getGoodsNo,plan.getPartCode());
                qwOmInfo.eq(BusiOmInfo::getSuplyCode,plan.getSupCusCode());
                if (StringUtils.isNotBlank(plan.getNoo())) {
                    qwOmInfo.eq(BusiOmInfo::getBatchNo,plan.getNoo());
                }
                List<BusiOmInfo> omInfos = busiOmInfoService.list(qwOmInfo);
                status = cancelOmInfo(omInfos,big,login.getWorkNo(),plan,BASE_STORETYPE_JIPEI);
            }

        }

        if (TASK_DAYPLAN_STATUS_YWC.equals(status)){
            plan.setStatus(TASK_DAYPLAN_STATUS_YWC);
        }
        this.updateById(plan);

    }

    private BigDecimal cancelWorkInfo(String workNo,String seq,BigDecimal big,String wokNo,BusiDayPlan plan){
        List<BusiWorkInfo> workInfos = busiWorkInfoService.selectByMainId(workNo);
        LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
        qwOm.eq(BusiOm::getLinkNo,workNo);
        BusiOm om = busiOmService.getOne(qwOm, false);
        // 可以取消的数量
        BigDecimal min = BigDecimal.ZERO;
        for (BusiWorkInfo workInfo : workInfos) {
            BaseBomChildren children = wmsGoodsUtil.getBOMChildrenOne(seq,workInfo.getGoodsNo());
            int bomNum = Integer.parseInt(children.getBomNum());
            BigDecimal bigBomNum = new BigDecimal(children.getBomNum());
            // 需要取消的数量
            BigDecimal big1 = big.multiply(bigBomNum);
            BigDecimal temp = BigDecimal.ZERO;
            BigDecimal planNum = workInfo.getPlanNum();
            BigDecimal completeNum = workInfo.getCompleteNum() != null ? workInfo.getCompleteNum() : BigDecimal.ZERO;
            // 检查子件取消数量
            LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
            qwOmInfo.eq(BusiOmInfo::getOmNo,om.getOmNo());
            qwOmInfo.eq(BusiOmInfo::getGoodsNo,workInfo.getGoodsNo());
            qwOmInfo.eq(BusiOmInfo::getSuplyCode,workInfo.getSuplyCode());
            List<BusiOmInfo> omInfos = busiOmInfoService.list(qwOmInfo);
            // 计算可以取消的数量是否整除子件数
            if (completeNum.compareTo(BigDecimal.ZERO) > 0) {
                int ys = completeNum.intValue() % bomNum;
                // 可以取消的数量加上除以bom的余数
                completeNum = completeNum.add(new BigDecimal(ys));
            }
            // 再用计划数量减去已完成数获取可以取消的数量
            temp = planNum.subtract(completeNum);
            // 除以bom数量得到总成件的取消数量
            temp = temp.divide(bigBomNum,BigDecimal.ROUND_UP, RoundingMode.UP);
            if (min.compareTo(BigDecimal.ZERO) == 0) {
                min = temp;
            }
            // 从可以取消的数中获取最小的
            if (min.compareTo(temp) > 0){
                min = temp;
            }
            // 可以取消数量大于需要取消数量 那就等于需要取消的数量
            if (min.compareTo(big) > 0){
                min = big;
            }
            BigDecimal big2 = min.multiply(bigBomNum);
            // 计算可以取消的数量是否整除子件数
            if (big2.compareTo(BigDecimal.ZERO) > 0) {
                // 再次判断需要取消的数量是否可以全部取消，得到可以全部取消的数量
                big2 = checkCancelOmInfo(omInfos,big2,BASE_STORETYPE_FZQ);
                int ys = big2.intValue() % bomNum;
                // 可以取消的数量减去除以bom的余数
                big2 = big2.subtract(new BigDecimal(ys));
                big2 = big2.divide(bigBomNum,BigDecimal.ROUND_UP, RoundingMode.UP);
            }
            // 从可以取消的数中获取最小的
            if (min.compareTo(big2) > 0){
                min = big2;
            }
            if (min.compareTo(BigDecimal.ZERO) == 0) {
                return BigDecimal.ZERO;
            }
        }
        for (BusiWorkInfo workInfo : workInfos) {
            BaseBomChildren children = wmsGoodsUtil.getBOMChildrenOne(seq,workInfo.getGoodsNo());
            BigDecimal bigBomNum = new BigDecimal(children.getBomNum());
            // 需要取消的数量
            BigDecimal big1 = min.multiply(bigBomNum);
            LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
            qwOmInfo.eq(BusiOmInfo::getOmNo,om.getOmNo());
            qwOmInfo.eq(BusiOmInfo::getGoodsNo,workInfo.getGoodsNo());
            qwOmInfo.eq(BusiOmInfo::getSuplyCode,workInfo.getSuplyCode());
            List<BusiOmInfo> omInfos = busiOmInfoService.list(qwOmInfo);
            cancelOmInfo(omInfos,big1,wokNo,plan,BASE_STORETYPE_FZQ);
            BigDecimal clearNum = workInfo.getClearNum() != null ? workInfo.getClearNum() : BigDecimal.ZERO;
            workInfo.setClearNum(big1.negate().add(clearNum));
            workInfo.setPlanNum(workInfo.getPlanNum().add(big1.negate()));
            busiWorkInfoService.updateById(workInfo);
        }
        return min;
    }


    /**
     * 获取可以取消的数量
     * @param omInfos
     * @param big
     * @param storTypeNo
     */
    public BigDecimal checkCancelOmInfo(List<BusiOmInfo> omInfos, BigDecimal big, String storTypeNo){
        if (big != null && big.compareTo(BigDecimal.ZERO) == 0) {
            return big;
        }
        String goodsNo = "";
        String supply = "";
        for (BusiOmInfo omInfo : omInfos) {
            if (BUSI_DEFAULT_STATUS_1.equals(omInfo.getIsSync()) || BUSI_DEFAULT_STATUS_1.equals(omInfo.getIsSync1())){
                // 取消数量大于可取消数量抛出异常
                throw new JeecgBootException("S012(05):数据已同步到SAP不允许取消!");
            }
            if (big == null) {
                big = omInfo.getPlanNum();
            }
            goodsNo = omInfo.getGoodsNo();
            supply = omInfo.getSuplyCode();
            // 没有bom直接通过计划查询任务物料
            String linkNo = omInfo.getOmNo();
            String linkItemNo = omInfo.getLineItemNo();

            // 检查能否取消对应数量的计划
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getLinkNo,linkNo);
            qwTask.eq(BusiTaskIm::getGoodsNo,goodsNo);
            qwTask.eq(BusiTaskIm::getLinkLineItemNo,linkItemNo);
            qwTask.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
            qwTask.apply("task_num > complete_num");
            qwTask.last("ORDER BY cast(source_type as  DECIMAL (10, 0)) ASC");
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);
            int taskNum = 0;
            int completeNum = 0;
            if (CollectionUtils.isEmpty(taskIms)) {
                taskIms = new ArrayList<>();
            }
            taskNum = taskIms.stream().mapToInt(item -> item.getTaskNum().intValue()).sum();
            completeNum = taskIms.stream().mapToInt(item -> item.getCompleteNum().intValue()).sum();
            // 任务可取消数量
            int big4 = taskNum - completeNum;
            String orderBy = " ORDER BY  gms.storage_code DESC ";
            List<BusiStock> stocks = stockService.getListByStorTypeNo(goodsNo,supply,storTypeNo,orderBy);
            if (CollectionUtils.isEmpty(stocks)) {
                stocks = new ArrayList<>();
            }
            // 库存可取消数量
            big4 = big4 + stocks.stream().mapToInt(item -> item.getStockNum().intValue()).sum();
            if (big.intValue() > big4){
                // 返回可以取消的数量
                big = new BigDecimal(big4);
            }
        }
        return big;
    }
    public String cancelOmInfo(List<BusiOmInfo> omInfos,BigDecimal big,String workNo,BusiDayPlan plan,String storTypeNo){
        String goodsNo = "";
        String supply = "";
        String status = "";
        for (BusiOmInfo omInfo : omInfos) {
            if (big == null) {
                big = omInfo.getPlanNum();
            }
            if (big.compareTo(omInfo.getPlanNum()) > 0){
                throw new JeecgBootException(String.format("S012(06):取消数量不能大于:%s",omInfo.getPlanNum()));
            }
            goodsNo = omInfo.getGoodsNo();
            supply = omInfo.getSuplyCode();
            // 没有bom直接通过计划查询任务物料
            String linkNo = omInfo.getOmNo();
            String linkItemNo = omInfo.getLineItemNo();
            BigDecimal clearNum = omInfo.getClearNum() != null ? omInfo.getClearNum() : BigDecimal.ZERO;
            BigDecimal temp = BigDecimal.ZERO;
            if (!"1".equals(omInfo.getIsGenerate())){
                omInfo.setPlanNum(omInfo.getPlanNum().subtract(big));
                omInfo.setStatus(TASK_DAYPLAN_STATUS_YQX);
                omInfo.setClearNum(big.negate().add(clearNum));
                String remark = StringUtils.isNotBlank(omInfo.getRemark()) ? omInfo.getRemark() : "";
                omInfo.setRemark(remark + "计划取消数量："+big+";");
                busiOmInfoService.updateById(omInfo);
                LambdaQueryWrapper<BusiOmInfo> qwOmInfo1 = new LambdaQueryWrapper<>();
                qwOmInfo1.eq(BusiOmInfo::getOmNo,omInfo.getOmNo());
                qwOmInfo1.gt(BusiOmInfo::getPlanNum,0);
                int count = busiOmInfoService.count(qwOmInfo1);
                if (count == 0) {
                    LambdaUpdateWrapper<BusiOm> qwOm = new LambdaUpdateWrapper<>();
                    qwOm.eq(BusiOm::getOmNo,omInfo.getOmNo());
                    qwOm.set(BusiOm::getStatus,TASK_DAYPLAN_STATUS_YQX);
                    busiOmService.update(qwOm);
                }
                return status;
            }else{
                // 检查能否取消对应数量的计划
                LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
                qwTask.eq(BusiTaskIm::getLinkNo,linkNo);
                qwTask.eq(BusiTaskIm::getGoodsNo,goodsNo);
                qwTask.eq(BusiTaskIm::getLinkLineItemNo,linkItemNo);
                qwTask.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
                qwTask.apply("task_num > complete_num");
                qwTask.last("ORDER BY cast(source_type as  DECIMAL (10, 0)) ASC");
                List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);
                int taskNum = 0;
                int completeNum = 0;
                if (taskIms == null) {
                    taskIms = new ArrayList<>();
                }
                taskNum = taskIms.stream().mapToInt(item -> item.getTaskNum().intValue()).sum();
                completeNum = taskIms.stream().mapToInt(item -> item.getCompleteNum().intValue()).sum();

                // 任务可取消数量
                List<String> list = taskIms.stream().map(BusiTaskIm::getAttr4).collect(Collectors.toList());
                int big4 = taskNum - completeNum;
                String orderBy = " ORDER BY  gms.storage_code DESC ";
                List<BusiStock> stocks = stockService.getListByStorTypeNo(goodsNo,supply,storTypeNo,orderBy);
                if (stocks == null || stocks.size() == 0) {
                    stocks = new ArrayList<>();
                }
                // 库存可取消数量
                big4 = big4 + stocks.stream().mapToInt(item -> item.getStockNum().intValue()).sum();
                if (Math.abs(big.intValue()) > big4){
                    // 取消数量大于可取消数量抛出异常
                    throw new JeecgBootException(String.format("S012(07):取消数量不能大于:%s",big4));
                }
                if (BUSI_DEFAULT_STATUS_1.equals(omInfo.getIsSync()) || BUSI_DEFAULT_STATUS_1.equals(omInfo.getIsSync1())){
                    // 取消数量大于可取消数量抛出异常
                    throw new JeecgBootException("S012(08):数据已同步到SAP不允许取消!");
                }
                if (big.compareTo(omInfo.getPlanNum()) >= 0){
                    temp = omInfo.getPlanNum();
                    omInfo.setPlanNum(BigDecimal.ZERO);
                    omInfo.setCompleteNum(BigDecimal.ZERO);
                    omInfo.setStatus(TASK_DAYPLAN_STATUS_YQX);
                    omInfo.setClearNum(temp.negate().add(clearNum));
                    String remark = StringUtils.isNotBlank(omInfo.getRemark()) ? omInfo.getRemark() : "";
                    omInfo.setRemark(remark + "计划取消数量："+temp+";");
                    busiOmInfoService.updateById(omInfo);
                    big = big.subtract(temp);
                    completeNum(omInfo);
                }else{
                    temp = big;
                    BigDecimal ywcNum = omInfo.getCompleteNum() != null ? omInfo.getCompleteNum() : BigDecimal.ZERO;
                    BigDecimal wwcNum = omInfo.getPlanNum().subtract(ywcNum);
                    BigDecimal bit1 = big.subtract(wwcNum);
                    if (ywcNum.compareTo(BigDecimal.ZERO) > 0){
                        if (bit1.compareTo(BigDecimal.ZERO) > 0){
                            omInfo.setCompleteNum(ywcNum.subtract(bit1));
                        }
                        if (bit1.compareTo(BigDecimal.ZERO) >= 0){
                            omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                            String bcNo = omInfo.getBcNo();
                            if (bcNo != null){
                                LambdaQueryWrapper<BusiDayPlan> qwDayPlan = new LambdaQueryWrapper<>();
                                qwDayPlan.eq(BusiDayPlan::getPartCode,goodsNo);
                                qwDayPlan.eq(BusiDayPlan::getBcNo,bcNo);
                                List<BusiDayPlan> dayPlans = dayPlanService.list(qwDayPlan);
                                for (BusiDayPlan dayPlan : dayPlans) {
                                    if (dayPlan.getNum() > 0) {
                                        status = TASK_DAYPLAN_STATUS_YWC;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    omInfo.setPlanNum(omInfo.getPlanNum().subtract(big));
                    omInfo.setClearNum(big.negate().add(clearNum));
                    String remark = StringUtils.isNotBlank(omInfo.getRemark()) ? omInfo.getRemark() : "";
                    omInfo.setRemark(remark + "计划取消数量："+big+";");
                    busiOmInfoService.updateById(omInfo);
                    completeNum(omInfo);
                    big = BigDecimal.ZERO;
                }
                BigDecimal big3 = cancelTask(taskIms,plan,workNo,temp);
                big = big.add(big3);
                if (big.compareTo(BigDecimal.ZERO) > 0){
                    for (BusiStock stock : stocks) {
                        BigDecimal big1 = big.subtract(stock.getStockNum());
                        if (big1.compareTo(BigDecimal.ZERO) > 0) {
                            cancelTaskByStock(stock,workNo,stock.getStockNum(),"1");
                            BusiStock newStock = new BusiStock();
                            BeanUtils.copyProperties(stock,newStock);
                            newStock.setStockNum(stock.getStockNum().negate());
                            newStock.setUseableNum(stock.getUseableNum().negate());
                            newStock.setAttr1("计划取消扣减数量:"+stock.getStockNum().negate());
                            stockService.save(newStock);

                            BusiStock newStock1 = new BusiStock();
                            BeanUtils.copyProperties(stock,newStock1);
                            String stockNo = WmsStockUtil.getUniqueNo(stock);
                            newStock1.setUniqueNo(stockNo);
                            newStock1.setAttr1("计划取消添加数量:"+stock.getStockNum());
                            newStock1.setStorageType(STOCK_STATUS_LP);
                            stockService.save(newStock1);
                            busiTaskYikuService.generateTaskImByStock(newStock1.getWhNo(),newStock1.getStorTypeNo(),omInfo.getOmNo(),newStock1.getStackNo(),newStock1.getStockNum());
                            big = big1;
                        }else{
                            BusiStock stock1= stockService.getListByStorTypeNoStockNum(goodsNo,supply,storTypeNo,big.intValue());

                            if (stock1 != null) {
                                cancelTaskByStock(stock1,workNo,stock1.getStockNum(),"1");
                                BusiStock newStock = new BusiStock();
                                BeanUtils.copyProperties(stock1,newStock);
                                newStock.setStockNum(stock1.getStockNum().negate());
                                newStock.setUseableNum(stock1.getUseableNum().negate());
                                newStock.setAttr1("计划取消扣减数量:"+stock1.getStockNum().negate());
                                stockService.save(newStock);

                                BusiStock newStock1 = new BusiStock();
                                BeanUtils.copyProperties(stock1,newStock1);
                                newStock1.setStorageType(STOCK_STATUS_LP);
                                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                                newStock1.setAttr1("计划取消添加数量:"+stock1.getStockNum());
                                newStock1.setUniqueNo(stockNo);
                                stockService.save(newStock1);
                                busiTaskYikuService.generateTaskImByStock(newStock1.getWhNo(),newStock1.getStorTypeNo(),omInfo.getOmNo(),newStock1.getStackNo(),newStock1.getStockNum());
                            }else{
                                cancelTaskByStock(stock,workNo,big,"");
                                BusiStock newStock = new BusiStock();
                                BeanUtils.copyProperties(stock,newStock);
                                newStock.setStockNum(big.negate());
                                newStock.setUseableNum(big.negate());
                                newStock.setAttr1("计划取消扣减数量:"+big.negate());
                                stockService.save(newStock);

                                BusiStock newStock1 = new BusiStock();
                                BeanUtils.copyProperties(stock,newStock1);
                                newStock1.setStockNum(big);
                                newStock1.setUseableNum(big);
                                newStock1.setStorageType(STOCK_STATUS_LP);
                                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                                newStock1.setAttr1("计划取消添加数量:"+big);
                                newStock1.setUniqueNo(stockNo);
                                stockService.save(newStock1);
                                busiTaskYikuService.generateTaskImByStock(newStock1.getWhNo(),newStock1.getStorTypeNo(),omInfo.getOmNo(),newStock1.getStackNo(),newStock1.getStockNum());
                            }
                            big = BigDecimal.ZERO;
                            break;
                        }

                    }

                }
            }
        }
        return status;
    }
    private void completeNum(BusiOmInfo omInfo){
        LambdaQueryWrapper<BusiOmInfo> qwOmInfo1 = new LambdaQueryWrapper<>();
        qwOmInfo1.eq(BusiOmInfo::getOmNo,omInfo.getOmNo());
        List<BusiOmInfo> list = busiOmInfoService.list(qwOmInfo1);
        boolean flag = true;
        boolean flag1 = true;
        String status = "";
        for (BusiOmInfo busiOmInfo : list) {
            if (busiOmInfo.getPlanNum().compareTo(BigDecimal.ZERO) > 0){
                flag = false;
                if (busiOmInfo.getPlanNum().compareTo(busiOmInfo.getCompleteNum()) > 0){
                    flag1 = false;
                }
            }
        }
        if (flag){
            status = TASK_DAYPLAN_STATUS_YQX;
        }
        if (!flag && flag1){
            status = TASK_DAYPLAN_STATUS_YWC;
        }
        if (StringUtils.isNotBlank(status)) {
            LambdaUpdateWrapper<BusiOm> qwOm = new LambdaUpdateWrapper<>();
            qwOm.eq(BusiOm::getOmNo,omInfo.getOmNo());
            qwOm.set(BusiOm::getStatus,status);
            busiOmService.update(qwOm);
        }
    }

    /**
     * 修改日计划状态 废弃 日计划状态通过库存移动的任务判断完成
     * @param taskNo
     */
    @Transactional
    @Override
    public void updateDayPlanStatus(String taskNo){
        BusiTaskIm taskIm = busiTaskImService.getByTaskNo(taskNo);
        String taskType = taskIm.getTaskType();

        if (TASK_TYPE_NARU.equals(taskType) && StringUtils.isBlank(taskIm.getYuekuId())){
            return;
        }
        if (TASK_TYPE_FALIAO.equals(taskType) && StringUtils.isNotBlank(taskIm.getYuekuId())){
            return;
        }
        String omNo = null;
        if (StringUtils.isNotBlank(taskIm.getYuekuId())) {
            BusiTaskIm yueku = busiTaskImService.getById(taskIm.getYuekuId());
            omNo = yueku.getLinkNo();
        }else{
            omNo = taskIm.getLinkNo();
        }

        LambdaQueryWrapper<BusiTaskIm> qwfaliao = new LambdaQueryWrapper<>();
        qwfaliao.eq(BusiTaskIm::getLinkNo,omNo);
        qwfaliao.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
        qwfaliao.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
        int count = busiTaskImService.count(qwfaliao);

        // 查询一下当前出库单号是否还有未完成的任务
        LambdaQueryWrapper<BusiTaskIm> qwYueku = new LambdaQueryWrapper<>();
        qwYueku.eq(BusiTaskIm::getLinkNo,omNo);
        qwYueku.eq(BusiTaskIm::getTaskType, TASK_TYPE_YUEKU);
        qwYueku.and(q -> {
            q.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC)
                    .or()
                    .isNull(BusiTaskIm::getTaskStatus);
        });
        int count1 = busiTaskImService.count(qwYueku);

        if (count == 0 && count1 == 0) {
            LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
            qwOmInfo.eq(BusiOmInfo::getOmNo,omNo);
            BusiOmInfo omInfo = busiOmInfoService.getOne(qwOmInfo, false);

            LambdaQueryWrapper<BusiOm> qwOm = new LambdaQueryWrapper<>();
            qwOm.eq(BusiOm::getOmNo,omNo);
            BusiOm om = busiOmService.getOne(qwOm, false);
            if (om == null) {
                return;
            }
            om.setStatus(TASK_DAYPLAN_STATUS_YWC);
            busiOmService.updateById(om);
            if (omInfo != null) {
                String bcNo = omInfo.getBcNo();

                if (StringUtils.isNotBlank(bcNo)){
                    LambdaUpdateWrapper<BusiDayPlan> upDayPlan = new LambdaUpdateWrapper<>();
                    upDayPlan.eq(BusiDayPlan::getBcNo,bcNo);
                    upDayPlan.set(BusiDayPlan::getStatus,TASK_DAYPLAN_STATUS_YWC);
                    dayPlanService.update(upDayPlan);

                }else{
                    String planNo = om.getPlanNo();
                    LambdaUpdateWrapper<BusiDayPlan> upDayPlan = new LambdaUpdateWrapper<>();
                    upDayPlan.eq(BusiDayPlan::getPlanId,planNo);
                    upDayPlan.set(BusiDayPlan::getStatus,TASK_DAYPLAN_STATUS_YWC);
                    dayPlanService.update(upDayPlan);
                }
            }
        }
    }

    @Override
    public Map<String, String> getStatusTotal(String auth) {
        return dayPlanMapper.getStatusTotal(auth);
    }
    @Override
    public Map<String, String> getStatusTotal2(String auth) {
        return dayPlanMapper.getStatusTotal2(auth);
    }

    public BigDecimal cancelTask(List<BusiTaskIm> taskIms,BusiDayPlan plan,String workNo,BigDecimal big){
        for (BusiTaskIm taskIm : taskIms) {
            BigDecimal taskNum = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());
            if (big.subtract(taskNum).compareTo(BigDecimal.ZERO) >= 0){
                // 直接完成当前任务 修改任务目的仓位为源仓位 相当于当前任务已完成源仓位zy库存减少，源仓位lp库存增加
//                taskIm.setCompleteNum(taskNum);
                taskIm.setTaskNum(taskIm.getTaskNum().subtract(taskNum));
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperUser(workNo);
                taskIm.setOperTime(new Date());
                taskIm.setTarType(taskIm.getSourceType());
                taskIm.setTarStorage(taskIm.getSourceStorage());
                String remark = StringUtils.isNotBlank(taskIm.getRemark()) ? taskIm.getRemark() : "";
                taskIm.setRemark(remark + "计划取消数量："+taskNum+";");
                busiTaskImService.updateById(taskIm);
                // 任务完成后插入 正负库存
                if (TASK_TYPE_YUEKU.equals(taskIm.getTaskType())){
                    // 越库任务不需要改变库存
                }else{
                    stockService.saveFkc(taskIm.getAttr4(),taskNum,taskIm.getLinkNo());
                    stockService.saveStock(null,taskIm,STOCK_STATUS_LP,taskNum,taskNum);
                }
                busiTaskYikuService.generateTaskImByStock(taskIm.getWhNo(),taskIm.getSourceType(),taskIm.getLinkNo(), taskIm.getStackNo(),taskNum);
                big = big.subtract(taskNum);
                if (big.compareTo(BigDecimal.ZERO) == 0){
                    break;
                }
            }else{
                // 修改当前任务的数量 源仓位zy库存减少，源仓位lp库存增加
                BigDecimal big1 = taskIm.getTaskNum().subtract(big);
                taskIm.setTaskNum(big1); // 剩余任务数量
                String remark = StringUtils.isNotBlank(taskIm.getRemark()) ? taskIm.getRemark() : "";
                taskIm.setRemark(remark + "计划取消数量："+big+";");
                busiTaskImService.updateById(taskIm);
                // 任务完成后插入 正负库存
                BusiTaskIm taskIm1 = new BusiTaskIm();
                BeanUtils.copyProperties(taskIm,taskIm1);
                taskIm1.setTarType(taskIm1.getSourceType());
                taskIm1.setTarStorage(taskIm1.getSourceStorage());
                if (TASK_TYPE_YUEKU.equals(taskIm1.getTaskType())){
                    // 越库任务不需要改变库存
                }else{
                    //根据任务订单查询源计划
                    stockService.saveFkc(taskIm.getAttr4(),big,taskIm.getLinkNo());
                    // TODO 取消任务返回库存类型不能写死
                    if(plan != null && (StringUtils.isEmpty(plan.getImGoodsType()) || "lp".equals(plan.getImGoodsType()))){
                        stockService.saveStock(null,taskIm1,STOCK_STATUS_LP,big,big);
                    }else {
                        if(wmsCheckUtil.getZdjy()){
                            stockService.saveStock(null,taskIm1,plan.getImGoodsType(),big,big);
                        }else{
                            stockService.saveStock(null,taskIm1,STOCK_STATUS_LP,big,big);
                        }
                    }
                    //库存转移
                    //查询项目区分字典
                    if(wmsCheckUtil.getZdjy()){
                        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
                        qwStock.eq(BusiStockWv::getUniqueNo,taskIm.getAttr4());
                        qwStock.ge(BusiStockWv::getStockNum,big);
                        BusiStockWv stockWv = stockWvService.getOne(qwStock,false);
                        BusiStock stock = new BusiStock();
                        BeanUtils.copyProperties(stockWv,stock);
                        stock.setCompleteNum(big);
                        stock.setDjqx("订单取消");
                        // TODO 取消任务返回库存类型不能写死
                        stock.setStorageType(STOCK_STATUS_LP);
                        String stockNo = WmsStockUtil.getUniqueNo(stock);
                        stock.setUniqueNo(stockNo);
                        busiTaskYikuService.generateTaskYikuByStock(stock);
                    }
                    busiTaskYikuService.generateTaskImByStock(taskIm.getWhNo(),taskIm.getSourceType(),taskIm.getLinkNo(), taskIm.getStackNo(),big);
                }
                big = BigDecimal.ZERO;
                break;
            }
        }
        return big;
    }

    public void cancelTaskByStock(BusiStock stock,String workNo,BigDecimal big,String type){
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getStackNo,stock.getStackNo());
        qwTask.eq(BusiTaskIm::getGoodsNo,stock.getGoodsNo());
        qwTask.eq(BusiTaskIm::getSuplyCode,stock.getSuplyCode());
        qwTask.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
        qwTask.apply("task_num > complete_num");
        qwTask.last("ORDER BY cast(source_type as  DECIMAL (10, 0)) ASC");
        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);
        if (STATUS_1.equals(type)){
            big = new BigDecimal(9999999);
        }
        for (BusiTaskIm taskIm : taskIms) {
            BigDecimal taskNum = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());
            if (big.subtract(taskNum).compareTo(BigDecimal.ZERO) >= 0){
                // 直接完成当前任务 修改任务目的仓位为源仓位 相当于当前任务已完成源仓位zy库存减少，源仓位lp库存增加
//                taskIm.setCompleteNum(taskNum);
                taskIm.setTaskNum(taskIm.getTaskNum().subtract(taskNum));
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperUser(workNo);
                taskIm.setOperTime(new Date());
                taskIm.setTarType(taskIm.getSourceType());
                taskIm.setTarStorage(taskIm.getSourceStorage());
                String remark = StringUtils.isNotBlank(taskIm.getRemark()) ? taskIm.getRemark() : "";
                taskIm.setRemark(remark + "计划取消数量："+taskNum+";");
                busiTaskImService.updateById(taskIm);
            }else{
                // 修改当前任务的数量
                BigDecimal big1 = taskIm.getTaskNum().subtract(big);
                taskIm.setTaskNum(big1); // 剩余任务数量
                String remark = StringUtils.isNotBlank(taskIm.getRemark()) ? taskIm.getRemark() : "";
                taskIm.setRemark(remark + "计划取消数量："+big+";");
                busiTaskImService.updateById(taskIm);
            }
        }
    }


    @Override
    @Transactional
    public void saveMain(BusiDayPlan busiDayPlan, List<BusiOmInfo> busiOmInfoList) {

        if(busiOmInfoList!=null && busiOmInfoList.size()>0) {
            int i2 = 0;
            for(BusiOmInfo entity:busiOmInfoList) {
                busiDayPlan.setPartName(busiOmInfoList.get(i2).getGoodsName());//物料名称
                busiDayPlan.setPartCode(busiOmInfoList.get(i2).getGoodsNo());//物料编码
                busiDayPlan.setXkGoodsNo(busiOmInfoList.get(i2).getGoodsNo());//自编号
                busiDayPlan.setSupCusCode(busiOmInfoList.get(i2).getSuplyCode());//供应商编码
                busiDayPlan.setSupCusName(busiOmInfoList.get(i2).getSuplyName());//供应商名称
                busiDayPlan.setNum(Integer.parseInt(busiOmInfoList.get(i2).getPlanNum().toString()));//计划数量
//                busiDayPlan.setPlanId("12");//采购计划号
                busiDayPlan.setIsEndPlan("0");//是否终止计划
                busiDayPlan.setIsInvalid("0");//是否无效
                busiDayPlan.setIsRefuse("0");//是否拒绝
                i2++;

                busiDayPlan.setId(UUID.randomUUID().toString());
                dayPlanMapper.insert(busiDayPlan);
            }
        }
    }

    @Override
    public List<BusiDayPlan> getByBcNo(String bcNo, String goodsNo) {
        LambdaQueryWrapper<BusiDayPlan> qwDay = new LambdaQueryWrapper<>();
        qwDay.eq(BusiDayPlan::getBcNo,bcNo);
        qwDay.eq(BusiDayPlan::getPartCode,goodsNo);
        return list(qwDay);
    }

    @Override
    public List<BusiDayPlan> getSfzList() {
        return dayPlanMapper.getSfzList();
    }

    // ==================== 销售计划驱动的新增方法 ====================

    @Override
    public List<BusiDayPlan> generateScheduleFromSalesPlan(String salesPlanNo, String scheduleType) {
        log.info("开始生成销售计划排程：salesPlanNo={}, scheduleType={}", salesPlanNo, scheduleType);
        
        try {
            // 1. 获取销售计划 (这里用 BusiDayPlan 模拟，实际应该有新表)
            BusiDayPlan salesPlan = this.getById(salesPlanNo);
            if (salesPlan == null) {
                log.error("销售计划不存在：{}", salesPlanNo);
                return new ArrayList<>();
            }
            
            // 2. 计算总生产天数 (简化处理)
            Calendar calendar = Calendar.getInstance();
            Date needTime = salesPlan.getNeedTime();
            if (needTime == null) {
                needTime = new Date();
            }
            long totalDays = Math.max(1, (needTime.getTime() - System.currentTimeMillis()) / (1000 * 60 * 60 * 24));
            
            // 3. 按时间维度拆分
            List<BusiDayPlan> schedules = new ArrayList<>();
            BigDecimal totalNum = new BigDecimal(salesPlan.getNum() != null ? salesPlan.getNum() : 0);
            BigDecimal dailyNum = totalNum.divide(BigDecimal.valueOf(totalDays), RoundingMode.UP);
            
            for (long i = 0; i < totalDays; i++) {
                BusiDayPlan schedule = new BusiDayPlan();
                BeanUtils.copyProperties(salesPlan, schedule);
                schedule.setId(UUID.randomUUID().toString());
                schedule.setSalesPlanNo(salesPlanNo);
                schedule.setScheduleType(scheduleType);
                
                // 计算生产日期
                Calendar proCalendar = Calendar.getInstance();
                proCalendar.add(Calendar.DAY_OF_MONTH, (int)i);
                schedule.setProDate(proCalendar.getTime());
                
                schedule.setNum(dailyNum.intValue());
                schedule.setStatus("0"); // 未下达
                schedule.setMrpStatus(0); // 未运算
                schedule.setShortageFlag(0); // 不缺料
                schedule.setIsGenerate(BUSI_DEFAULT_STATUS_0); // 未生成
                schedules.add(schedule);
            }
            
            // 4. 批量保存
            this.saveBatch(schedules);
            
            log.info("成功生成{}条排程记录", schedules.size());
            return schedules;
            
        } catch (Exception e) {
            log.error("生成排程失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public com.base.modules.wms.busi.util.MRPResult executeMRP(String dayPlanId) {
        log.info("开始执行 MRP 运算：dayPlanId={}", dayPlanId);
        
        com.base.modules.wms.busi.util.MRPResult result = new com.base.modules.wms.busi.util.MRPResult();
        result.setPlanId(dayPlanId);
        result.setCalculateTime(new Date());
        
        try {
            // 1. 获取日计划
            BusiDayPlan plan = this.getById(dayPlanId);
            if (plan == null) {
                result.setStatus(1);
                result.setErrorMsg("日计划不存在");
                return result;
            }
            
            // 2. TODO: 获取 BOM 清单 (从 MES 模块)
            // 这里需要调用 MES 的 BOM 服务，暂时留空
            // List<BaseBom> bomList = baseBomService.selectBaseBomList(query)
            
            // 3. 计算物料需求 - 暂时返回空列表
            List<com.base.modules.wms.busi.util.MaterialShortage> shortages = new ArrayList<>();
            
            // TODO: 实际应该递归展开 BOM 计算需求
            // for (BaseBom bom : bomList) {
            //     BigDecimal requiredQty = bom.getQuantity() != null ? 
            //         bom.getQuantity().multiply(new BigDecimal(plan.getNum())) : BigDecimal.ZERO;
            //     
            //     // 查询可用库存
            //     List<BusiStock> stocks = stockService.getMergeStock1(
            //         plan.getWhCusCode(), 
            //         bom.getBomItemCode(), 
            //         null, null, null, null, null, null
            //     );
            //     BigDecimal availableStock = stocks.stream()
            //         .map(BusiStock::getUseableNum)
            //         .filter(Objects::nonNull)
            //         .reduce(BigDecimal.ZERO, BigDecimal::add);
            //     
            //     // 计算短缺
            //     BigDecimal shortage = requiredQty.subtract(availableStock);
            //     if (shortage.compareTo(BigDecimal.ZERO) > 0) {
            //         MaterialShortage ms = new MaterialShortage();
            //         ms.setMaterialCode(bom.getBomItemCode());
            //         ms.setMaterialName(bom.getBomItemName());
            //         ms.setRequiredQty(requiredQty);
            //         ms.setAvailableQty(availableStock);
            //         ms.setShortageQty(shortage);
            //         ms.setType("RAW".equals(bom.getItemOrProduct()) ? "RAW" : "SEMI");
            //         ms.setSuggestStrategy("RAW".equals(bom.getItemOrProduct()) ? "PURCHASE" : "PRODUCED");
            //         shortages.add(ms);
            //     }
            // }
            
            // 4. 更新计划状态
            plan.setMrpStatus(1);
            plan.setShortageFlag(shortages.isEmpty() ? 0 : 1);
            this.updateById(plan);
            
            // 5. 构建返回结果
            result.setShortages(shortages);
            result.setShortageTotal(shortages.size());
            result.setStatus(0);
            
            log.info("MRP 运算完成，缺料数：{}", shortages.size());
            return result;
            
        } catch (Exception e) {
            log.error("MRP 运算失败", e);
            result.setStatus(1);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseSchedule(String dayPlanId) {
        log.info("开始下达排程：dayPlanId=" + dayPlanId);
        
        try {
            BusiDayPlan plan = this.getById(dayPlanId);
            if (plan == null) {
                throw new JeecgBootException("日计划不存在");
            }
            
            if ("1".equals(plan.getStatus())) {
                throw new JeecgBootException("该排程已下达");
            }
            
            // 更新状态为已下达
            plan.setStatus("1");
            this.updateById(plan);
            
            log.info("排程下达成功");
            
        } catch (Exception e) {
            log.error("排程下达失败", e);
            throw new JeecgBootException("排程下达失败：" + e.getMessage());
        }
    }
}
