package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstant2022;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.async.WmsPdaAsyncUtil;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.WmsPdaMapper;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstantMSG.BUSI_POST_CHECK_GOODS;
import static com.base.common.constant.CommonConstantMSG.BUSI_POST_CHECK_YUEKU;

@Service
@Slf4j
public class WmsPdaServiceImpl implements IWmsPdaService {

    @Autowired
    private WmsPdaMapper wmsPdaMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private IBasePdaTaskConfService basePdaTaskConfService;
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBasePdaTaskConfSonService basePdaTaskConfSonService;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private IBusiResourcePlanService resourcePlanService;
    @Autowired
    private IBusiCheckLogService checkLogService;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiCheckLogService busiCheckLogService;
    @Autowired
    private IBaseBinService binService;

    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private IBusiUnnormalService unnormalService;

    @Autowired
    private IBaseYukuConfService yukuConfService;
    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    @Autowired
    private IBusiTaskShengjuService taskShangjuService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;

    @Autowired
    private IBusiShouhuoConfirmService shouhuoConfirmService;

    @Autowired
    private IOtLyTaskService otLyTaskService;
    @Autowired
    private WmsPdaAsyncUtil pdaAsyncUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsStockUtil wmsStockUtil;
    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private WmsCheckUtil wmsCheckUtil;
    @Autowired
    private IBusiImBoxService busiImBoxService;


    @Autowired
    IBusiDayPlanService busiDayPlanService;
    @Autowired
    RedissonClient redissonClient;

    //Add jiangsong
    @Autowired
    private IBaseBinService baseBinService;

    @Override
    public Object queryListType01(Page<ApiResultEntity> page, HashMap<String, String> querymap, String listType, int pageSize) {

        WmsUtil.checkParam(querymap); // 参数规则判断

        if (StringUtils.isBlank(listType)) {
            String userNo = querymap.get("query01");
            listType = baseUserConfService.getOne(Wrappers.<BaseUserConf>lambdaQuery()
                    .eq(BaseUserConf::getUserNo, userNo)
                    .orderByAsc(BaseUserConf::getConfNo), false).getConfItem();
        }
        Object obj = redisUtil.get(CommonConstant.PREFIX_TASK_CONF + listType);
        if (obj instanceof BasePdaTaskConf) {

            BasePdaTaskConf basePdaTaskConf = (BasePdaTaskConf) obj;

            String querySql = WmsUtil.replaceParam(querymap, basePdaTaskConf);

            String isPage = basePdaTaskConf.getQuery10();
            String field = basePdaTaskConf.getQuery08();
            String seq = basePdaTaskConf.getQuery09();

            querySql = querySql.replaceAll("\\n", " ");

            querySql = querySql.replaceAll("\\t", " ");
            if (CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER) ||
                    CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
            ) {
                if ("1".equals(isPage)) {
                    List<ApiResultEntity> list = wmsPdaMapper.queryListType02(querySql);
                    page.setTotal(list.size());
                    // 手工分页
                    // 计算需要跳过的条数
                    long current = page.getCurrent();
                    long size = page.getSize();
                    long pageNo = (current - 1) * size;
                    String pageSql = " offset " + pageNo + " rows fetch next " + size + " rows only";
                    querySql += pageSql;
                }
                List<ApiResultEntity> list = wmsPdaMapper.queryListType02(querySql);
                try {
                    list = WmsUtil.orderBySlg(list, field, seq);
                } catch (Exception e) {
                    log.info("排序方法执行错误");
                    e.printStackTrace();
                }
                page.setRecords(list);
//            page.setTotal(list.size()%pageSize==0?list.size()/pageSize:list.size()/pageSize+1);
                return page;
            } else if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                Page<ApiResultEntity> apiResultEntityPage = wmsPdaMapper.queryListType02(page, querySql);
                return apiResultEntityPage;
            }
        }
        return page;
    }


    @Override
    public Map<String, Object> queryCensusType01(HashMap<String, String> querymap) throws Exception {

        String userNo = querymap.get("query01");
        String listType = querymap.get("query02");

        Map<String, Object> resultMap = new HashMap<>();

        Map<String, ApiResultEntity> resultEntityMap = new HashMap<>();
        Object objwwc = redisUtil.get(CommonConstant.PREFIX_TASK_CONF + listType + "_wwc");
        Object objywc = redisUtil.get(CommonConstant.PREFIX_TASK_CONF + listType + "_ywc");
        resultEntityMap.put(TASK_STATUS_WWC, censusType02(objwwc, querymap));
        resultEntityMap.put(TASK_STATUS_YWC, censusType02(objywc, querymap));

        resultMap.put("taskCount", resultEntityMap);

        return resultMap;
    }


    @Override
    public Object getImType(String taskNo, String queryType) {
        BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
        if (taskIm == null) {
            return "";
        }

        String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
        if (StringUtils.isBlank(taskTypeCheck)) {
            taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
        }

        boolean flag = true;

        String materialCode = taskIm.getMaterialCode();
        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
        String property = goods.getGoodsProperty();


        if (CommonConstant.GET_IM_TYPE.equals(queryType)) {
            BigDecimal completeNum = taskIm.getCompleteNum();

            LambdaQueryWrapper<BusiImInfo> qw3 = new LambdaQueryWrapper<>();
            qw3.eq(BusiImInfo::getImNo, taskIm.getLinkNo());
            qw3.eq(BusiImInfo::getLineItemNo, taskIm.getLinkLineItemNo());
            BusiImInfo imInfo = imInfoService.getOne(qw3);

            if (imInfo != null) {
                // 如果没有越库任务则查询当前任务是否需要检验
                String mianjianType = imInfo.getMianjianType();
                if (!CommonConstant.GOODS_JIANYAN_TYPE_MIANJIAN.equals(mianjianType)) {
                    BigDecimal songjianNum = imInfo.getSongjianNum() != null ? imInfo.getSongjianNum() : BigDecimal.ZERO;
                    BigDecimal songjianBl = imInfo.getSongjianBl() != null ? imInfo.getSongjianBl() : BigDecimal.ZERO;
                    songjianNum = songjianNum.compareTo(BigDecimal.ZERO) > 0 ? songjianNum : songjianBl.divide(new BigDecimal(100), BigDecimal.ROUND_CEILING, RoundingMode.UP).multiply(taskIm.getTaskNum()).setScale(BigDecimal.ROUND_UP, RoundingMode.UP);
                    songjianNum = songjianNum.subtract(completeNum);

                    if (songjianNum.compareTo(BigDecimal.ZERO) > 0) {
                        if (imInfo.getIsSongjian() == 1) {
                            return CommonConstant.RETURN_MESSAGE_SONGJIAN;
                        }
                        return CommonConstant.RETURN_MESSAGE_BAOJIAN;
                    }
                }
            }

            BusiTaskIm taskYueku = taskImService.getYuekuByGoodsNo(taskNo);

            if ("no".equals(taskTypeCheck) && taskYueku != null) {
                flag = Integer.parseInt(taskYueku.getPriority()) > 0 && !BASE_GOODS_PROPERTY_TYPE.equals(property) && !BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(property) && !PLAN_TYPE_SPSCK.equals(taskYueku.getLinkType());
            }

            if (taskYueku != null && flag) {
                return CommonConstant.RETURN_MESSAGE_YUEKU;
            }
        } else if (CommonConstant.GET_IM_NUM.equals(queryType)) {
            String imNum = "";
            Map<String, String> map = new HashMap<>();
            BigDecimal taskNum = taskIm.getTaskNum();
            taskNo = taskIm.getTaskNo();

            // 通过物料件号，目标存储类型去找盛具可装数量
            BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), taskIm.getTarType());
            BigDecimal transportNum1 = new BigDecimal(transportStor.getTransportNum1());

            String linkLineItemNo = taskIm.getLinkLineItemNo();
            LambdaQueryWrapper<BusiImInfo> qw3 = new LambdaQueryWrapper<>();
            qw3.eq(BusiImInfo::getImNo, taskIm.getLinkNo());
            qw3.eq(BusiImInfo::getLineItemNo, linkLineItemNo);
            BusiImInfo imInfo = imInfoService.getOne(qw3);

            BigDecimal boxNum = imInfo.getBoxNum() != null ? imInfo.getBoxNum() : BigDecimal.ZERO;

            if (boxNum.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal divide = transportNum1.divide(boxNum, BigDecimal.ROUND_UP, RoundingMode.UP);
                transportNum1 = divide.multiply(boxNum);
            }

            // 通过任务编号查询历史任务获取已收数量
            QueryWrapper<BusiTaskImHis> qw4 = new QueryWrapper<>();
            qw4.select("sum(complete_num) complete_num");
            qw4.eq("task_no", taskNo);
            BusiTaskImHis taskImHis = taskImHisService.getOne(qw4);
            BigDecimal completeNum = taskImHis != null ? taskImHis.getCompleteNum() : BigDecimal.ZERO;

            BusiTaskIm taskYueku = taskImService.getYuekuByGoodsNo(taskNo);

            if ("no".equals(taskTypeCheck) && taskYueku != null) {
                flag = Integer.parseInt(taskYueku.getPriority()) > 0 && !BASE_GOODS_PROPERTY_TYPE.equals(property) && !BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(property) && !PLAN_TYPE_SPSCK.equals(taskYueku.getLinkType());
            }

            // 如果没有越库任务则查询当前任务是否需要检验
            String mianjianType = imInfo.getMianjianType();
            BigDecimal songjianNum = imInfo.getSongjianNum() != null ? imInfo.getSongjianNum() : BigDecimal.ZERO;
            BigDecimal songjianBl = imInfo.getSongjianBl() != null ? imInfo.getSongjianBl() : BigDecimal.ZERO;
            int isSongjian = imInfo.getIsSongjian();

            songjianNum = songjianNum.compareTo(BigDecimal.ZERO) > 0 ? songjianNum : songjianBl.divide(new BigDecimal(100), BigDecimal.ROUND_CEILING, RoundingMode.UP).multiply(taskIm.getTaskNum()).setScale(BigDecimal.ROUND_UP, RoundingMode.UP);

            songjianNum = songjianNum.subtract(completeNum);

            if ("choujian".equals(mianjianType) && songjianNum.compareTo(BigDecimal.ZERO) > 0 && 1 == isSongjian) {
                // 只有抽检才计算这里的数量
//            if (boxNum.compareTo(BigDecimal.ZERO) > 0){
//                BigDecimal divide = songjianNum.divide(boxNum, BigDecimal.ROUND_UP, BigDecimal.ROUND_UP);
//                songjianNum = divide.multiply(boxNum);
//            }
                //
                BigDecimal song = (songjianNum.subtract(transportNum1).compareTo(BigDecimal.ZERO) > 0 ? transportNum1 : songjianNum);

                if (taskYueku != null && flag) {
                    BigDecimal yuekuTaskNum = taskYueku.getTaskNum().subtract(taskYueku.getCompleteNum());
                    if (yuekuTaskNum.compareTo(song) > 0) {
                        imNum = song.intValue() + "";
                    } else {
                        imNum = yuekuTaskNum.intValue() + "";
                    }
                    map.put("imNum", imNum);
                    map.put("yuekuId", taskYueku.getId());
                    return map;
                } else {
                    map.put("imNum", song.intValue() + "");
                    return map;
                }
            }

            taskNum = taskNum.subtract(completeNum);
            // 拿到紧急程度最大的越库任务就是本次的收货数量
            if (taskYueku != null && flag) {
                BigDecimal yuekuTaskNum = taskYueku.getTaskNum().subtract(taskYueku.getCompleteNum());
                if (yuekuTaskNum.compareTo(transportNum1) >= 0 && taskNum.compareTo(transportNum1) >= 0) {
                    imNum = transportNum1.intValue() + "";
                } else {
                    if (taskNum.subtract(yuekuTaskNum).compareTo(BigDecimal.ZERO) > 0) {
                        imNum = yuekuTaskNum.intValue() + "";
                    } else {
                        imNum = taskNum.intValue() + "";
                    }
                }

                map.put("imNum", imNum);
                map.put("yuekuId", taskYueku.getId());
                return map;
            }


            if (taskNum.subtract(transportNum1).compareTo(BigDecimal.ZERO) > 0) {
                imNum = transportNum1.intValue() + "";
            } else {
                imNum = taskNum.intValue() + "";
            }
            map.put("imNum", imNum);
            return map;
        } else if (CommonConstant.GET_STACK_IMG_PATH.equals(queryType)) {
            // 通过物料件号，目标存储类型去找盛具可装数量

            BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), taskIm.getTarType());
            return transportStor.getGoodsFileId();
        }

        return "";
    }


    /**
     * PDA根据托盘码查询任务信息
     *
     * @param linkNo
     * @param stackNo
     * @return
     */
    @Override
    public Result<?> getTaskImByStackNo(String linkNo, String stackNo, String taskType) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userNo = loginUser.getWorkNo();
        BaseContainerType con = wmsContainerUtil.getByStackNo(stackNo);
        if (con == null) {
            return Result.error("S018(01):盛具不存在于系统数据库内，请联系系统管理员进行添加");
        }
        String containerNo = con.getContainerNo();

        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getLinkNo, linkNo);
        qwTask.eq(BusiTaskIm::getTaskType, taskType);
        qwTask.eq(BusiTaskIm::getOperUser, userNo);
        qwTask.eq(BusiTaskIm::getStackNo, containerNo);
        qwTask.gt(BusiTaskIm::getCompleteNum, 0);
        qwTask.in(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC, TASK_STATUS_DSX);
        List<BusiTaskIm> list = taskImService.list(qwTask);

        if (list == null || list.size() == 0) {
            return Result.error("S018(02):扫描的托盘不存在于系统，请联系管理人员确认");
        }

        return Result.OK(con.getContainerNo());
    }

    @Override
    public Object checkByStackNo(String stackNo) {
        BaseContainerType con = wmsContainerUtil.getByStackNo(stackNo);
        if (con == null && !wmsCheckUtil.getProdLw()) {
            throw new JeecgBootException("S018(03):未找到此盛具");
        }
        return "";
    }

    @Override
    public Integer getFbNumByTaskNo(String taskNo, String stackNo) {
        int fbNum = 0;
        LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiTaskIm::getTaskNo, taskNo);
        BusiTaskIm taskIm = taskImService.getOne(qw);

        BigDecimal taskNum = taskIm.getTaskNum();
        taskNo = taskIm.getTaskNo();

        // 通过物料件号，目标存储类型去找盛具可装数量
        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), BASE_STORETYPE_JIPEI);
        BigDecimal transportNum1 = new BigDecimal(transportStor.getTransportNum1());

        if (StringUtils.isNotBlank(stackNo)) {
            BigDecimal stackNum = stockService.getSumStockNumByStackNo(null, STOCK_STATUS_ZY, stackNo);
            if (stackNum != null && stackNum.compareTo(BigDecimal.ZERO) > 0) {
                transportNum1 = transportNum1.subtract(stackNum);
            }
        }

        // 通过任务编号查询历史任务获取已收数量
        QueryWrapper<BusiTaskImHis> qw4 = new QueryWrapper<>();
        qw4.select("sum(complete_num) complete_num");
        qw4.eq("task_no", taskNo);
        BusiTaskImHis taskImHis = taskImHisService.getOne(qw4);
        BigDecimal completeNum = taskImHis != null ? taskImHis.getCompleteNum() : BigDecimal.ZERO;

        taskNum = taskNum.subtract(completeNum);
        if (taskNum.subtract(transportNum1).compareTo(BigDecimal.ZERO) > 0) {
            fbNum = transportNum1.intValue();
        } else {
            fbNum = taskNum.intValue();
        }
        return fbNum;
    }

    @Override
    public Object getStackImg(String taskNo) {
        // 通过收货单号，物料件号，任务类型，操作用户 找到当前任务
        LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
        qw.eq(BusiTaskIm::getTaskNo, taskNo);
        BusiTaskIm taskIm = taskImService.getOne(qw);

        // 通过物料件号，目标存储类型去找盛具可装数量

        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), taskIm.getTarType());
        return transportStor.getGoodsFileId();
    }

    @Override
    public Result<?> checkByTarbinNo(String binNo, String taskNo) {
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        if (bin == null) {
            return Result.error("仓位不存在！");
        }
        if (BASE_STORETYPE_XIANBIAN.equals(bin.getGoodsStorTypeNo())) {
            binNo = StringUtil.replaceLR(bin.getBinNo());
        } else {
            binNo = bin.getBinNo();
        }
        BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
        Assert.notNull(taskIm, "扫描的托盘不存在于系统，请联系管理人员确认");
        // 通过物料件号，目标存储类型去找盛具可装数量
        int jyNum = taskImService.getJianyanByStackNo(taskIm.getStackNo());
        if (jyNum > 0) {
            if (!bin.getGoodsStorTypeNo().equals(taskIm.getTarType())) {
                ConfStorType storType = (ConfStorType) wmsRedisUtil.queryConfTableType(TABLE_NAME_CONF_STORE_TYPE, taskIm.getWarehouseCode(), bin.getGoodsStorTypeNo(), null, null, null, null, null, null, null, null);
                Assert.notNull(storType, String.format("%s存储类型不存在", taskIm.getTarType()));
                int logicStorTypeIs = storType.getLogicStorTypeIs() != null ? storType.getLogicStorTypeIs() : 0;
                if (logicStorTypeIs == 0) { // 当前不是标识点相当于终点  检查是否有未完成的检验任务
                    return Result.error("S018(05):检验未完成，不允许上架！");
                }
            }
        }
        BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), taskIm.getTarType());
        String fixedBin = transportStor.getFixedBin();
        if (StringUtils.isBlank(fixedBin)) {
            fixedBin = "-9999";
        }
        if (fixedBin.contains(binNo)) {
            return Result.OK(true);
        }
        String[] split = fixedBin.split(",");
        BaseBin bin1 = binService.getByBinNoOrRfid(split[0]);
        if (bin1 != null) {
            String binGroup = StringUtils.isNotBlank(bin.getBinGroup()) ? bin.getBinGroup() : "";
            String binGroup1 = StringUtils.isNotBlank(bin1.getBinGroup()) ? bin1.getBinGroup() : "";
            if (binGroup.equals(binGroup1)){
                return Result.OK(true);
            }
        }
        return Result.OK(false);
    }

    @Override
    public Result<?> checkByStackNoOrSave(String stackNo, String imNo, String stackName) {
        String regex = "[\t\n\r]";

        stackNo = stackNo.replaceAll(regex, "");
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType == null) {
            boolean flag = false;
            List<DictModel> rfidPre = sysDictService.queryDictItemsByCode("rfid_pre");
            Map<String, String> dictMap = new HashMap<>();
            // 判断托盘码规则
            for (DictModel d : rfidPre) {
                String[] split = d.getText().split(",");
                for (String s : split) {
                    int length = s.length();
                    int length1 = Math.min(stackNo.length(), length);
                    String substring = stackNo.substring(0, length1);
                    if (s.equals(substring)) {
                        flag = true;
                        break;
                    }
                }
            }

            if (flag) {
                String s = BUSI_COMT_TYPE_CODE;
                String supplierCode = BUSI_COMT_TYPE_SUP_CODE;
                String supplierName = BUSI_COMT_TYPE_SUP_NAME;
                if (StringUtil.isNotEmpty(imNo)) {
                    BusiIm im = imService.getByImNo(imNo);
                    // 插入一条托盘信息
                    s = im.getSupplierCode() + "临时周转标签";
                    supplierCode = im.getSupplierCode();
                } else {
                    if (StringUtils.isNotBlank(stackName) && stackName.contains(",")) {
                        String[] split = stackName.split(",");
                        s = split[0];
                        supplierCode = split[1];
                    }
                }

                LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
                qwCon.eq(BaseContainer::getContainerType, s);
                BaseContainer container = containerService.getOne(qwCon, false);
//               BaseContainer container = containerService.getByConType(s,supplierCode);
                if (container == null) {
                    container = new BaseContainer();
                    container.setOwnerNo(supplierCode);
                    container.setOwnerName(supplierName);
                    container.setContainerType(s);
                    container.setRemark(s);
                    container.setContainerLb("3");
                    container.setLongs(new BigDecimal("0"));
                    container.setWidths(new BigDecimal("0"));
                    container.setHeighs(new BigDecimal("0"));
                    container.setUseLimit(new BigDecimal("0"));
                    container.setVolume(new BigDecimal("0"));
                    container.setCapacity(new BigDecimal("0"));
                    container.setCapacity(new BigDecimal("0"));
                    container.setOwnWeight(new BigDecimal("0"));
                    container.setOwnVolume(new BigDecimal("0"));
                    container.setStoreType("");
                    container.setStorageArea("");
                    container.setMaxStock("");
                    container.setMinStock("");
                    containerService.save(container);
                }
                BaseContainerType baseContainerType = new BaseContainerType();
                baseContainerType.setContainerNo(stackNo);
                baseContainerType.setRemark(s);
                baseContainerType.setRfid(stackNo);
                baseContainerType.setIsActive("1");
                baseContainerType.setIsUse("0");
                baseContainerType.setStartDate(new Date());
                baseContainerType.setPrice(new BigDecimal("0"));
                baseContainerType.setContainerType(container.getContainerType());
                baseContainerType.setGpsId("");
                containerTypeService.save(baseContainerType);
                return Result.OK();
            } else {
                return Result.error("S018(06):托盘码错误！");
            }
        }
        return Result.OK();
    }


    private ApiResultEntity censusType02(Object obj, HashMap<String, String> querymap) {
        if (obj instanceof BasePdaTaskConf) {
            BasePdaTaskConf basePdaTaskConf = (BasePdaTaskConf) obj;
            String querySql = WmsUtil.replaceParam(querymap, basePdaTaskConf);

            querySql = querySql.replaceAll("\\n", " ");

            querySql = querySql.replaceAll("\\t", " ");
            return wmsPdaMapper.queryListType01(querySql);
        }
        return null;
    }

    /**
     * 启动加载任务配置，存入redis
     */
    @Override
    public void loadTaskConf() throws Exception {
        log.info("开始加载任务配置并存入缓存");
        List<BasePdaTaskConf> list = basePdaTaskConfService.list();

        for (BasePdaTaskConf taskConf : list) {

            String operType = taskConf.getOperType();
            redisUtil.set(CommonConstant.PREFIX_TASK_CONF + operType, taskConf);
            log.info("缓存任务配置类型主类：{} 缓存任务配置：{}", operType, taskConf);

            List<BasePdaTaskConfSon> taskConfSons = basePdaTaskConfSonService.selectByMainId(taskConf.getId());
            for (BasePdaTaskConfSon confSon : taskConfSons) {
                BasePdaTaskConf basePdaTaskConf = new BasePdaTaskConf();
                BeanUtils.copyProperties(confSon, basePdaTaskConf);
                String operTypeSon = operType + "_" + basePdaTaskConf.getOperType();
                redisUtil.set(CommonConstant.PREFIX_TASK_CONF + operTypeSon, basePdaTaskConf);
                log.info("缓存任务配置类型子类：{} 缓存任务配置：{}", operTypeSon, basePdaTaskConf);
            }
        }
        log.info("加载任务配置结束");
    }

    @Override
    public Object updaeTaskType01(ApiEntity apiEntity) throws InvocationTargetException, IllegalAccessException {
        String listType = apiEntity.getListType();
        String newTaskNo = "";

        //Add jiangsong
        String groupName = apiEntity.getQuery31();
        Map<String,String> binNoMap = null;
        if(StringUtil.isNotEmpty(groupName)){
            LambdaQueryWrapper<BaseBin> qw = new LambdaQueryWrapper<>();
            qw.in(BaseBin::getBinGroup,groupName.split(","));
            List<BaseBin> baseBinList = baseBinService.list(qw);
            if(CollectionUtils.isNotEmpty(baseBinList)){
                binNoMap = baseBinList.stream().collect(Collectors.toMap(BaseBin::getBinNo, BaseBin::getBinNo, (key1, key2) -> key2));
            }
        }

        if (CommonConstant.TASK_TYPE_NARU.equals(listType) || CommonConstant2022.TASK_TYPE_LIHUO.equals(listType)) {
            String userNO = apiEntity.getUserNO();
            String operUser = apiEntity.getQuery06();
            String taskNo = apiEntity.getQuery01();
            String produceBatchNo = apiEntity.getQuery02();
            BigDecimal storNum = new BigDecimal(apiEntity.getQuery03());
            String stackNo = apiEntity.getQuery04();
            String prodDate = apiEntity.getQuery05();
            String yuekuId = apiEntity.getQuery07();


            log.info("，任务单号：{},原厂批次:{},已完成数量:{},托盘码:{}", taskNo, produceBatchNo, storNum, stackNo);
            int day = 0;
            if (!wmsCheckUtil.getProdLw()) {
                BaseContainerType con = wmsContainerUtil.getByStackNo(stackNo);
                if (con == null) {
                    throw new JeecgBootException("S018(07):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
                }
                stackNo = con.getContainerNo();
                if (StringUtils.isBlank(prodDate)) {
                    throw new JeecgBootException("S018(08):请选择生产日期");
                }

                Date date = DateUtil.convert2Date(prodDate, "yyyy-MM-dd");
                Date curDate = Calendar.getInstance().getTime();

                Boolean zdjy = wmsCheckUtil.getZdjy();
                if (!zdjy) {
                    if (curDate.getTime() < date.getTime()) {
                        throw new JeecgBootException("S018(09):生产日期不能大于当前日期");
                    }
                }

                day = DateUtil.diffDay(date, curDate);
            }
            // 先获取一下本次应收数量再更新任务
//            BigDecimal ysNum = new BigDecimal(getImNum(taskNo));

            // 根据任务单号查询在线任务，更新数据
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getTaskNo, taskNo);
            qw.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_YRC);
            BusiTaskIm taskIm = taskImService.getOne(qw);
            if (taskIm == null) {
                throw new JeecgBootException("S018(10):扫描的托盘不存在于系统，请联系管理人员确认");
            }
            BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;
            if (completeNum.add(storNum).compareTo(taskIm.getTaskNum()) > 0){
                throw new JeecgBootException(String.format("S018(11):本次收货数量不能大于:%s",taskIm.getTaskNum().subtract(completeNum)));
            }
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
            qwStockWv.eq(BusiStockWv::getSupplierCode, taskIm.getSupplierCode());
            qwStockWv.gt(BusiStockWv::getImBatchNo, prodDate);
            int count = stockWvService.count(qwStockWv);
            //查询仓库控制参数是否开启批次倒挂
            ConfWhControl confWhControl = (ConfWhControl) wmsRedisUtil.queryConfTableType("conf_wh_control", taskIm.getWarehouseCode(), null, null, null, null, null, null, null, null, null);
            if (confWhControl != null) {
                if (StringUtils.isNotEmpty(confWhControl.getPcFuchsia()) && "1".equals(confWhControl.getPcFuchsia())) {
                    if (count > 0) { // 批次倒挂
                        BusiUnnormal unnormal = unnormalService.getByLinkItemNo(taskIm.getLinkNo(), taskIm.getLineItemNo());
                        if (unnormal != null) {
                            if (!UNNORMAL_STATUS_YCL.equals(unnormal.getStatus())) {
                                throw new JeecgBootException(UNNORMAL_DESC_PCDG);
                            }
                        } else {
                            unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_PCDG, UNNORMAL_TYPE_PCDG);
                            throw new JeecgBootException(UNNORMAL_DESC_PCDG);
                        }
                    }
                }
            } else {
                throw new JeecgBootException("S018(12):未找到仓库控制参数");
            }

            // 根据任务关联的行项目号查询对应入库详细信息
            String linkLineItemNo = taskIm.getLinkLineItemNo();
            LambdaQueryWrapper<BusiImInfo> qw1 = new LambdaQueryWrapper<>();
            qw1.eq(BusiImInfo::getImNo, taskIm.getLinkNo());
            qw1.eq(BusiImInfo::getLineItemNo, linkLineItemNo);
            BusiImInfo imInfo = imInfoService.getOne(qw1);
            imInfo.setProductionTime(prodDate);
            imInfo.setBatchNo(produceBatchNo);
            imInfoService.updateById(imInfo);
            BigDecimal boxNum = imInfo.getBoxNum(); // 每箱数量  && !(ysNum.compareTo(storNum) == 0)

            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                if (boxNum == null || boxNum.intValue() == 0) {
                    throw new JeecgBootException("S018(13):请确认箱数");
                }
            }

            if (wmsStockUtil.isExist(stackNo, taskIm.getWarehouseCode())) {
                throw new JeecgBootException("S018(14):请勿重复使用托盘");
            }

            LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
            qwStockWv2.eq(BusiStockWv::getUniqueNo,taskIm.getAttr4());
            BusiStockWv one = stockWvService.getOne(qwStockWv2, false);
            if (one == null) {
                log.info("检查库存错误==》未找到库存:"+taskIm.getAttr4()+":"+taskIm.getLinkNo());
                throw new JeecgBootException("S018(15):未找到库存！");
            }
            String materialCode = taskIm.getMaterialCode();

            taskIm.setImBatchNo(prodDate);

            BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
            Integer isActDay = goods.getIsActDay() != null ? goods.getIsActDay() : 0;
            Integer nearDay = goods.getNearDay() != null ? goods.getNearDay() : 0;
            if (isActDay == 1) {
                if (nearDay < day) {
                    BusiUnnormal unnormal = unnormalService.getByLinkItemNo(taskIm.getLinkNo(), taskIm.getLineItemNo());
                    if (unnormal != null) {
                        if (!UNNORMAL_STATUS_YCL.equals(unnormal.getStatus())) {
                            throw new JeecgBootException(UNNORMAL_DESC_PCDG);
                        }
                    } else {
                        unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_SCRQYCJXQ, UNNORMAL_TYPE_SCRQYCJXQ);
                        throw new JeecgBootException(BUSI_POST_CHECK_GOODS);
                    }
                }
            }

            String mianjianType = imInfo.getMianjianType();

            // 判断是否需要生成检验任务
            int isSongjian = imInfo.getIsSongjian();
            BigDecimal songjianNum = imInfo.getSongjianNum() != null ? imInfo.getSongjianNum() : BigDecimal.ZERO;
            BigDecimal songjianBl = imInfo.getSongjianBl() != null ? imInfo.getSongjianBl() : BigDecimal.ZERO;

            if (songjianNum.compareTo(BigDecimal.ZERO) == 0) {
                songjianNum = songjianBl.divide(new BigDecimal(100), BigDecimal.ROUND_CEILING, RoundingMode.DOWN).multiply(taskIm.getTaskNum());
            }


            BusiIm im = imService.getByImNo(taskIm.getLinkNo());

            BusiTaskIm taskYueku = null;
            if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())) {
                // 根据当前任务的目标仓位查找越库任务
                Map<String, String> map = (Map<String, String>) getImType(taskIm.getTaskNo(), GET_IM_NUM);
                String yuekuId1 = map.get("yuekuId");
                BigDecimal imNum = new BigDecimal(map.get(GET_IM_NUM));
                if (StringUtils.isNotBlank(yuekuId)) {
                    if (yuekuId.equals(yuekuId1) && imNum.compareTo(storNum) >= 0) {
                        taskYueku = taskImService.getById(yuekuId);
                    } else {
                        throw new JeecgBootException(BUSI_POST_CHECK_YUEKU);
                    }
                }
            }

            taskIm.setProduceBatchNo(StringUtils.isNotBlank(produceBatchNo) ? produceBatchNo : taskIm.getProduceBatchNo());
            taskIm.setStackNo(stackNo);
            taskIm.setOperUser(operUser);
            taskIm.setOperTime(new Date());
            taskIm.setImBatchNo(prodDate);

            if (CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || StringUtils.isBlank(im.getAttr2())) {
                // 本次收货为越库任务数量/更改越库任务的已完成数量
                if (taskYueku != null) {
                    BigDecimal completeNum1 = taskYueku.getCompleteNum() != null ? taskYueku.getCompleteNum() : BigDecimal.ZERO;
                    taskYueku.setCompleteNum(completeNum1.add(storNum));
                    if (taskYueku.getTaskNum().compareTo(taskYueku.getCompleteNum()) == 0) {
                        taskYueku.setTaskStatus(TASK_STATUS_YWC);
                        BusiTaskImHis taskYuekuHis = new BusiTaskImHis();
                        BeanUtils.copyProperties(taskYueku, taskYuekuHis);
                        taskYuekuHis.setId("");
                        taskYuekuHis.setCreateBy("");
                        taskYuekuHis.setCreateTime(new Date());
                        taskYuekuHis.setUpdateBy("");
                        taskYuekuHis.setUpdateTime(new Date());
                        taskYuekuHis.setBakTime(new Date());
                        taskYuekuHis.setLinkId(taskYueku.getLinkId());
                        taskImHisService.save(taskYuekuHis);
                    }
                    taskImService.updateById(taskYueku);
                }
            }
            BigDecimal decimal;
            synchronized (this) {
                BusiTaskIm busiTaskIm = taskImService.getById(taskIm.getId());
                decimal = busiTaskIm.getCompleteNum() != null ? busiTaskIm.getCompleteNum() : BigDecimal.ZERO;
                taskIm.setCompleteNum(decimal.add(storNum));
                if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
                    taskIm.setTaskStatus(TASK_STATUS_YWC);
                }
                taskImService.updateById(taskIm);
            }
            // 更新实际操作人
            BusiTaskIm taskIm3 = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm, taskIm3);
            if (taskYueku != null) {
                taskIm3.setIsYueku(taskYueku.getIsYueku());
                taskIm3.setYuekuId(taskYueku.getId());
                taskIm3.setPriority(taskYueku.getPriority());
                taskIm3.setApproTime(taskYueku.getApproTime());
            }
            if (StringUtils.isNotEmpty(apiEntity.getQuery27())) {
                if ("blp".equals(apiEntity.getQuery27())) {
                    taskIm3.setBdtKctype("blp");
                }
            }


            // 插入历史任务
            String hisId = taskImHisService.saveTaskImHis(taskIm3, storNum);

            // 查询当前收货单号物料件号下是否有不良品，如果有的话修改检验类型为全检
            QueryWrapper<BusiCheckLog> qwCheckLog = new QueryWrapper<>();
            qwCheckLog.select("SUM(NG_NUM) NG_NUM");
            qwCheckLog.eq("LINK_NO", taskIm.getLinkNo());
            qwCheckLog.eq("LINK_TYPE", taskIm.getLinkType());
            qwCheckLog.eq("material_code", taskIm.getMaterialCode());
            BusiCheckLog checkLog = checkLogService.getOne(qwCheckLog, false);
            if (checkLog != null && checkLog.getNgNum().compareTo(BigDecimal.ZERO) > 0) {
                if ("choujian".equals(mianjianType)) {
                    if (decimal.compareTo(songjianNum) >= 0) {
                        mianjianType = "quanjian";
                        isSongjian = 0;
                    }
                }
            }
            // 获取当前任务目标存储类型的 库存类型
            String tarType = taskIm.getTarType();
            ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", im.getWarehouseCode(), tarType, null, null, null, null, null, null, null, null);
            String tarStockType = confStockTye.getStockType();
            boolean jyorderType = true;
            try{
                List<String> jianyanordertype = new ArrayList<>();
                List<DictModel> jianyanordertypes = sysDictService.queryEnableDictItemsByCode("nojianyanordertype");
                if (CollectionUtils.isNotEmpty(jianyanordertypes)) {
                    for (DictModel dict : jianyanordertypes) {
                        jianyanordertype.add(dict.getValue());
                    }
                    if (jianyanordertype.contains(im.getOrderType())) {
                        jyorderType = false;
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }

            if (jyorderType) {
                if ("choujian".equals(mianjianType)) {
                    // 抽检任务的话先判断当前已完成的数量是否大于抽检数量如果大于就不在生成抽检任务
                    // 通过任务单号,关联行项目号查询历史任务表拿到已完成的数量
                    tarStockType = CommonConstant.STOCK_STATUS_JY;
                    if (decimal.compareTo(songjianNum) < 0) {

                    } else {
                        // 查询一下当前收货编号物料件号下是否有未完成的检验任务，没有的话所有库存都为可用
                        int jyTaskNum = taskImService.getCountJyTaskNum(taskIm.getLinkNo(), taskIm.getMaterialCode());
                        if (jyTaskNum <= 0) {
                            if ("1".equals(taskIm3.getIsYueku())) {
                                tarStockType = CommonConstant.STOCK_STATUS_ZY;
                            } else {
                                tarStockType = CommonConstant.STOCK_STATUS_LP;
                            }
                        }
                    }
                } else if ("quanjian".equals(mianjianType)) {
                    // 全检任务
                    tarStockType = CommonConstant.STOCK_STATUS_JY;
                }
            }
            // 判断当前托盘是否已经使用
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm12 = new LambdaQueryWrapper<>();
            qwTaskIm12.eq(BusiTaskIm::getStackNo, stackNo);
            qwTaskIm12.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            qwTaskIm12.in(BusiTaskIm::getTaskType, TASK_TYPE_PEISONG, TASK_TYPE_SHANGJIA);
            List<BusiTaskIm> taskIms = taskImService.list(qwTaskIm12);

            // 越库任务不允许组托，非送检任务不允许与送检任务组托
            for (BusiTaskIm taskIm1 : taskIms) {
                String songjianFlag = taskIm1.getSongjianFlag();
                if (StringUtils.isBlank(songjianFlag)) {
                    songjianFlag = ORDER_COVERAGE;
                }
                if (!Integer.toString(isSongjian).equals(songjianFlag) || taskYueku != null) {
                    throw new JeecgBootException(BUSI_POST_CHECK_ZUTUO);
                }
            }

            BigDecimal tarUseableNum = storNum;

            if (CommonConstant.STOCK_STATUS_JY.equals(tarStockType)) {
                tarUseableNum = BigDecimal.ZERO;
            }

            stockService.saveFkc(taskIm3.getAttr4(), storNum, taskIm.getLinkNo());
            if (Arrays.asList("2,4,9,blpthck".split(",")).contains(taskIm3.getFxFlag())) {
                stockService.saveFkcTH(taskIm3.getLinkLineItemNo(), storNum);
            }

            if (StringUtils.isNotBlank(im.getAttr2())) {
                tarStockType = im.getAttr2();
            }

            if (taskYueku != null && !"blp".equals(tarStockType) && !"jy".equals(tarStockType)) {
                tarStockType = CommonConstant.STOCK_STATUS_ZY;
            }

            String stockNo = stockService.saveStock(imInfo, taskIm, tarStockType, storNum, tarUseableNum);

            pdaAsyncUtil.fulfillTaskIm(hisId, storNum, stockNo, yuekuId);
            return taskImHisService.getPrintMap(hisId);

        } else if (CommonConstant.TASK_TYPE_NARU_FULFIL.equals(listType)) { // 收货任务完成组托
            String userNO = apiEntity.getUserNO();
            String imNo = apiEntity.getQuery01();
            String stackNo = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            log.info("，任务单号：{},托盘码:{}", imNo, stackNo);

//            fulfilZt(taskNo,imNo,stackNo);

        } else if (CommonConstant.TASK_TYPE_HUIKONG_FULFIL.equals(listType)) { // 盛具任务取盛具
            String userNO = apiEntity.getUserNO();
            String id = apiEntity.getQuery01();
            BusiTaskShengju taskShengju = taskShangjuService.getById(id);
            taskShengju.setTaskStatus(TASK_STATUS_YWC);
            taskShangjuService.updateById(taskShengju);

            BaseContainerType containerType1 = wmsContainerUtil.getByStackNo(taskShengju.getStackNo());
            containerType1.setIsUse("0");
            containerType1.setNowAddr("");
            containerTypeService.updateById(containerType1);
            log.info("，任务单号id：{}", id);

//            fulfilZt(taskNo,imNo,stackNo);

        } else if (CommonConstant.TASK_TYPE_HUIKONG.equals(listType)) { // 盛具任务完成
            String userNO = apiEntity.getUserNO();
            String stackNo = apiEntity.getQuery01();

            BaseContainerType containerType = containerTypeService.getByStackNo(stackNo);

            if (containerType == null) {
                throw new JeecgBootException("S018(16):未找到盛具");
            }
            if (!"1".equals(containerType.getIsUse())) {
                throw new JeecgBootException("S018(17):盛具已回空");
            }

            stackNo = containerType.getContainerNo();

            LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
            qwBin.likeRight(BaseBin::getBinNo, containerType.getNowAddr());
            BaseBin bin = binService.getOne(qwBin, false);

            if (bin != null && bin.getGoodsStorTypeNo().equals(BASE_STORETYPE_XIANBIAN)) {

                // 通过线边工位查询盛具回空任务
                LambdaQueryWrapper<BusiTaskShengju> qwSj = new LambdaQueryWrapper<>();
                qwSj.eq(BusiTaskShengju::getSourceStorage, containerType.getNowAddr());
                qwSj.eq(BusiTaskShengju::getTaskStatus, TASK_STATUS_WWC);
                BusiTaskShengju taskShengju = taskShangjuService.getOne(qwSj, false);
                // 有任务做任务，没有任务就直接完成
                if (taskShengju != null) {
                    taskShengju.setCompleteNum(BigDecimal.ONE);
                    taskShengju.setStackNo(stackNo);
                    taskShangjuService.updateById(taskShengju);
                } else {
                    throw new JeecgBootException("S018(18):未找到盛具任务");
                }
                // 只要是线边拉回来的空盛具就线查有没有库存，有的话就把库存转为下线
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
//                qwStockWv.eq(BusiStockWv::getStorageCode,containerType.getNowAddr());
                qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                List<BusiStockWv> list = stockWvService.list(qwStockWv);
                for (BusiStockWv stockWv : list) {
                    stockService.saveFkc(stockWv.getUniqueNo(), stockWv.getStockNum(), null);
                    BusiStock stockXX = new BusiStock();
                    BeanUtils.copyProperties(stockWv, stockXX);
                    stockXX.setStockNum(stockWv.getStockNum());
                    stockXX.setUseableNum(BigDecimal.ZERO);
                    stockXX.setStackNo(null);
                    stockXX.setStorageType(STOCK_STATUS_XX);
                    stockXX.setStackNo("xx00001");
                    String stockNo = WmsStockUtil.getUniqueNo(stockXX);
                    stockXX.setUniqueNo(stockNo);
                    stockService.save(stockXX); // 实际下线的数量和供应商
                }

            } else {
                LambdaQueryWrapper<BusiTaskShengju> qwSj = new LambdaQueryWrapper<>();
                qwSj.eq(BusiTaskShengju::getStackNo, stackNo);
                qwSj.eq(BusiTaskShengju::getTaskStatus, TASK_STATUS_WWC);
                BusiTaskShengju taskShengju = taskShangjuService.getOne(qwSj, false);
                if (taskShengju != null) {
                    if (taskShengju.getCompleteNum().compareTo(BigDecimal.ZERO) > 0) {
                        throw new JeecgBootException("S018(19):盛具已取");
                    }
                    taskShengju.setCompleteNum(BigDecimal.ONE);
                    taskShangjuService.updateById(taskShengju);
                } else {
                    throw new JeecgBootException("S018(20):扫描的托盘不存在于系统，请联系管理人员确认");
                }
            }

        } else if (CommonConstant.TASK_TYPE_PEISONG.equals(listType)) { // 归位任务完成
            String userNO = apiEntity.getUserNO();
            String imNo = apiEntity.getQuery01();
            String binNo = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String isFG = apiEntity.getQuery04();
            log.info("，收货单号：{},仓位码:{},任务单号:{}", imNo, binNo, taskNo);


            // 通过行项目号 收货单号 找到对应的任务
            LambdaQueryWrapper<BusiTaskIm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiTaskIm::getTaskNo, taskNo);
            qw2.eq(BusiTaskIm::getLinkNo, imNo);
            qw2.eq(BusiTaskIm::getOperUser, userNO);
            BusiTaskIm taskIm1 = taskImService.getOne(qw2);

            BaseBin bin = binService.getByBinNoOrRfid(binNo);

            if (bin == null) {
                throw new JeecgBootException("S018(21):仓位不存在");
            }
            binNo = bin.getBinNo();
            String storTypeNo = bin.getGoodsStorTypeNo();

            boolean flag = false;
            if ("1".equals(isFG)) {
                // 查询对应物料运输信息中的固定储位
                ConfStorType storType = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm1.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);
                String chkGrBin = storType.getChkGrBin();
                if ("1".equals(chkGrBin)) {
                    throw new JeecgBootException("S018(22):不允许覆盖，请联系当班管理人员");
                }

                flag = true;

            }

            String stackNo = taskIm1.getStackNo();
            String taskType = taskIm1.getTaskType();

            LambdaQueryWrapper<BusiTaskIm> qw6 = new LambdaQueryWrapper<>();
            qw6.eq(BusiTaskIm::getTaskType, taskType);
            qw6.eq(BusiTaskIm::getStackNo, stackNo);
            if (StringUtils.isNotEmpty(userNO)) {
                qw6.eq(BusiTaskIm::getOperUser, userNO);
            }
            qw6.and(q -> {
                q.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC)
                        .or().isNull(BusiTaskIm::getTaskStatus);
            });
            List<BusiTaskIm> taskIms = taskImService.list(qw6);


            LambdaQueryWrapper<BusiIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiIm::getImNo, imNo);
            BusiIm im = imService.getOne(qw, false);
            for (BusiTaskIm taskIm : taskIms) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(23):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }

                // 当前
                ConfStorType currentConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", im.getWarehouseCode(), taskIm.getTarType(), null, null, null, null, null, null, null, null);
                if (currentConfStockTye == null) {
                    throw new JeecgBootException("S018(24):未找到当前任务的存储类型");
                }
            }

            String hisId1 = "";
            // 生成下一个任务
            BusiTaskIm newTaskIm = null;
            for (BusiTaskIm taskIm : taskIms) {
                // 防止多条任务目标储位不同，这里更新为相同储位
                taskIm.setTarType(storTypeNo);
                taskIm.setTarStorage(binNo);
                // 更新任务完成数量
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskIm.setOperTime(new Date());
                taskIm.setTaskStatus(TASK_STATUS_YWC);

                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());

                hisId1 = hisId;
                // 从资源使用表中释放当前占用仓位
                resourseUseService.releaseResourceBin(taskIm);
// ----------------------------------------------------------------------------------------------
                if (flag) {
                    //Add jiangsong
                    if(StringUtil.isEmpty(binNoMap.get(apiEntity.getQuery04()))) {
                        unnormalService.generateUnnormal(taskIm);
                    }
                }
                taskImService.updateById(taskIm);

                if (BUSI_DEFAULT_STATUS_1.equals(taskIm.getIsYueku())) {
                    // 判断一下当前出库单的任务是否全部完成 更新一下出库状态
                    wmsGenerateTaskUtil.completeOmInfo(taskIm);
                }

                String materialCode = taskIm.getMaterialCode();
                String stockNo = "";
                try {
                    if (taskIm.getTaskNum().compareTo(BigDecimal.ZERO) > 0) {
                        BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getTaskNum(), taskIm.getLinkNo());
                        stockNo = stockService.saveStock(null, taskIm, stockWv.getStorageType(), taskIm.getCompleteNum(), taskIm.getCompleteNum());
                    }
                } catch (Exception e) {
                    log.info("归位保存错误库存任务单号:" + taskIm.getTaskNo());
                }

                // 查询一下当前托盘收货编号是否有检验任务有的话就更新仓位信息
                pdaAsyncUtil.updateLinkTask1(taskIm);

                LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
                qwTask.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
                qwTask.eq(BusiTaskIm::getAttr4, taskIm.getAttr4());
                qwTask.eq(BusiTaskIm::getStackNo, taskIm.getStackNo());
                qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIANYAN);
                qwTask.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> jyTaskIms = taskImService.list(qwTask);
                for (BusiTaskIm jy : jyTaskIms) {
                    jy.setSourceType(taskIm.getTarType());
                    jy.setSourceStorage(taskIm.getTarStorage());
                    jy.setTarType(taskIm.getTarType());
                    jy.setTarStorage(taskIm.getTarStorage());
                    jy.setAttr4(stockNo);
                    taskImService.updateById(jy);
                }

                if (taskIm.getTaskNum().compareTo(BigDecimal.ZERO) > 0) {
                    // 根据当前任务的物料供应商编码查找越库任务

                    List<BusiTaskIm> taskYuekus = taskImService.getYuekuListByTaskNo(taskIm.getTaskNo());
                    ConfStorType currentConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", im.getWarehouseCode(), taskIm.getTarType(), null, null, null, null, null, null, null, null);
                    // 获取下一个存储类型判断是否要继续生成在线任务
                    int logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();
                    String stockType = currentConfStockTye.getStockType();
                    if (logicStorTypeIs == 1 && (CollectionUtils.isEmpty(taskYuekus)
                            || STOCK_STATUS_JY.equals(currentConfStockTye.getStockType()))) {
                        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                        String goodsType = goods.getGoodsType();
                        // 获取当前任务存储类型
                        String storeType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskType, goodsType, stockType, taskIm.getPriority(), im.getOrderType());

                        ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storeType, null, null, null, null, null, null, null, null);
                        if (confStockTye1 == null) {
                            throw new JeecgBootException("S018(25):未找到目标存储类型");
                        }

                        String taskType1 = "";

                        String actType = confStockTye1.getActType();

                        BusiTaskIm taskIm2 = new BusiTaskIm();
                        BeanUtils.copyProperties(taskIm, taskIm2);
                        taskIm2.setAttr4(stockNo);
                        taskIm2.setAttr5(hisId);

                        if (CommonConstant.TASK_TYPE_NARU.equals(actType) || !"1".equals(taskIm.getIsYueku())) {
                            taskType1 = confStockTye1.getImTaskType();
                            newTaskIm = taskImService.generateTaskIm(taskIm2, taskType1, stockType);
                        } else if (CommonConstant.TASK_TYPE_FALIAO.equals(actType)) {
                            newTaskIm = taskImService.generateTaskOm(taskIm2);
                            // 生成盛具计划
                            resourcePlanService.generateStackPlan(newTaskIm);
                        }

                        // 生成任务工时计划
                        resourcePlanService.generateWorkPlan(newTaskIm);
                        // 生成仓位计划
                        resourcePlanService.generateBinPlan(newTaskIm);
                    } else {
                        ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(taskIm.getTarType(), taskIm.getWarehouseCode());
                        // 如果当前存储类型是终点   并且任务是越库任务就找到生成越库任务的出库信息重新生成发料任务
                        if ("1".equals(taskIm.getIsYueku()) && STOCK_STATUS_LP.equals(confStockTye1.getStockType())) {
                            String yuekuId = taskIm.getYuekuId();
                            BusiTaskIm yueku = taskImService.getById(yuekuId);
                            String linkNo = yueku.getLinkNo();
                            String linkLineItemNo = yueku.getLinkLineItemNo();
                            LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                            qwOmInfo.eq(BusiOmInfo::getOmNo, linkNo);
                            qwOmInfo.eq(BusiOmInfo::getLineItemNo, linkLineItemNo);
                            BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);

                            if (omInfo != null) {
                                // 只生成当前上架的量
                                omInfo.setPlanNum(taskIm.getCompleteNum());
                                // 重新生成发料任务
                                wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, stockNo);
                            }
                        } else if (!"1".equals(taskIm.getIsYueku())) {
                            String redisKey = CommonConstant.REDIS_WMS_YUEKU+taskIm.getWarehouseCode()+taskIm.getMaterialCode()+taskIm.getSupplierCode()+taskIm.getImGoodsType();
                            RLock lock = redissonClient.getLock(redisKey);
                            try {
                                boolean b = lock.tryLock(60, 120, TimeUnit.SECONDS);
                                if (b){
                                    List<BusiTaskIm> taskYuekus1 = taskImService.getYuekuListByTaskNo(taskIm.getTaskNo());
                                    // 不是越库任务就查询一下当前是否有未完成的越库任务有的话就生成对应的发料任务
                                    BigDecimal taskNum = taskIm.getTaskNum();
                                    for (BusiTaskIm taskYueku : taskYuekus1) {
                                        // 通过越库任务的关联单号查询对应的出库信息生成发料任务
                                        String linkNo = taskYueku.getLinkNo();
                                        String linkLineItemNo = taskYueku.getLinkLineItemNo();
                                        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                                        qwOmInfo.eq(BusiOmInfo::getOmNo, linkNo);
                                        qwOmInfo.eq(BusiOmInfo::getLineItemNo, linkLineItemNo);
                                        BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);
                                        boolean flag1 = false;
                                        if (omInfo != null) {
                                            BigDecimal completeNum = taskYueku.getCompleteNum() != null ? taskYueku.getCompleteNum() : BigDecimal.ZERO;
                                            BigDecimal wqNum = taskYueku.getTaskNum().subtract(completeNum);
                                            BigDecimal tempNum = BigDecimal.ZERO;
                                            if (wqNum.compareTo(taskNum) >= 0) {
                                                tempNum = taskNum;
                                                flag1 = true;
                                                taskNum = BigDecimal.ZERO;
                                            } else {
                                                tempNum = wqNum;
                                                taskYueku.setTaskStatus(TASK_STATUS_YWC);
                                                taskNum = taskNum.subtract(wqNum);

                                                BusiTaskImHis taskYuekuHis = new BusiTaskImHis();
                                                BeanUtils.copyProperties(taskYueku, taskYuekuHis);
                                                taskYuekuHis.setId("");
                                                taskYuekuHis.setCreateBy("");
                                                taskYuekuHis.setCreateTime(new Date());
                                                taskYuekuHis.setUpdateBy("");
                                                taskYuekuHis.setUpdateTime(new Date());
                                                taskYuekuHis.setBakTime(new Date());
                                                taskYuekuHis.setLinkId(taskYueku.getLinkId());
                                                taskYuekuHis.setCompleteNum(taskYuekuHis.getTaskNum());
                                                taskImHisService.save(taskYuekuHis);
                                            }
                                            taskYueku.setCompleteNum(completeNum.add(tempNum));
                                            if (taskYueku.getTaskNum().compareTo(taskYueku.getCompleteNum()) <= 0) {
                                                taskYueku.setTaskStatus(TASK_STATUS_YWC);
                                            }
                                            taskImService.updateById(taskYueku);
                                            // 只生成当前上架的量
                                            omInfo.setPlanNum(tempNum);
                                            // 重新生成发料任务
                                            wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, stockNo);
                                            if (flag1) {
                                                break;
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }finally {
                                if (lock.isHeldByCurrentThread()){
                                    lock.unlock();
                                }
                            }
                        }
                    }
                }
            }
            if (newTaskIm != null) {
                // 生成仓位资源使用表
                resourseUseService.generateResourceBin(newTaskIm);
                // 生成工时资源使用表
                resourseUseService.generateResourse(newTaskIm.getWarehouseCode(), newTaskIm.getTaskNo(), newTaskIm.getOperUser());
            }
            return taskImHisService.getPrintMap(hisId1);
        } else if (CommonConstant.TASK_TYPE_SHANGJIA.equals(listType)) { // 上架任务完成

            String userNO = apiEntity.getUserNO();
            String imNo = apiEntity.getQuery01();
            String binNo = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String isFG = apiEntity.getQuery04();
            log.info("，收货单号：{},仓位码:{},任务单号:{}", imNo, binNo, taskNo);

            // 通过行项目号 收货单号 找到对应的任务
            LambdaQueryWrapper<BusiTaskIm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiTaskIm::getTaskNo, taskNo);
            qw2.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
            BusiTaskIm taskIm1 = taskImService.getOne(qw2, false);

            int jyNum = taskImService.getJianyanByStackNo(taskIm1.getStackNo());
            if (jyNum > 0) {
                throw new JeecgBootException("S018(26):该托盘有检验任务未完成，不允许上架");
            }

            String stackNo = taskIm1.getStackNo();
            String taskType = taskIm1.getTaskType();

            LambdaQueryWrapper<BusiTaskIm> qw6 = new LambdaQueryWrapper<>();
            qw6.eq(BusiTaskIm::getTaskType, taskType);
            qw6.eq(BusiTaskIm::getStackNo, stackNo);
//            if(StringUtils.isNotEmpty(userNO)){
//                qw6.eq(BusiTaskIm::getOperUser,userNO);
//            }
            qw6.and(q -> {
                q.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC)
                        .or().isNull(BusiTaskIm::getTaskStatus);
            });
            List<BusiTaskIm> taskIms = taskImService.list(qw6);

            BaseBin bin = binService.getByBinNoOrRfid(binNo);

            if (bin == null) {
                throw new JeecgBootException("S018(27):仓位不存在");
            }

            for (BusiTaskIm taskIm : taskIms) {

                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(28):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
            }

            binNo = bin.getBinNo();
            String storTypeNo = bin.getGoodsStorTypeNo();
            String hisId1 = "";
            for (BusiTaskIm taskIm : taskIms) {
                boolean flag = false;
                taskIm.setWarehouseCode(bin.getWarehouseCode());
                if ("1".equals(isFG)) {
                    // 查询对应物料运输信息中的固定储位
                    ConfStorType storType = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);
                    String chkGrBin = storType.getChkGrBin();
                    if ("1".equals(chkGrBin)) {
                        throw new JeecgBootException("S018(29):不允许覆盖");
                    }

                    flag = true;

                }
                if (flag || StringUtils.isNotEmpty(binNo)) {
                    unnormalService.generateUnnormal(taskIm);
                }
                taskIm.setTarType(storTypeNo);
                taskIm.setTarStorage(binNo);
                // 更新任务完成数量
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskIm.setOperTime(new Date());
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                if (BUSI_DEFAULT_STATUS_1.equals(taskIm.getIsYueku())) {
                    // 判断一下当前出库单的任务是否全部完成 更新一下出库状态
                    wmsGenerateTaskUtil.completeOmInfo(taskIm);
                }

                taskImService.updateById(taskIm);

                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());
                hisId1 = hisId;
// ----------------------------------------------------------------------------------------------
                taskIm.setAttr5(hisId);
                resourseUseService.releaseResourceBin(taskIm);

                String currentType = taskIm.getTarType();
                // 当前
                ConfStorType currentConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), currentType, null, null, null, null, null, null, null, null);
                if (currentConfStockTye == null) {
                    throw new JeecgBootException(String.format("S018(30):%s未找到存储类型",currentType));
                }

                String materialCode = taskIm.getMaterialCode();

                BigDecimal tarUseableNum = taskIm.getCompleteNum();

                String stock = "";
                try {
                    if (taskIm.getTaskNum().compareTo(BigDecimal.ZERO) > 0) {
                        BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getTaskNum(), taskIm.getLinkNo());
                        if (StringUtil.isNotEmpty(taskIm.getBdtKctype())) {
                            stock = stockService.saveStock(null, taskIm, taskIm.getBdtKctype(), taskIm.getCompleteNum(), tarUseableNum);
                        } else {
                            stock = stockService.saveStock(null, taskIm, stockWv.getStorageType(), taskIm.getCompleteNum(), tarUseableNum);
                        }
                    }
                } catch (Exception e) {
                    log.info("上架保存错误库存任务单号:" + taskIm.getTaskNo());
                }

                // 查询一下当前托盘收货编号是否有发料任务有的话就更新仓位信息
                pdaAsyncUtil.updateLinkTask1(taskIm);

                if (taskIm.getTaskNum().compareTo(BigDecimal.ZERO) > 0) {
                    // 根据当前任务的物料供应商编码查找越库任务
                    List<BusiTaskIm> taskYuekus = taskImService.getYuekuListByTaskNo(taskIm.getTaskNo());
                    // 获取下一个存储类型判断是否要继续生成在线任务
                    int logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();
                    String stockType = currentConfStockTye.getStockType();
                    if (logicStorTypeIs == 1 && (CollectionUtils.isEmpty(taskYuekus)
                            || STOCK_STATUS_JY.equals(currentConfStockTye.getStockType()))) {
                        BusiIm im = imService.getByImNo(imNo);
                        String orderType = "";
                        if (im != null) {
                            orderType = im.getOrderType();
                        }
                        BaseGoods goods = wmsGoodsUtil.getGoods(materialCode);
                        String goodsType = goods.getGoodsType();
                        // 获取当前任务存储类型
                        String storeType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskType, goodsType, stockType, taskIm.getPriority(), orderType);

                        ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storeType, null, null, null, null, null, null, null, null);
                        if (confStockTye1 == null) {
                            throw new JeecgBootException("S018(31):未找到目标存储类型");
                        }

                        String taskType1 = "";

                        String actType = confStockTye1.getActType();

                        BusiTaskIm taskIm2 = new BusiTaskIm();
                        BeanUtils.copyProperties(taskIm, taskIm2);
                        taskIm2.setAttr4(stock);
                        taskIm2.setAttr5(hisId);

                        // 生成下一个任务
                        BusiTaskIm newTaskIm = null;
                        if (CommonConstant.TASK_TYPE_NARU.equals(actType) || !"1".equals(taskIm.getIsYueku())) {
                            taskType1 = confStockTye1.getImTaskType();
                            newTaskIm = taskImService.generateTaskIm(taskIm2, taskType1, stockType);
                        } else if (CommonConstant.TASK_TYPE_FALIAO.equals(actType)) {
                            newTaskIm = taskImService.generateTaskOm(taskIm2);
                            // 生成盛具计划
                            resourcePlanService.generateStackPlan(newTaskIm);
                        }

                        // 生成任务工时计划
                        resourcePlanService.generateWorkPlan(newTaskIm);
                        // 生成仓位计划
                        resourcePlanService.generateBinPlan(newTaskIm);

                        if (newTaskIm != null) {
                            // 生成仓位资源使用表
                            resourseUseService.generateResourceBin(newTaskIm);
                            // 生成工时资源使用表
                            resourseUseService.generateResourse(newTaskIm.getWarehouseCode(), newTaskIm.getTaskNo(), newTaskIm.getOperUser());
                        }
                    } else {
                        ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(taskIm.getTarType(), taskIm.getWarehouseCode());
                        // 如果当前存储类型是终点   并且任务是越库任务就找到生成越库任务的出库信息重新生成发料任务
                        if ("1".equals(taskIm.getIsYueku()) && STOCK_STATUS_LP.equals(confStockTye1.getStockType())) {
                            String yuekuId = taskIm.getYuekuId();
                            BusiTaskIm yueku = taskImService.getById(yuekuId);
                            String linkNo = yueku.getLinkNo();
                            String linkLineItemNo = yueku.getLinkLineItemNo();
                            LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                            qwOmInfo.eq(BusiOmInfo::getOmNo, linkNo);
                            qwOmInfo.eq(BusiOmInfo::getLineItemNo, linkLineItemNo);
                            BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);

                            if (omInfo != null) {
                                // 只生成当前上架的量
                                omInfo.setPlanNum(taskIm.getCompleteNum());
                                // 重新生成发料任务
                                wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, stock);
                            }


                        } else if (!"1".equals(taskIm.getIsYueku())) {
                            // 不是越库任务就查询一下当前是否有未完成的越库任务有的话就生成对应的发料任务
                            String redisKey = CommonConstant.REDIS_WMS_YUEKU+taskIm.getWarehouseCode()+taskIm.getMaterialCode()+taskIm.getSupplierCode()+taskIm.getImGoodsType();
                            RLock lock = redissonClient.getLock(redisKey);
                            try{
                                boolean b = lock.tryLock(60, 120, TimeUnit.SECONDS);
                                if (b) {
                                    BigDecimal taskNum = taskIm.getTaskNum();
                                    for (BusiTaskIm taskYueku : taskYuekus) {
                                        // 通过越库任务的关联单号查询对应的出库信息生成发料任务
                                        String linkNo = taskYueku.getLinkNo();
                                        String linkLineItemNo = taskYueku.getLinkLineItemNo();
                                        LambdaQueryWrapper<BusiOmInfo> qwOmInfo = new LambdaQueryWrapper<>();
                                        qwOmInfo.eq(BusiOmInfo::getOmNo, linkNo);
                                        qwOmInfo.eq(BusiOmInfo::getLineItemNo, linkLineItemNo);
                                        BusiOmInfo omInfo = omInfoService.getOne(qwOmInfo);
                                        boolean flag1 = false;
                                        if (omInfo != null) {
                                            BigDecimal completeNum = taskYueku.getCompleteNum() != null ? taskYueku.getCompleteNum() : BigDecimal.ZERO;
                                            BigDecimal wqNum = taskYueku.getTaskNum().subtract(completeNum);
                                            BigDecimal tempNum = BigDecimal.ZERO;
                                            if (wqNum.compareTo(taskNum) >= 0) {
                                                tempNum = taskNum;
                                                flag1 = true;
                                                taskNum = BigDecimal.ZERO;
                                            } else {
                                                tempNum = wqNum;
                                                taskYueku.setTaskStatus(TASK_STATUS_YWC);
                                                taskNum = taskNum.subtract(wqNum);

                                                BusiTaskImHis taskYuekuHis = new BusiTaskImHis();
                                                BeanUtils.copyProperties(taskYueku, taskYuekuHis);
                                                taskYuekuHis.setId("");
                                                taskYuekuHis.setCreateBy("");
                                                taskYuekuHis.setCreateTime(new Date());
                                                taskYuekuHis.setUpdateBy("");
                                                taskYuekuHis.setUpdateTime(new Date());
                                                taskYuekuHis.setBakTime(new Date());
                                                taskYuekuHis.setLinkId(taskYueku.getLinkId());
                                                taskYuekuHis.setCompleteNum(taskYuekuHis.getTaskNum());
                                                taskImHisService.save(taskYuekuHis);
                                            }
                                            taskYueku.setCompleteNum(completeNum.add(tempNum));
                                            if (taskYueku.getTaskNum().compareTo(taskYueku.getCompleteNum()) <= 0) {
                                                taskYueku.setTaskStatus(TASK_STATUS_YWC);
                                            }
                                            taskImService.updateById(taskYueku);
                                            // 只生成当前上架的量
                                            omInfo.setPlanNum(tempNum);
                                            // 重新生成发料任务
                                            wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, stock);
                                            if (flag1) {
                                                break;
                                            }
                                        }
                                    }
                                }
                            }catch (Exception e){
                                throw new RuntimeException(e);
                            }finally {
                                if (lock.isHeldByCurrentThread()){
                                    lock.unlock();
                                }
                            }
                        }
                    }
                }
            }

            return taskImHisService.getPrintMap(hisId1);
        } else if (CommonConstant.TASK_TYPE_JIANYAN_ONE.equals(listType)) { // 检验任务完成单个
            String userNO = apiEntity.getUserNO();
            String taskNo = apiEntity.getQuery01();
            String ngNum = apiEntity.getQuery02();
            log.info("任务单号：{},不良品数量:{}", taskNo, ngNum);

            // 根据检验单号获取当前任务
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getTaskNo, taskNo);
            if (StringUtils.isNotEmpty(userNO)) {
                qw.eq(BusiTaskIm::getOperUser, userNO);
            }

            qw.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            BusiTaskIm taskIm = taskImService.getOne(qw);
            if (taskIm == null) {
                throw new JeecgBootException("S018(32):当前任务已完成");
            }

            boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
            if (stockFlag) {
                throw new JeecgBootException("S018(33):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
            }

            String imNo = taskIm.getLinkNo();
            String linkType = taskIm.getLinkType();
            String lineItemNo = taskIm.getLineItemNo();
            String stackNo = taskIm.getStackNo();



            LambdaQueryWrapper<BusiImInfo> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiImInfo::getImNo, taskIm.getLinkNo());
            qw2.eq(BusiImInfo::getLineItemNo, taskIm.getLinkLineItemNo());
            BusiImInfo imInfo = imInfoService.getOne(qw2);

            QueryWrapper<BusiCheckLog> qw3 = new QueryWrapper<>();
            qw3.select("sum(ng_num) ng_num");
            qw3.eq("material_code", taskIm.getMaterialCode());
            qw3.eq("link_no", taskIm.getLinkNo());
            qw3.eq("link_type", taskIm.getLinkType());
            qw3.eq("link_line_item_no", taskIm.getLineItemNo());
            BusiCheckLog checkLog1 = busiCheckLogService.getOne(qw3, false);

            BigDecimal ngNumAll = checkLog1 != null ? checkLog1.getNgNum() : BigDecimal.ZERO;
            BigDecimal planNum = imInfo.getPlanNum();

            String hisId1 = "";

            LambdaQueryWrapper<BusiTaskIm> qw4 = new LambdaQueryWrapper<>();
            qw4.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
            qw4.eq(BusiTaskIm::getLinkType, taskIm.getLinkType());
            qw4.eq(BusiTaskIm::getStackNo, taskIm.getStackNo());
            qw4.eq(BusiTaskIm::getMaterialCode, taskIm.getMaterialCode());
            qw4.eq(BusiTaskIm::getTaskType, taskIm.getTaskType());
            if (StringUtils.isNotEmpty(userNO)) {
                qw4.eq(BusiTaskIm::getOperUser, userNO);
            }
            qw4.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            List<BusiTaskIm> taskIms = taskImService.list(qw4);
            for (BusiTaskIm taskIm1 : taskIms) {
                if("1".equals(taskIm1.getSongjianFlag())){
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm1.getAttr4());
                    qwStockWv.eq(BusiStockWv::getStorTypeNo, "400");
                    BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
                    if (stockWv1 == null) {
                        throw new JeecgBootException("物料未到送检区！");
                    }
                }else{
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm1.getAttr4());
                    qwStockWv.eq(BusiStockWv::getStorTypeNo, "410");
                    BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
                    if (stockWv1 == null) {
                        throw new JeecgBootException("物料未到待检区！");
                    }
                }

            }

            // 检验任务完成，先找到检验记录单，更新检验人，不合格数量
            LambdaQueryWrapper<BusiCheckLog> qw1 = new LambdaQueryWrapper<>();
            qw1.eq(BusiCheckLog::getLinkNo, imNo);
            qw1.eq(BusiCheckLog::getLinkType, linkType);
            qw1.eq(BusiCheckLog::getLinkLineItemNo, lineItemNo);
            List<BusiCheckLog> list = checkLogService.list(qw1);
            for (BusiCheckLog checkLog : list) {
                checkLog.setNgNum(new BigDecimal(ngNum));
                checkLog.setConfirmUser(userNO);
                checkLog.setProduceBatchNo(taskIm.getProduceBatchNo());
                checkLog.setImBatchNo(taskIm.getImBatchNo());
                checkLog.setSupplierCode(taskIm.getSupplierCode());
                checkLog.setSupplierName(taskIm.getSupplierName());
                checkLog.setPriority(taskIm.getPriority());
                checkLog.setAllNum(planNum);
                checkLog.setImNum(planNum.subtract(ngNumAll));
                checkLog.setBackNum(ngNumAll);
                checkLog.setStatus("检验完成");
                checkLog.setConfirmTime(new Date());
                checkLogService.updateById(checkLog);
            }

            LambdaQueryWrapper<BusiIm> qw5 = new LambdaQueryWrapper<>();
            qw5.eq(BusiIm::getImNo, imNo);
            BusiIm im = imService.getOne(qw5, false);
            String warehouseCode = im.getWarehouseCode();

            for (BusiTaskIm taskIm1 : taskIms) {
                BigDecimal taskNum = taskIm1.getTaskNum();
                // 更新任务完成数量
                taskIm1.setCompleteNum(taskNum);
                taskIm1.setOperTime(new Date());
                taskIm1.setTaskStatus(TASK_STATUS_YWC);
                // 从资源使用表中释放当前占用仓位
                resourseUseService.releaseResourceBin(taskIm);

                stockService.saveFkc(taskIm1.getAttr4(), taskIm1.getTaskNum(), taskIm.getLinkNo());

                BigDecimal ngNum1 = BigDecimal.ZERO;
                BigDecimal ngCompleteNum = BigDecimal.ZERO;
                BigDecimal LpCompleteNum = BigDecimal.ZERO;

                // 计算良品和不良品数量
                if (taskNum.subtract(ngNumAll).compareTo(BigDecimal.ZERO) >= 0) {
                    ngCompleteNum = ngNumAll;
                    LpCompleteNum = taskNum.subtract(ngNumAll);
                    ngNumAll = BigDecimal.ZERO;
                } else {
                    ngCompleteNum = taskNum;
                    ngNumAll = ngNumAll.subtract(taskNum);
                }
                taskIm1.setNgNum(new BigDecimal(ngNum));
                taskImService.updateById(taskIm1);
                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm1, taskIm1.getCompleteNum());
                hisId1 = hisId;

                // 查询当前任务修改任务数量
                if (ngCompleteNum.compareTo(BigDecimal.ZERO) > 0) {
                    BusiTaskIm taskIm2 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm1, taskIm2);
                    taskIm2.setStackNo(CommonConstant.STACK_NO_BLP_Q);
                    String unique = stockService.saveStock(imInfo, taskIm2, CommonConstant.STOCK_STATUS_BLP, ngCompleteNum, BigDecimal.ZERO);
                    BusiStockWv stockWv = stockWvService.getByUnique(unique).get(0);
                    taskYikuService.generateTaskYikuByStockWv(stockWv, ngCompleteNum, 10, taskIm, CommonConstant.TASK_TYPE_STYIKU);

                    // 如果有不良品则当前物料改为全检，将所有的未检物料生成检验任务 按仓位托盘物料件号收货单号进行生成
                    taskImService.ngGenerateJyTask(taskIm1);

                    if ("1".equals(taskIm1.getIsYueku())) {

                        BusiTaskIm yueku = taskImService.getById(taskIm1.getYuekuId());

                        if (yueku != null) {
                            LambdaQueryWrapper<BusiOmInfo> qwImInfo = new LambdaQueryWrapper<>();
                            qwImInfo.eq(BusiOmInfo::getOmNo, yueku.getLinkNo());
                            qwImInfo.eq(BusiOmInfo::getLineItemNo, yueku.getLinkLineItemNo());
                            BusiOmInfo omInfo = omInfoService.getOne(qwImInfo);
                            omInfo.setPlanNum(ngCompleteNum);
                            // 重新生成发料任务
                            wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, null);
                        }
                    }
                }
                String stockNo = "";
                if (LpCompleteNum.compareTo(BigDecimal.ZERO) > 0) {
                    if (!"1".equals(taskIm.getIsYueku())) {
                        stockNo = stockService.saveStock(imInfo, taskIm, CommonConstant.STOCK_STATUS_LP, LpCompleteNum, LpCompleteNum);
                    } else {
                        stockNo = stockService.saveStock(imInfo, taskIm, CommonConstant.STOCK_STATUS_ZY, LpCompleteNum, LpCompleteNum);
                    }

                    LambdaQueryWrapper<BusiTaskIm> qwSj1 = new LambdaQueryWrapper<>();
                    qwSj1.eq(BusiTaskIm::getStackNo, taskIm1.getStackNo());
                    qwSj1.eq(BusiTaskIm::getMaterialCode, taskIm1.getMaterialCode());
                    qwSj1.le(BusiTaskIm::getCompleteNum, 0);
                    qwSj1.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                    List<BusiTaskIm> sjs1 = taskImService.list(qwSj1);

                    for (BusiTaskIm sj : sjs1) {
                        sj.setTaskNum(LpCompleteNum);
                        sj.setAttr4(stockNo);
                        sj.setSourceType(taskIm.getTarType());
                        sj.setSourceStorage(taskIm.getTarStorage());
                        taskImService.updateById(sj);
                    }
                }else{
                    LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
                    qwTask.eq(BusiTaskIm::getLinkNo,taskIm1.getLinkNo());
                    qwTask.eq(BusiTaskIm::getStackNo,taskIm1.getStackNo());
                    qwTask.eq(BusiTaskIm::getMaterialCode,taskIm1.getMaterialCode());
                    qwTask.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_WWC);
                    List<BusiTaskIm> list1 = taskImService.list(qwTask);
                    for (BusiTaskIm busiTaskIm : list1) {
                        busiTaskIm.setTaskStatus(TASK_STATUS_YWC);
                        busiTaskIm.setTaskNum(BigDecimal.ZERO);
                        busiTaskIm.setCompleteNum(BigDecimal.ZERO);
                        taskImService.updateById(busiTaskIm);
                    }
                }
            }
            // 查询一下当前收货编号物料件号下是否有未完成的检验任务，没有的话改变库存为良品
            int jyTaskNum = taskImService.getCountJyTaskNum(taskIm.getLinkNo(), taskIm.getMaterialCode());
            if (jyTaskNum == 0) {
                // 查寻库存视图 找到当前生产日期物料件号下的所有jy库存
                wmsStockUtil.updateJyStock2LP(taskIm.getLinkNo(), taskIm.getMaterialCode());
            }
            return taskImHisService.getPrintMap(hisId1);
        } else if (CommonConstant.TASK_TYPE_JIANYAN_FULFIL.equals(listType)) { // 检验全部完成

            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String linkType = apiEntity.getQuery02();
            log.info("，收货单号：{}", linkNo);

            // 通过收货单号获取所有未完成检验项目
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getLinkNo, linkNo);
            qw.eq(BusiTaskIm::getLinkType, linkType);
            qw.eq(BusiTaskIm::getOperUser, userNO);
            qw.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIANYAN);
            qw.and(q -> {
                q.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC)
                        .or().isNull(BusiTaskIm::getTaskStatus);
            });
            List<BusiTaskIm> taskIms = taskImService.list(qw);
            for (BusiTaskIm taskIm : taskIms) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(35):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
                if("1".equals(taskIm.getSongjianFlag())){
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
                    qwStockWv.eq(BusiStockWv::getStorTypeNo, "400");
                    BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
                    if (stockWv1 == null) {
                        throw new JeecgBootException("物料未到送检区！");
                    }
                }else{
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
                    qwStockWv.eq(BusiStockWv::getStorTypeNo, "410");
                    BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);
                    if (stockWv1 == null) {
                        throw new JeecgBootException("物料未到待检区！");
                    }
                }

            }
            String imBatchNo = "";
            for (BusiTaskIm taskIm : taskIms) {

                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getUniqueNo, taskIm.getAttr4());
                qwStockWv.eq(BusiStockWv::getStorageCode, taskIm.getSourceStorage());
                BusiStockWv stockWv1 = stockWvService.getOne(qwStockWv, false);

                if (stockWv1 == null && "1".equals(taskIm.getSongjianFlag())) {
                    continue;
                }

                if (StringUtils.isBlank(imBatchNo)) {
                    imBatchNo = taskIm.getImBatchNo();
                }
                QueryWrapper<BusiCheckLog> qw3 = new QueryWrapper<>();
                qw3.select("sum(ng_num) ng_num");
                qw3.eq("material_code", taskIm.getMaterialCode());
                qw3.eq("link_no", taskIm.getLinkNo());
                qw3.eq("link_type", taskIm.getLinkType());
                qw3.eq("link_line_item_no", taskIm.getLineItemNo());
                BusiCheckLog checkLog1 = busiCheckLogService.getOne(qw3, false);

                if (checkLog1 == null) {
                    BusiCheckLog checkLog = new BusiCheckLog();
                    checkLog.setCheckNo(generateCodeUtil.generateCode("busi_check_log", CommonConstant.TASK_TYPE_JIANYAN));
                    checkLog.setMaterialCode(taskIm.getMaterialCode());
                    checkLog.setMaterialName(taskIm.getMaterialName());
                    checkLog.setCheckNum(new BigDecimal(taskIm.getAttr2()));
                    checkLog.setNgNum(new BigDecimal("0"));
                    checkLog.setAllNum(taskIm.getTaskNum());
                    checkLog.setImNum(taskIm.getTaskNum());
                    checkLog.setBackNum(new BigDecimal("0"));
                    checkLog.setConfirmUser(userNO);
                    checkLog.setConfirmTime(new Date());
                    checkLog.setStatus("检验完成");
                    checkLog.setProduceBatchNo(taskIm.getProduceBatchNo());
                    checkLog.setImBatchNo(taskIm.getImBatchNo());
                    checkLog.setPriority(taskIm.getPriority());
                    checkLog.setLinkNo(taskIm.getLinkNo());
                    checkLog.setLinkType(taskIm.getLinkType());
                    checkLog.setLinkLineItemNo(taskIm.getLineItemNo());
                    checkLog.setSupplierCode(taskIm.getSupplierCode());
                    checkLog.setSupplierName(taskIm.getSupplierName());
                    busiCheckLogService.save(checkLog);
                }

                BigDecimal ngNumAll = checkLog1 != null ? checkLog1.getNgNum() : BigDecimal.ZERO;
                // 完成对应检验任务
                // 根据任务单号查询在线任务，更新数据
                LambdaQueryWrapper<BusiImInfo> qw2 = new LambdaQueryWrapper<>();
                qw2.eq(BusiImInfo::getImNo, taskIm.getLinkNo());
                qw2.eq(BusiImInfo::getLineItemNo, taskIm.getLinkLineItemNo());
                BusiImInfo imInfo = imInfoService.getOne(qw2);
                BigDecimal planNum = imInfo.getPlanNum();

                // 检验任务完成，开始增减对应检验库存和可用库存
                BigDecimal taskNum = taskIm.getTaskNum();
                // 更新任务完成数量
                taskIm.setCompleteNum(taskNum);
                taskIm.setOperTime(new Date());
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setNgNum(ngNumAll);
                taskImService.updateById(taskIm);

                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());

                LambdaQueryWrapper<BusiIm> qw5 = new LambdaQueryWrapper<>();
                qw5.eq(BusiIm::getImNo, imInfo.getImNo());
                BusiIm im = imService.getOne(qw5, false);
                String warehouseCode = im.getWarehouseCode();
                // 从资源使用表中释放当前占用仓位
                resourseUseService.releaseResourceBin(taskIm);

                taskIm.setSourceStorage(taskIm.getTarStorage());

                stockService.saveFkc(taskIm.getAttr4(), taskIm.getTaskNum(), taskIm.getLinkNo());

                // 计算良品和不良品数量
                BigDecimal LpCompleteNum = taskNum.subtract(ngNumAll);
                if (ngNumAll.compareTo(BigDecimal.ZERO) > 0) {
                    BusiTaskIm taskIm2 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm, taskIm2);
                    taskIm2.setStackNo("Q");
                    String unique = stockService.saveStock(imInfo, taskIm2, CommonConstant.STOCK_STATUS_BLP, ngNumAll, BigDecimal.ZERO);
                    BusiStockWv stockWv = stockWvService.getByUnique(unique).get(0);
                    taskYikuService.generateTaskYikuByStockWv(stockWv, ngNumAll, 10, taskIm, CommonConstant.TASK_TYPE_STYIKU);

                    if ("1".equals(taskIm.getIsYueku())) {

                        BusiTaskIm yueku = taskImService.getById(taskIm.getYuekuId());

                        if (yueku != null && !"0".equals(yueku.getPriority())) {
                            LambdaQueryWrapper<BusiOmInfo> qwImInfo = new LambdaQueryWrapper<>();
                            qwImInfo.eq(BusiOmInfo::getOmNo, yueku.getLinkNo());
                            qwImInfo.eq(BusiOmInfo::getLineItemNo, yueku.getLinkLineItemNo());
                            BusiOmInfo omInfo = omInfoService.getOne(qwImInfo);
                            omInfo.setPlanNum(ngNumAll);

                            // 重新生成发料任务
                            wmsGenerateTaskUtil.generateFaliaobyOmInfo(omInfo, null, null);
                        }

                    }
                }

                String stockNo = "";

                if (LpCompleteNum.compareTo(BigDecimal.ZERO) > 0) {
                    if (!"1".equals(taskIm.getIsYueku())) {
                        stockNo = stockService.saveStock(imInfo, taskIm, CommonConstant.STOCK_STATUS_LP, LpCompleteNum, LpCompleteNum);
                    } else {
                        stockNo = stockService.saveStock(imInfo, taskIm, CommonConstant.STOCK_STATUS_ZY, LpCompleteNum, LpCompleteNum);
                    }

                    LambdaQueryWrapper<BusiTaskIm> qwSj1 = new LambdaQueryWrapper<>();
                    qwSj1.eq(BusiTaskIm::getStackNo, taskIm.getStackNo());
                    qwSj1.eq(BusiTaskIm::getMaterialCode, taskIm.getMaterialCode());
                    qwSj1.le(BusiTaskIm::getCompleteNum, 0);
                    qwSj1.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                    List<BusiTaskIm> sjs1 = taskImService.list(qwSj1);
                    for (BusiTaskIm sj : sjs1) {
                        sj.setTaskNum(LpCompleteNum);
                        sj.setAttr4(stockNo);
                        sj.setSourceType(taskIm.getTarType());
                        sj.setSourceStorage(taskIm.getTarStorage());
                        taskImService.updateById(sj);
                    }
                }

                // 查询一下当前收货编号物料件号下是否有未完成的检验任务，没有的话改变库存为良品
                int jyTaskNum = taskImService.getCountJyTaskNum(taskIm.getLinkNo(), taskIm.getMaterialCode());
                if (jyTaskNum == 0) {
                    wmsStockUtil.updateJyStock2LP(taskIm.getLinkNo(), taskIm.getMaterialCode());
                }
            }
        } else if (CommonConstant.TASK_TYPE_FALIAO_ONE.equals(listType)) { // 发料任务完成
//           发料完成
            log.info("pda请求参数:{}", apiEntity);
            String userNo = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String linkType = apiEntity.getQuery03();
            String taskNo = apiEntity.getQuery04();
            String stackNo = apiEntity.getQuery05();
            String sStackNo = "";
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);

            if (containerType == null) {
                throw new JeecgBootException("S018(36):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            stackNo = containerType.getContainerNo();

            // 找到当前发料任务 更新数据
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo, linkNo);
            qwTaskIm.eq(BusiTaskIm::getLinkType, linkType);
            qwTaskIm.eq(BusiTaskIm::getTaskNo, taskNo);
            if (StringUtils.isNotEmpty(userNo)) {
                qwTaskIm.eq(BusiTaskIm::getOperUser, userNo);
            }
            BusiTaskIm taskIm = taskImService.getOne(qwTaskIm, false);
            sStackNo = taskIm.getStackNo();
            BigDecimal stackNum = stockService.getSumStockNumByStackNo(null, null, stackNo);
            if (stackNum == null) {
                stackNum = BigDecimal.ZERO;
            }
            if(stackNum.compareTo(taskIm.getTaskNum()) != 0 || !sStackNo.equals(stackNo)){
                if (wmsStockUtil.isExist(stackNo,null)){
                    throw new JeecgBootException("S018(37):该托盘已被占用，请更换其他空托盘");
                }
            }
            if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) == 0) {
                throw new JeecgBootException("S018(39):当前任务发料已完成");
            }

            boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
            if (stockFlag) {
                throw new JeecgBootException("S018(40):该托盘库存已被冻结，请联系账务部解冻后进行操作");
            }

            LambdaQueryWrapper<BusiUnnormal> qwUnn = new LambdaQueryWrapper<>();
            qwUnn.eq(BusiUnnormal::getLinkNo, taskIm.getLinkNo());
            qwUnn.eq(BusiUnnormal::getLinkLineItemNo, taskIm.getLineItemNo());
            qwUnn.eq(BusiUnnormal::getUnnarmalDesc, CommonConstant.UNNORMAL_NAME);
            qwUnn.eq(BusiUnnormal::getActStatus, "审批中");
            int count = unnormalService.count(qwUnn);
            if (count > 0) {
                throw new JeecgBootException("S018(41):异常任务未审批处理，请等待管理员处理异常");
            }

            BaseGoods materialCode = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());
            String hcType = StringUtils.isBlank(materialCode.getHcType()) ? "" : materialCode.getHcType();
            List<String> list = Arrays.asList(hcType.split(","));
            if (CollectionUtils.isNotEmpty(list)) {
                LambdaQueryWrapper<BusiStockWv> qwStockWv1 = new LambdaQueryWrapper<>();
                qwStockWv1.eq(BusiStockWv::getStackNo, stackNo);
                qwStockWv1.in(BusiStockWv::getMaterialCode, list);
                qwStockWv1.gt(BusiStockWv::getStockNum, 0);
                int count2 = stockWvService.count(qwStockWv1);
                if (count2 > 0) {
                    throw new JeecgBootException("S018(42):互斥物料不能组托");
                }
            }

            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
                qwStockWv.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
                qwStockWv.ne(BusiStockWv::getProduceBatchNo, taskIm.getProduceBatchNo());
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                int count1 = stockWvService.count(qwStockWv);
                if (count1 > 0) {
                    throw new JeecgBootException("S018(43):不同批次不能组托，请将该物料交付后进行操作");
                }
            }
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
            qwTaskIm3.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
            qwTaskIm3.eq(BusiTaskIm::getStackNo, stackNo);
            qwTaskIm3.eq(BusiTaskIm::getTaskType, taskIm.getTaskType());
            qwTaskIm3.gt(BusiTaskIm::getCompleteNum, 0);
            List<BusiTaskIm> list2 = taskImService.list(qwTaskIm3);
            for (BusiTaskIm busiTaskIm : list2) {
                busiTaskIm.setIsZd("1");
                taskImService.updateById(busiTaskIm);
            }
            if (!CollectionUtils.isEmpty(list2)) {
                taskIm.setIsZd("1");
            }
            // 这里不改变任务状态
            taskIm.setCompleteNum(taskIm.getTaskNum());
            taskIm.setOperTime(new Date());
            taskIm.setStackNo(stackNo);
            // 更新托盘状态为已使用
            containerType.setIsUse("1");
            containerTypeService.updateById(containerType);
            // 发料任务拣货完成更新对应领用任务完成
            BusiOm om = omService.getByOmNo(taskIm.getLinkNo());
            if (om != null && StringUtils.isNotBlank(om.getPlanId())) {
                LambdaUpdateWrapper<OtLyTask> upLy = new LambdaUpdateWrapper<>();
                upLy.eq(OtLyTask::getTaskNo, om.getPlanId());
                upLy.set(OtLyTask::getStatus, TASK_DAYPLAN_STATUS_YWC);
                otLyTaskService.update(upLy);
            }
            // 生成工时资源使用表
            resourseUseService.generateResourse(taskIm.getWarehouseCode(), taskIm.getTaskNo(), taskIm.getOperUser());
            // 当前
            BusiTaskIm taskIm1 = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm, taskIm1);
            taskIm1.setTarStorage(taskIm.getOperUser());
            taskIm1.setTarType(taskIm.getSourceType());
            BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getTaskNum(), taskIm.getLinkNo());
            taskIm1.setTarStorage(userNo);
            String stockNo = stockService.saveStock(null, taskIm1, stockWv.getStorageType(), taskIm.getTaskNum(), taskIm.getTaskNum());
            taskIm.setAttr4(stockNo);
            taskImService.updateById(taskIm);
            // 发料拣货完成将此托盘上的其他任务完成
            String sourceStackNo = taskIm.getSourceStackNo();
            int i = stockWvService.getCountByStackNo(sourceStackNo);
            if (taskIm.getStackNo().equals(taskIm.getSourceStackNo()) || i == 0){
                List<BusiTaskIm> gws = taskImService.lambdaQuery().eq(BusiTaskIm::getStackNo, sourceStackNo)
                        .in(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA, TASK_TYPE_PEISONG).list();
                if (gws != null && !gws.isEmpty()) {
                    for (BusiTaskIm gw : gws) {
                        gw.setTaskStatus(TASK_STATUS_YWC);
                    }
                    taskImService.updateBatchById(gws);
                }
            }
            return taskImHisService.getPrintMap(taskIm);
        } else if (CommonConstant.TASK_TYPE_FALIAO_FULFIL.equals(listType)) {// 发料任务完成
            //  发料完成 添加目标点库存
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String linkType = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            String isFG = apiEntity.getQuery05();
            String binNo = apiEntity.getQuery06();
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);

            if (containerType == null) {
                throw new JeecgBootException("S018(44):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            stackNo = containerType.getContainerNo();
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo, linkNo);
            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
            if (StringUtils.isNotEmpty(userNO)) {
                qwTaskIm.eq(BusiTaskIm::getOperUser, userNO);
            }
            qwTaskIm.eq(BusiTaskIm::getStackNo, stackNo);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);

            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                qwTaskIm.gt(BusiTaskIm::getCompleteNum, 0);
            }
            List<BusiTaskIm> taskIms = taskImService.list(qwTaskIm);

            if (taskIms == null || taskIms.size() == 0) {
                return "任务已完成";
            }

            BaseBin bin = binService.getByBinNoOrRfid(binNo);

            if (bin == null) {
                throw new JeecgBootException("S018(45):仓位不存在");
            }
            String hisId1 = "";
            Map<String, List<BusiTaskIm>> materialCodeMap = taskIms.stream().collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode, Collectors.toList()));

            boolean flag = false;
            String storTypeNo = "";
            int logicStorTypeIs = 0;
            // 开始检查
            for (Map.Entry<String, List<BusiTaskIm>> entry : materialCodeMap.entrySet()) {
                BusiTaskIm taskIm = entry.getValue().get(0);
                // 查询对应物料运输信息中的固定储位
                storTypeNo = bin.getGoodsStorTypeNo();
                ConfStorType currentConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), storTypeNo, null, null, null, null, null, null, null, null);
                if (currentConfStockTye == null) {
                    throw new JeecgBootException(String.format("S018(46):未找到当前任务的存储类型:%s",storTypeNo));
                }
                if ("1".equals(isFG)) {
                    String chkGrBin = currentConfStockTye.getChkGrBin();
                    if ("1".equals(chkGrBin)) {
                        throw new JeecgBootException("S018(47):配送区域与系统不符，不允许覆盖");
                    }
                    flag = true;
                }
                taskIm.setTarType(bin.getGoodsStorTypeNo());
                taskIm.setTarStorage(bin.getBinNo());
                logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();

                BaseGoods goods = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());
                String sourceStock = currentConfStockTye.getStockType();
                Date endTime = taskIm.getApproTime();
                int diffHour = DateUtil.diffHour(now(), endTime);
                LambdaQueryWrapper<BaseYukuConf> qwYueku = new LambdaQueryWrapper<>();
                qwYueku.ge(BaseYukuConf::getMaxTime, diffHour);
                qwYueku.le(BaseYukuConf::getMinTime, diffHour);
                BaseYukuConf yukuConf = yukuConfService.getOne(qwYueku, false);
                String priority = taskIm.getPriority();
                if (yukuConf != null) {
                    priority = yukuConf.getPriority();
                }
                if (logicStorTypeIs == 1) {
                    // 获取存储类型方法
                    String tarStorType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm.getTaskType(), goods.getGoodsType(), sourceStock, priority, taskIm.getLinkType());
                    ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), tarStorType, null, null, null, null, null, null, null, null);
                    if (tarConfStockTye == null) {
                        throw new JeecgBootException(String.format("S018(48):%s:%s:%s:%s:%s:%s:未找到标识点存储类型",taskIm.getWarehouseCode(),taskIm.getTaskType(),goods.getGoodsType(),sourceStock,priority,taskIm.getLinkType()));
                    }
                }
            }
            String storageType = "";
            // 检查结束，更新任务
            for (Map.Entry<String, List<BusiTaskIm>> entry : materialCodeMap.entrySet()) {
                BusiTaskIm taskIm1 = null;
                BigDecimal taskNum = BigDecimal.ZERO;
                List<BusiTaskIm> value = entry.getValue();
                // 更新任务状态为完成
                for (BusiTaskIm taskIm : entry.getValue()) {
                    taskNum = taskNum.add(taskIm.getTaskNum());
                    if (flag) {
                        //Add jiangsong
                        if(StringUtil.isEmpty(binNoMap.get(apiEntity.getQuery04()))) {
                            unnormalService.generateUnnormal(taskIm);
                        }
                    }
                    taskIm.setOperTime(new Date());
                    taskIm.setTaskStatus(TASK_STATUS_YWC);
                    taskImService.updateById(taskIm);

                    // 判断一下当前出库单的任务是否全部完成 更新一下出库状态
                    wmsGenerateTaskUtil.completeOmInfo(taskIm);

                    if (taskIm1 == null) {
                        taskIm1 = new BusiTaskIm();
                        BeanUtils.copyProperties(taskIm, taskIm1);
                    }
                    // 从资源使用表中释放当前占用仓位
                    resourseUseService.releaseResourceBin(taskIm);

                    BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getTaskNum(), taskIm.getLinkNo());
                    if (StringUtils.isBlank(storageType)){
                        storageType = stockWv.getStorageType();
                    }
                }
                // 这里合并相同物料相同托盘的发料任务生成翻包任务
                if (taskIm1 != null) {
                    taskIm1.setTaskNum(taskNum);
                    taskIm1.setCompleteNum(taskNum);
                    // 插入历史任务
                    String hisId = taskImHisService.saveTaskImHis(taskIm1, taskIm1.getCompleteNum());
                    hisId1 = hisId;

                    String stockNo = stockService.saveStock(null, taskIm1, storageType, taskIm1.getCompleteNum(), taskIm1.getCompleteNum());

                    // 任务完成时生成确认收货单
                    shouhuoConfirmService.generateShouConfirm(hisId, "");
                    LambdaUpdateWrapper<BusiTaskIm> qwTaskIm1 = new LambdaUpdateWrapper<>();
                    qwTaskIm1.eq(BusiTaskIm::getTaskNo, taskIm1.getTaskNo());
                    qwTaskIm1.set(BusiTaskIm::getAttr3, stockNo);
                    taskImService.update(qwTaskIm1);

                    List<String> ids = value.stream().map(BusiTaskIm::getId).collect(Collectors.toList());
                    LambdaQueryWrapper<BusiImBox> qwImBox = new LambdaQueryWrapper<>();
                    qwImBox.in(BusiImBox::getInfoId,ids);
                    List<BusiImBox> boxs = busiImBoxService.list(qwImBox);
                    if (boxs != null && !boxs.isEmpty()) {
                        String boxIds = "";
                        // 循环生成下一任务
                        for (BusiImBox box : boxs) {
                            if (StringUtils.isBlank(boxIds)) {
                                boxIds = box.getId();
                            }else{
                                boxIds = boxIds + "," + box.getId();
                            }
                        }
                        BusiTaskImHis byId = taskImHisService.getById(hisId1);
                        byId.setAttr9(boxIds);
                        taskImHisService.updateById(byId);
                    }
                    // 获取下一个存储类型判断是否要继续生成在线任务
                    if (logicStorTypeIs == 1) {
                        BaseGoodsTransportStor trans = wmsGoodsUtil.getGoodsTrans(taskIm1.getWarehouseCode(), taskIm1.getMaterialCode(), taskIm1.getSupplierCode(), taskIm1.getTarType());
                        if (trans != null && (BUSI_DEFAULT_STATUS_1.equals(trans.getBarCode()) && CommonConstant.BASE_YBZ.equals(trans.getTransportName1()))) {
                            // 通过库存移库
                            List<BusiTaskYiku> yikus = taskYikuService.generateTaskYikuByUniqueNo1(boxs, listType, stackNo, taskIm1.getTarStorage());
                            for (BusiTaskYiku busiTaskYiku : yikus) {
                                // 循环完成移库任务
                                stockService.yikuUpdateStock(busiTaskYiku.getId(), "");
                                stockService.fulfilYiku(busiTaskYiku.getId(), "");
                            }
                            // 循环生成下一任务
                            for (BusiImBox box : boxs) {
                                List<BusiStockWv> list = stockWvService.getByStackNo(box.getWarehouseCode(), box.getStackNo(),"");
                                if (list == null || list.isEmpty()){
                                    box.setAttr1("库存不存在！");
                                    busiImBoxService.updateById(box);
                                    continue;
                                }
                                BusiStockWv stockWv = list.get(0);
                                taskIm1.setAttr5(hisId);
                                taskIm1.setAttr4(stockWv.getUniqueNo());
                                taskIm1.setTaskNum(box.getBoxNum());
                                taskIm1.setCompleteNum(box.getBoxNum());
                                taskIm1.setStackNo(stockWv.getStackNo());
                                taskIm1.setSourceStackNo(taskIm1.getStackNo());
                                // 生成下一个任务
                                BusiTaskIm newTaskIm = taskImService.generateTaskOm(taskIm1);
                                if (newTaskIm.getTaskType().equals(CommonConstant.TASK_TYPE_FANBAO)) {
                                    newTaskIm.setTarType(newTaskIm.getSourceType());
                                    newTaskIm.setTarStorage(newTaskIm.getSourceStorage());
                                }
                                taskImService.updateById(newTaskIm);
                                // 生成仓位资源使用表
                                resourseUseService.generateResourceBin(newTaskIm);
                                // 生成盛具计划
                                resourcePlanService.generateStackPlan(newTaskIm);
                                // 生成任务工时计划
                                resourcePlanService.generateWorkPlan(newTaskIm);
                                // 生成仓位计划
                                resourcePlanService.generateBinPlan(newTaskIm);
                            }
                        }else {
                            taskIm1.setAttr5(hisId);
                            taskIm1.setAttr4(stockNo);
                            // 生成下一个任务
                            BusiTaskIm newTaskIm = taskImService.generateTaskOm(taskIm1);
                            if (newTaskIm.getTaskType().equals(CommonConstant.TASK_TYPE_FANBAO)) {
                                newTaskIm.setTarType(newTaskIm.getSourceType());
                                newTaskIm.setTarStorage(newTaskIm.getSourceStorage());
                            }
                            taskImService.updateById(newTaskIm);
                            // 生成仓位资源使用表
                            resourseUseService.generateResourceBin(newTaskIm);
                            // 生成盛具计划
                            resourcePlanService.generateStackPlan(newTaskIm);
                            // 生成任务工时计划
                            resourcePlanService.generateWorkPlan(newTaskIm);
                            // 生成仓位计划
                            resourcePlanService.generateBinPlan(newTaskIm);

                        }
                    }
                }
            }
            return taskImHisService.getPrintMap(hisId1, "0");
        } else if (CommonConstant.TASK_TYPE_SPSTL.equals(listType)) { // SPS投料任务完成
            //  SPS投料任务完成
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String binNo = apiEntity.getQuery04();
            String dayPlanId = apiEntity.getQuery05();

            BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
            BusiDayPlan plan = dayPlanService.getById(dayPlanId);
            BaseBin bin = binService.getByBinNoOrRfid(binNo);
            if (bin == null) {
                throw new JeecgBootException("S018(49):仓位不存在！");
            }
            if (taskIm == null) {
                throw new JeecgBootException("S018(50):任务不存在！");
            }
            if (plan == null) {
                throw new JeecgBootException("S018(51):计划不存在！");
            }
            String binNo1 = bin.getBinNo();
            String binNo2 = plan.getStaCode();
            if (!binNo1.equals(binNo2)) {
                throw new JeecgBootException("S018(52):目标仓位错误！");
            }
            taskIm.setTarType(bin.getGoodsStorTypeNo());
            taskIm.setTarStorage(bin.getBinNo());
            BigDecimal taskNum = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());
            BigDecimal unpackNum = new BigDecimal(StringUtils.isNotBlank(plan.getUnpackNum()) ? plan.getUnpackNum() : "0");
            BigDecimal planNum = new BigDecimal(plan.getNum());
            BigDecimal num = planNum.subtract(unpackNum);

            BigDecimal stockNum = BigDecimal.ZERO;
            if (taskNum.compareTo(num) >= 0) {
                if (taskNum.compareTo(num) == 0) {
                    taskIm.setTaskStatus(TASK_STATUS_YWC);
                }
                taskIm.setCompleteNum(taskIm.getCompleteNum().add(num));
                plan.setUnpackNum(unpackNum.add(num).intValue() + "");
                plan.setOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                String hisId = taskImHisService.saveTaskImHis(taskIm, num);
                stockNum = num;
            } else {
                taskIm.setCompleteNum(taskIm.getCompleteNum().add(taskNum));
                plan.setUnpackNum(unpackNum.add(taskNum).intValue() + "");
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                // 从资源使用表中释放当前占用仓位
                resourseUseService.releaseResourceBin(taskIm);
                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskNum);
                stockNum = taskNum;
            }
            dayPlanService.updateById(plan);
            taskImService.updateById(taskIm);

            stockService.saveFkc(taskIm.getAttr4(), stockNum, taskIm.getLinkNo());

            taskIm.setStackNo(binNo1);
            // 库存变动
            String stockNo = stockService.saveStock(null, taskIm, STOCK_STATUS_DFJ, stockNum, stockNum);
        } else if (CommonConstant.TASK_TYPE_FANBAO_STACK_ADD.equals(listType)) { // 翻包任务 添加盛具资源使用
            //  翻包任务 添加盛具资源使用
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String linkType = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            Map<String, String> map = new HashMap<String, String>();
            // 先查询盛具信息
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);

            if (containerType == null) {
                throw new JeecgBootException("S018(53):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            if ("0".equals(containerType.getIsActive())) {
                throw new JeecgBootException("S018(54):盛具未启用");
            }

            LambdaQueryWrapper<BusiResourseUse> qwResUse = new LambdaQueryWrapper<>();
            qwResUse.eq(BusiResourseUse::getResourceType, containerType.getContainerType());
            qwResUse.eq(BusiResourseUse::getResourseNo, containerType.getContainerNo());
            qwResUse.isNull(BusiResourseUse::getLinkLineItemNo);
            BusiResourseUse use = resourseUseService.getOne(qwResUse, false);
            if (use != null) {
                throw new JeecgBootException(String.format("S018(55):%s盛具已收取",use.getAttr1()));
            }

            stackNo = containerType.getContainerNo();
            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                BigDecimal stackNum = stockService.getSumStockNumByStackNo(null, STOCK_STATUS_ZY, stackNo);
                if (stackNum != null && stackNum.compareTo(BigDecimal.ZERO) > 0) {
                    throw new JeecgBootException("S018(56):该盛具上占用库存，请更换使用空盛具！");
                }
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                qwTaskIm.eq(BusiTaskIm::getStackNo, stackNo);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                int count = taskImService.count(qwTaskIm);
                if (count > 0) {
                    throw new JeecgBootException("S018(57):有集配任务未完成");
                }
            }
            String resType = containerType.getContainerType();
            if ("no".equals(taskTypeCheck)) {
                // 用扫描盛具类型对应任务的物料仓位运输盛具判断是否需要这种盛具
                List<BusiResourcePlan> resourcePlans = resourcePlanService.getPlanByLinkNo(linkNo, userNO, resType, null);
                if (CollectionUtils.isEmpty(resourcePlans)) {
                    throw new JeecgBootException("S018(58):所取盛具类型与系统要求不符，请仔细检查");
                }
                // 查询当前出库单下的所有翻包任务数量用总数量计算所需盛具
                BusiResourcePlan resourcePlan = resourcePlans.get(0);
                BigDecimal planNum = resourcePlan.getPlanNum();
                LambdaQueryWrapper<BusiResourseUse> qwResUse2 = new LambdaQueryWrapper<>();
                qwResUse2.eq(BusiResourseUse::getLinkNo, linkNo);
                qwResUse2.isNull(BusiResourseUse::getLinkLineItemNo);
                qwResUse2.eq(BusiResourseUse::getAttr1, userNO);
                qwResUse2.eq(BusiResourseUse::getResourceType, resType);
                int count = resourseUseService.count(qwResUse2);
                if (planNum.intValue() <= count) {
                    throw new JeecgBootException("S018(59):盛具已取完！");
                }
            }
            containerType.setIsUse("1");
            containerTypeService.updateById(containerType);
            LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
            qwCon.eq(BaseContainer::getContainerType, containerType.getContainerType());
            BaseContainer con = containerService.getOne(qwCon, false);
            map.put("query01", con.getStorageArea());
            map.put("query02", containerType.getContainerType());
            map.put("query03", "1");
            // 插入盛具资源使用
            BusiResourseUse resourseUse = new BusiResourseUse();
            resourseUse.setResourseNo(containerType.getContainerNo());
            resourseUse.setResourceType(containerType.getContainerType());
            resourseUse.setBeginTime(new Date());
            resourseUse.setUseNum(BigDecimal.ONE);
            resourseUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
            resourseUse.setLinkNo(linkNo);
            resourseUse.setLinkType(linkType);
            resourseUse.setAttr1(userNO);
            resourseUseService.save(resourseUse);
            return map;
        } else if (CommonConstant.TASK_TYPE_FANBAO_STACK_FULFIL.equals(listType)) { // 翻包任务完成任务
            //  翻包完成 修改库存
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String linkType = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            String fbNum = apiEntity.getQuery05();
            if (StringUtils.isBlank(fbNum) || new BigDecimal(fbNum).compareTo(BigDecimal.ZERO) <= 0) {
                throw new JeecgBootException("S018(60):翻包数量不能为0！");
            }
            // 检验当前盛具是否是本次任务收的
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
            if (containerType == null) {
                throw new JeecgBootException("S018(61):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            stackNo = containerType.getContainerNo();
            LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
            qwRes.eq(BusiResourseUse::getResourseNo, containerType.getContainerNo());
            qwRes.eq(BusiResourseUse::getLinkNo, linkNo);
            qwRes.isNull(BusiResourseUse::getLinkLineItemNo);
            BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
            if (resourceUse == null) {
                throw new JeecgBootException("S018(62):未收当前盛具，请重新扫描盛具RFID");
            }else{
                String attr1 = StringUtils.isNotBlank(resourceUse.getAttr1()) ? resourceUse.getAttr1() : "";
                userNO = StringUtils.isNotBlank(userNO) ? userNO : "";
                if (!attr1.equals(userNO)){
                    throw new JeecgBootException(String.format("S018(63):此盛具是用户：%s收取的！",attr1));
                }
            }
            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            String fanbaoCheckTime = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, "fanbao_check_time");
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
                qwTaskIm.eq(BusiTaskIm::getStackNo, stackNo);
                qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                int count = taskImService.count(qwTaskIm);
                if (count > 0) {
                    throw new JeecgBootException("S018(64):已生成集配");
                }
            }
            // 拿到当前翻包任务
            LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiTaskIm::getTaskNo, taskNo);
            qwIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            if (StringUtils.isNotEmpty(userNO)) {
                qwIm.eq(BusiTaskIm::getOperUser, userNO);
            }
            BusiTaskIm taskIm = taskImService.getOne(qwIm, false);
            if (taskIm == null) {
                throw new JeecgBootException("S018(65):扫描的托盘不存在于系统，请联系管理人员确认");
            }
            List<BusiStockWv> list = stockWvService.getByStackNo(stackNo, null);
            if (list != null && !list.isEmpty()){
                BusiStockWv stockWv = list.get(0);
                if (!stockWv.getMaterialCode().equals(taskIm.getMaterialCode())){
                    throw new JeecgBootException(String.format("S018(66):不同件号不能装载同一盛具,装载件号:",stockWv.getMaterialCode()));
                }
                if (!stockWv.getImBatchNo().equals(taskIm.getImBatchNo())){
                    throw new JeecgBootException(String.format("S018(67):不同件号不能装载同一盛具,装载批次:",stockWv.getImBatchNo()));
                }
                if (!stockWv.getProduceBatchNo().equals(taskIm.getProduceBatchNo())){
                    throw new JeecgBootException(String.format("S018(68):不同批次不能装载同一盛具,装载批次:",stockWv.getProduceBatchNo()));
                }
            }
            BaseGoodsTransportStor transportStor1 = wmsGoodsUtil.getGoodsTrans(taskIm.getWarehouseCode(), taskIm.getMaterialCode(), taskIm.getSupplierCode(), taskIm.getTarType());
            String transportName1 = transportStor1.getTransportName1();
            if ("no".equals(taskTypeCheck)) {
                if (!transportName1.equals(containerType.getContainerType())) {
                    throw new JeecgBootException("S018(69):盛具类型错误");
                }
            }
            // 查询一下当前托盘收货编号是否有检验任务有的话就让等待
            LambdaQueryWrapper<BusiTaskIm> qwTask1 = new LambdaQueryWrapper<>();
            qwTask1.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
            qwTask1.eq(BusiTaskIm::getStackNo, taskIm.getStackNo());
            qwTask1.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIANYAN);
            qwTask1.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            int count1 = taskImService.count(qwTask1);
            if (count1 > 0) {
                throw new JeecgBootException("S018(70):请等待检验完成！");
            }
            boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
            if (stockFlag) {
                throw new JeecgBootException("S018(71):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
            }
            long nowTime = System.currentTimeMillis();
            if ("yes".equals(fanbaoCheckTime)) {
                BigDecimal standardHour = taskIm.getStandardHour() != null ? taskIm.getStandardHour() : BigDecimal.ONE;
                BigDecimal divide = new BigDecimal(fbNum).divide(standardHour,BigDecimal.ROUND_UP, RoundingMode.UP);
                String defaultUnit = wmsBuisUtil.getDefaultUnit(taskIm.getWarehouseCode());
                if (StringUtils.isBlank(defaultUnit)) {
                    defaultUnit = DATE_UNIT_MM;
                }
                if (redisUtil.hasKey(userNO + TASK_TYPE_FANBAO_STACK_FULFIL)) {
                    long preTime = (long) redisUtil.get(userNO + TASK_TYPE_FANBAO_STACK_FULFIL);
                    long dateTime = 0;
                    if (DATE_UNIT_MM.equals(defaultUnit)) {
                        dateTime = DateUtil.addMinutes(new Date(preTime), divide.intValue()).getTime();
                    } else {
                        dateTime = DateUtil.addSeconds(new Date(preTime), divide.intValue()).getTime();
                    }
                    if (dateTime <= nowTime) {
                        redisUtil.set(userNO + TASK_TYPE_FANBAO_STACK_FULFIL, nowTime, divide.intValue());
                    } else {
                        throw new JeecgBootException("S018(72):等待时间不足！");
                    }
                } else {
                    redisUtil.set(userNO + TASK_TYPE_FANBAO_STACK_FULFIL, nowTime, divide.intValue());
                }
            }
            // 更新盛具使用信息
            BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;
            // 更新任务状态
            taskIm.setCompleteNum(completeNum.add(new BigDecimal(fbNum)));
            if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
                taskIm.setOperTime(new Date());
                taskIm.setOperUser(userNO);
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
                if (TASK_STATUS_YWC.equals(taskIm.getTaskStatus())) {
                    // 翻包任务完成的时候查询当前任务托盘是否还有未完成的翻包任务，没有的话就发起一个托盘盛具回空任务
                    taskShangjuService.generateShangjuhuikong(taskIm);
                }
            }
            taskImService.updateById(taskIm);
            BusiTaskIm taskImHis = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm, taskImHis);
            taskImHis.setCompleteNum(new BigDecimal(fbNum));
            taskImHis.setTaskStatus(TASK_STATUS_YWC);
            BusiTaskIm newTaskIm;
            synchronized (this) {
                newTaskIm = taskImService.fulfilTask(taskImHis, stackNo);
            }
            String hisId1 = "";
            String isPrint = "";
            if (newTaskIm != null) {
                hisId1 = newTaskIm.getAttr5();
            } else {
                hisId1 = taskImHis.getAttr5();
                isPrint = "0";
            }
            return taskImHisService.getPrintMap(hisId1, isPrint);
        } else if (CommonConstant.TASK_TYPE_GENERATE.equals(listType)) { // 生成下一任务
            //  翻包完成 修改库存
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String hisId = apiEntity.getQuery02();

            BusiTaskImHis taskImHis = taskImHisService.getById(hisId);
            BigDecimal stackNum = stockService.getSumStockNumByStackNo(null, STOCK_STATUS_ZY, taskImHis.getStackNo());
            taskImHis.setTaskNum(stackNum);
            taskImHis.setCompleteNum(stackNum);
            // 生成下一个任务
            taskImHis.setAttr5(hisId);
            LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
            qwRes.eq(BusiResourseUse::getResourseNo, taskImHis.getStackNo());
            qwRes.eq(BusiResourseUse::getLinkNo, taskImHis.getLinkNo());
            qwRes.isNull(BusiResourseUse::getLinkLineItemNo);
            qwRes.eq(BusiResourseUse::getAttr1, userNO);
            BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
            if (resourceUse != null) {
                // 更新盛具使用信息
                resourceUse.setLinkLineItemNo(taskImHis.getLineItemNo());
                resourseUseService.updateById(resourceUse);
            }
            BusiTaskIm taskIm = new BusiTaskIm();
            BeanUtils.copyProperties(taskImHis, taskIm);

            BusiTaskIm newTaskIm = taskImService.generateTaskOm(taskIm);
            // 生成仓位资源使用表
            resourseUseService.generateResourceBin(newTaskIm);
            // 生成盛具计划
//            resourcePlanService.generateStackPlan(newTaskIm);
            // 生成任务工时计划
            resourcePlanService.generateWorkPlan(newTaskIm);
            // 生成仓位计划
            resourcePlanService.generateBinPlan(newTaskIm);
            return taskImHisService.getPrintMap(hisId);
        } else if (CommonConstant.TASK_TYPE_JIPEI_STACK_ONE.equals(listType)) { // 集配任务 取盛具
            //  集配任务 取盛具
            log.info("pda请求参数:{}", apiEntity);
            String userNo = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String stackNo = apiEntity.getQuery02();
            BaseContainerType con = wmsContainerUtil.getByStackNo(stackNo);
            if (con == null) {
                throw new JeecgBootException("S018(73):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            String containerNo = con.getContainerNo();

            LambdaQueryWrapper<BusiTaskIm> qwTask2 = new LambdaQueryWrapper<>();
            qwTask2.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            qwTask2.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIPEI);
            qwTask2.eq(BusiTaskIm::getStackNo, containerNo);
            qwTask2.eq(BusiTaskIm::getOperUser, userNo);
            int i = taskImService.count(qwTask2);

            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIPEI);
            qwTask.eq(BusiTaskIm::getStackNo, containerNo);
            if ("no".equals(taskTypeCheck)) {
                if (i == 0) {
                    qwTask.eq(BusiTaskIm::getOperUser, userNo);
                }
            }
            List<BusiTaskIm> taskIms = taskImService.list(qwTask);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }
            if ("no".equals(taskTypeCheck)) {
                if (taskIms == null || taskIms.size() == 0) {
                    throw new JeecgBootException("S018(74):扫描的托盘不存在于系统，请联系管理人员确认");
                } else {
                    for (BusiTaskIm taskIm : taskIms) {
                        if (taskIm.getCompleteNum().compareTo(BigDecimal.ZERO) > 0) {
                            throw new JeecgBootException("S018(75):已取盛具未交付");
                        }
                    }
                }
            }
            List<BusiStockWv> list = stockWvService.getByStackNo(containerNo, STOCK_STATUS_LP);
            Map<String, List<BusiStockWv>> listMap = list.stream().collect(Collectors.groupingBy(BusiStockWv::getMaterialCode, Collectors.toList()));

            for (BusiTaskIm taskIm : taskIms) {
                // 查询一下当前托盘收货编号是否有检验任务有的话就更新仓位信息
                LambdaQueryWrapper<BusiTaskIm> qwTask1 = new LambdaQueryWrapper<>();
                qwTask1.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
                qwTask1.eq(BusiTaskIm::getStackNo, taskIm.getStackNo());
                qwTask1.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIANYAN);
                qwTask1.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                int count1 = taskImService.count(qwTask1);
                if (count1 > 0) {
                    throw new JeecgBootException("S018(76):请等待检验完成！");
                }
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(77):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
            }
            boolean flag1 = false;
            for (BusiTaskIm taskIm : taskIms) {
                List<BusiStockWv> stockWvs = listMap.get(taskIm.getMaterialCode());
                if (stockWvs != null && !stockWvs.isEmpty()) {
                    BaseGoods goods = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());
                    if (!BASE_GOODS_PROPERTY_TYPE_ZTFH.equals(goods.getGoodsProperty())) {
                        for (BusiStockWv stockWv : stockWvs) {
                            Integer count = taskYikuService.lambdaQuery().eq(BusiTaskYiku::getTaskType, TASK_TYPE_STYIKU)
                                    .eq(BusiTaskYiku::getTaskStatus, TASK_STATUS_WWC)
                                    .eq(BusiTaskYiku::getStackNo, stockWv.getStackNo())
                                    .eq(BusiTaskYiku::getMaterialCode, stockWv.getMaterialCode())
                                    .eq(BusiTaskYiku::getImBatchNo, stockWv.getImBatchNo())
                                    .eq(BusiTaskYiku::getProduceBatchNo, stockWv.getProduceBatchNo()).count();
                            if (count == 0) {
                                taskYikuService.generateTaskYikuByStock(stockWv);
                            }
                        }
                        flag1 = true;
                    }
                }
            }
            if (flag1) {
                throw new JeecgBootException("S018(78):请先拆托");
            }

            for (BusiTaskIm taskIm : taskIms) {
                // 这里不改变任务状态
                BigDecimal completeNum = taskIm.getTaskNum();
                String warehouseCode = taskIm.getWarehouseCode();
                // 生成工时资源使用表
                resourseUseService.generateResourse(warehouseCode, taskIm.getTaskNo(), taskIm.getOperUser());
                String stockNo = null;
                if ("no".equals(taskTypeCheck)) {
                    stockNo = stockService.stockYD1(taskIm, taskIm.getLinkNo(), null);
                } else {
                    // 插入正负库存，
                    BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getCompleteNum(), taskIm.getLinkNo());

                    BusiTaskIm taskIm1 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm, taskIm1);

                    taskIm1.setTarStorage(userNo);
                    stockNo = stockService.saveStock(null, taskIm1, stockWv.getStorageType(), completeNum, completeNum);

                }
                taskIm.setCompleteNum(completeNum);
                taskIm.setAttr4(stockNo);
                taskIm.setOperUser(userNo);
                taskImService.updateById(taskIm);
            }
        } else if (CommonConstant.TASK_TYPE_JIPEI_STACK_FULFIL.equals(listType)) { // 集配任务完成
            //  集配任务完成 添加目标点库存
            log.info("pda请求参数:{}", apiEntity);
            String binNo = apiEntity.getQuery03();
            String reviewNum = apiEntity.getQuery04();
            String isFG = apiEntity.getQuery05();
            String taskNo = apiEntity.getQuery07();
            boolean flag = false;
            BusiTaskIm taskImJp = taskImService.getByTaskNo(taskNo);
            String stackNo = taskImJp.getStackNo();
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_JIPEI);
            qwTask.gt(BusiTaskIm::getCompleteNum, 0);
            qwTask.eq(BusiTaskIm::getStackNo, stackNo);
            if ("api".equals(apiEntity.getUserNO())) {
                qwTask.eq(BusiTaskIm::getTaskNo, taskNo);
            }
            List<BusiTaskIm> taskIms = taskImService.list(qwTask);
            if (taskIms == null || taskIms.size() == 0) {
                throw new JeecgBootException("S018(79):扫描的托盘不存在于系统，请联系管理人员确认");
            }
            BaseBin bin = binService.getByBinNoOrRfid(binNo);
            if (bin == null) {
                throw new JeecgBootException("S018(80):仓位不存在");
            }

            String taskTypeCheck = sysDictService.queryDictTextByKey(DICT_TASK_TYPE_CHECK, DICT_TASK_TYPE_CHECK_KEY);
            if (StringUtils.isBlank(taskTypeCheck)) {
                taskTypeCheck = CommonConstant.TASK_TYPE_CHECK;
            }

            ConfStorType currentConfStockTye = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), taskImJp.getWarehouseCode());
            if (currentConfStockTye == null) {
                throw new JeecgBootException("S018(81):未找到当前任务的存储类型");
            }
            // 获取下一个存储类型判断是否要继续生成在线任务
            int logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();
            for (BusiTaskIm taskIm : taskIms) {
                if ("1".equals(isFG)) {
                    // 查询对应物料运输信息中的固定储位
                    String chkGrBin = currentConfStockTye.getChkGrBin();
                    if ("1".equals(chkGrBin)) {
                        throw new JeecgBootException("S018(82):不允许覆盖");
                    }
                    flag = true;
                }
                taskIm.setTarType(bin.getGoodsStorTypeNo());
                taskIm.setTarStorage(bin.getBinNo());

                logicStorTypeIs = currentConfStockTye.getLogicStorTypeIs();

                BaseGoods goods = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());
                String sourceStock = currentConfStockTye.getStockType();
                Date endTime = taskIm.getApproTime();
                int diffHour = DateUtil.diffHour(now(), endTime);
                LambdaQueryWrapper<BaseYukuConf> qwYueku = new LambdaQueryWrapper<>();
                qwYueku.ge(BaseYukuConf::getMaxTime, diffHour);
                qwYueku.le(BaseYukuConf::getMinTime, diffHour);
                BaseYukuConf yukuConf = yukuConfService.getOne(qwYueku, false);
                String priority = taskIm.getPriority();
                if (yukuConf != null) {
                    priority = yukuConf.getPriority();
                }
                if (logicStorTypeIs == 1) {
                    // 获取存储类型方法
                    String tarStorType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm.getTaskType(), goods.getGoodsType(), sourceStock, priority, taskIm.getLinkType());
                    ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", taskIm.getWarehouseCode(), tarStorType, null, null, null, null, null, null, null, null);
                    if (tarConfStockTye == null) {
                        throw new JeecgBootException(String.format("S018(83):%s:%s:%s:%s:%s:%s:未找到标识点存储类型",taskIm.getWarehouseCode(),taskIm.getTaskType(),goods.getGoodsType(),sourceStock,priority,taskIm.getLinkType()));
                    }
                }
            }

            String hisId1 = "";
            for (BusiTaskIm taskIm : taskIms) {
                // 更新任务状态为完成
                if (flag) {
                    //Add jiangsong
                    if(StringUtil.isEmpty(binNoMap.get(apiEntity.getQuery04()))) {
                        unnormalService.generateUnnormal(taskIm);
                    }
                }
                taskIm.setTarType(bin.getGoodsStorTypeNo());
                taskIm.setTarStorage(bin.getBinNo());
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperTime(new Date());
                taskIm.setConfirmNum(new BigDecimal(StringUtils.isBlank(reviewNum) ? "0" : reviewNum));
                taskImService.updateById(taskIm);

                // 判断一下当前出库单的任务是否全部完成 更新一下出库状态
                wmsGenerateTaskUtil.completeOmInfo(taskIm);

                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
                BigDecimal taskNum = taskIm.getTaskNum();
                if (StringUtils.isNotBlank(taskIm.getAttr2())) {
                    taskNum = new BigDecimal(taskIm.getAttr2());
                }
                try {   //复核数量不等产生异常
                    if (taskIm.getConfirmNum().compareTo(BigDecimal.ZERO) != 0
                            && taskIm.getConfirmNum().compareTo(taskNum) != 0) {
                        unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_FHSLBF, UNNORMAL_TYPE_FHSLBF);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());
                hisId1 = hisId;
                String stockNo = null;
                if ("no".equals(taskTypeCheck)) {
                    stockNo = stockService.stockYD1(taskIm, taskIm.getLinkNo(), taskIm.getTarStorage());
                } else {
                    // 插入正负库存，
                    BusiStockWv stockWv = stockService.saveFkc(taskIm.getAttr4(), taskIm.getCompleteNum(), taskIm.getLinkNo());
                    BusiTaskIm taskIm1 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm, taskIm1);
                    stockNo = stockService.saveStock(null, taskIm1, stockWv.getStorageType(), taskIm.getCompleteNum(), taskIm.getCompleteNum());
                }
                BusiTaskIm taskIm2 = new BusiTaskIm();
                taskIm2.setId(taskIm.getId());
                taskIm2.setAttr3(stockNo);
                taskImService.updateById(taskIm2);
                // 任务完成时生成确认收货单
                shouhuoConfirmService.generateShouConfirm(hisId, "");
                if (logicStorTypeIs == 1) {
                    // 生成下一个任务
                    BusiTaskIm taskIm3 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm, taskIm3);
                    taskIm3.setAttr5(hisId);
                    taskIm3.setAttr4(stockNo);
                    BusiTaskIm newTaskIm = taskImService.generateTaskOm(taskIm3);

                    if (newTaskIm.getTaskType().equals(CommonConstant.TASK_TYPE_FANBAO)) {
                        newTaskIm.setTarType(newTaskIm.getSourceType());
                        newTaskIm.setTarStorage(newTaskIm.getSourceStorage());
                    }
                    // 生成仓位资源使用表
                    resourseUseService.generateResourceBin(newTaskIm);
                    // 生成任务工时计划
                    resourcePlanService.generateWorkPlan(newTaskIm);
                    // 生成仓位计划
                    resourcePlanService.generateBinPlan(newTaskIm);
                }
            }
            return taskImHisService.getPrintMap(hisId1);
        } else if (CommonConstant.TASK_TYPE_SHANGXIAN_STACK_ONE.equals(listType)) { // 上线任务 取盛具
            //  集配任务 取盛具
            log.info("pda请求参数:{}", apiEntity);
            String stackNo = apiEntity.getQuery02();
            BaseContainerType con = wmsContainerUtil.getByStackNo(stackNo);
            if (con == null) {
                throw new JeecgBootException("S018(84):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            stackNo = con.getContainerNo();
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_SHANGXIAN);
            qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_DSX);
            qwTask.eq(BusiTaskIm::getStackNo, stackNo);
            qwTask.le(BusiTaskIm::getCompleteNum, 0);
            List<BusiTaskIm> taskIms = taskImService.list(qwTask);
            if (taskIms == null || taskIms.size() == 0) {
                throw new JeecgBootException("S018(85):未找到此盛具任务");
            }
            for (BusiTaskIm taskIm : taskIms) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(86):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
            }
            for (BusiTaskIm taskIm : taskIms) {
                // 这里不改变任务状态
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskImService.updateById(taskIm);
                String warehouseCode = taskIm.getWarehouseCode();
                // 这里把当前盛具上的所有库存都做一个移动的动作
                String stockNo = stockService.stockYD(taskIm.getStackNo(), taskIm.getLinkNo(), null);
                if (StringUtils.isNotBlank(stockNo)) {
                    taskIm.setAttr4(stockNo);
                    taskImService.updateById(taskIm);
                }
                // 生成工时资源使用表
                resourseUseService.generateResourse(warehouseCode, taskIm.getTaskNo(), taskIm.getOperUser());
            }
        } else if (CommonConstant.TASK_TYPE_SHANGXIAN_STACK_FULFIL.equals(listType)) { // 上线任务完成
            //  集配任务完成 添加目标点库存
            log.info("pda请求参数:{}", apiEntity);
            String binNo = apiEntity.getQuery03();
            String reviewNum = apiEntity.getQuery04();
            String isFG = apiEntity.getQuery05();
            String taskNo = apiEntity.getQuery07();
            BaseBin bin = binService.getByBinNoOrRfid(binNo);
            if (bin == null) {
                throw new JeecgBootException("S018(87):仓位不存在");
            }
            boolean flag = false;
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getTaskNo, taskNo);
            BusiTaskIm taskIm4 = taskImService.getOne(qwTaskIm);
            String warehouseCode = taskIm4.getWarehouseCode();
            // 当前
            ConfStorType currentConfStockTye = wmsRedisUtil.queryStorType(taskIm4.getTarType(), warehouseCode);
            if (currentConfStockTye == null) {
                throw new JeecgBootException("S018(88):未找到当前任务的存储类型");
            }
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_SHANGXIAN);
            qwTask.eq(BusiTaskIm::getStackNo, taskIm4.getStackNo());
            qwTask.gt(BusiTaskIm::getCompleteNum, 0);
            List<BusiTaskIm> taskIms = taskImService.list(qwTask);
            String storTypeNo = "";
            binNo = bin.getBinNo();
            storTypeNo = bin.getGoodsStorTypeNo();
            ConfStorType storType = (ConfStorType) wmsRedisUtil.queryConfTableType("conf_store_type", warehouseCode, storTypeNo, null, null, null, null, null, null, null, null);
            if (storType == null) {
                throw new JeecgBootException(String.format("S018(89):存储类型不存在:%s",storTypeNo));
            }
            if ("1".equals(isFG)) {
                // 查询对应物料运输信息中的固定储位
                String chkGrBin = storType.getChkGrBin();
                if ("1".equals(chkGrBin)) {
                    throw new JeecgBootException("S018(90):不允许覆盖");
                }
                flag = true;
            }
            String hisId = "";
            for (BusiTaskIm taskIm : taskIms) {
                // 更新任务状态为完成
                if (flag) {
                    //Add jiangsong
                    if(StringUtil.isEmpty(binNoMap.get(apiEntity.getQuery04()))) {
                        unnormalService.generateUnnormal(taskIm);
                    }
                }
                taskIm.setTarType(storTypeNo);
                taskIm.setTarStorage(binNo);
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperTime(new Date());
                taskIm.setConfirmNum(new BigDecimal(StringUtils.isBlank(reviewNum) ? "0" : reviewNum));

                BigDecimal taskNum = taskIm.getTaskNum();
                if (StringUtils.isNotBlank(taskIm.getAttr2())) {
                    taskNum = new BigDecimal(taskIm.getAttr2());
                }
                try {   //复核数量不等产生异常
                    if (taskIm.getConfirmNum().compareTo(BigDecimal.ZERO) != 0
                            && taskIm.getConfirmNum().compareTo(taskNum) != 0) {
                        unnormalService.generateUnnormalslyc(taskIm, UNNORMAL_DESC_FHSLBF, UNNORMAL_TYPE_FHSLBF);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                taskImService.updateById(taskIm);
                // 插入历史任务
                hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
                String stockNo = "";
                synchronized (this) {
                    stockService.stockYD(taskIm.getStackNo(), taskIm.getLinkNo(), taskIm.getTarStorage());
                    BusiTaskIm taskIm1 = new BusiTaskIm();
                    BeanUtils.copyProperties(taskIm, taskIm1);
                    taskIm1.setTarStorage(StringUtil.replaceLR(taskIm1.getTarStorage()));
                    if (BASE_STORETYPE_XIANBIAN.equals(taskIm.getTarType()) && !STOCK_STATUS_XX.equals(storType.getStockType())) {
                        stockNo = stockService.saveStock(null, taskIm1, STOCK_STATUS_TEMP, taskIm.getCompleteNum(), taskIm.getCompleteNum());
                        BusiStockWv stockWv = stockWvService.getByUnique(stockNo).get(0);
                        // 查询线边库存是否有缺料库存有的化查出来反写进去
                        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
                        qwStock.eq(BusiStockWv::getStorageType, CommonConstant.STOCK_STATUS_QL);
                        qwStock.eq(BusiStockWv::getStackNo, taskIm.getLinkId());
                        qwStock.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
                        qwStock.eq(BusiStockWv::getStorageCode, taskIm.getTarStorage());
                        qwStock.gt(BusiStockWv::getStockNum, 0);
                        List<BusiStockWv> list = stockWvService.list(qwStock);
                        BigDecimal big = stockWv.getStockNum();
                        BigDecimal big1 = BigDecimal.ZERO;
                        List<BusiStock> stockQls = new ArrayList<>();
                        for (BusiStockWv stock : list) {
                            BigDecimal stockNum = stock.getStockNum();
                            BusiStock stockQl = (BusiStock) WmsUtil.copyBean(stock, BusiStock.class);
                            if (stockQl != null) {
                                if (big.subtract(stockNum).compareTo(BigDecimal.ZERO) > 0) {
                                    big1 = big1.add(stockNum);
                                    big = big.subtract(stockNum);
                                    stockQl.setStockNum(stockNum.negate());
                                    stockQl.setUseableNum(BigDecimal.ZERO);
                                } else {
                                    big1 = big1.add(big);
                                    stockQl.setStockNum(big.negate());
                                    stockQl.setUseableNum(BigDecimal.ZERO);
                                    big = BigDecimal.ZERO;
                                }
                            }
                            stockQls.add(stockQl);
                        }
                        stockService.saveBatch(stockQls);
                        if (big1.compareTo(BigDecimal.ZERO) > 0) {
                            stockService.saveFkc(stockWv.getUniqueNo(), big1, null);
                            if (big.compareTo(BigDecimal.ZERO) == 0) {
                                BusiStock stock = new BusiStock();
                                BeanUtils.copyProperties(stockWv, stock);
                                taskShangjuService.generateShangjuhuikong(stock);
                            }
                            BusiStock stockXx = (BusiStock) WmsUtil.copyBean(stockWv, BusiStock.class);
                            if (stockXx != null) { // 插入下线库存
                                stockXx.setStockNum(big1);
                                stockXx.setUseableNum(BigDecimal.ZERO);
                                stockXx.setStorageType(STOCK_STATUS_TEMPXX);
                                String stockNo1 = WmsStockUtil.getUniqueNo(stockXx);
                                stockXx.setUniqueNo(stockNo1);
                                stockService.save(stockXx);
                            }
                        }
                    }
                }
                // 任务完成时生成确认收货单
                shouhuoConfirmService.generateShouConfirm(hisId, "");
            }
            return taskImHisService.getPrintMap(hisId);
        } else if (CommonConstant.TASK_TYPE_ZHUANGDAI_STACK_ONE.equals(listType)) { // 装袋任务 添加盛具资源使用
            //  翻包任务 添加盛具资源使用
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String linkType = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            // 先查询盛具信息
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
            if (containerType == null) {
                throw new JeecgBootException("S018(91):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            containerType.setIsUse("1");
            containerTypeService.updateById(containerType);
            // 插入盛具资源使用
            BusiResourseUse resourseUse = new BusiResourseUse();
            resourseUse.setResourseNo(containerType.getContainerNo());
            resourseUse.setResourceType(containerType.getContainerType());
            resourseUse.setBeginTime(new Date());
            resourseUse.setUseNum(BigDecimal.ONE);
            resourseUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
            resourseUse.setLinkNo(linkNo);
            resourseUse.setLinkType(linkType);
            resourseUseService.save(resourseUse);
            return null;
        } else if (CommonConstant.TASK_TYPE_ZHUANGDAI_STACK_FULFIL.equals(listType)) { // 装袋任务完成任务
            //  翻包完成 修改库存
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String linkType = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            String fbNum = apiEntity.getQuery05();
            LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
            qwRes.eq(BusiResourseUse::getResourseNo, stackNo);
            qwRes.eq(BusiResourseUse::getLinkNo, linkNo);
            qwRes.eq(BusiResourseUse::getLinkType, linkType);
            BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
            if (resourceUse == null) {
                throw new JeecgBootException("S018(92):未收当前盛具，请重新扫描盛具RFID");
            }
            // 拿到当前翻包任务
            LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiTaskIm::getTaskNo, taskNo);
            qwIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            if (StringUtils.isNotEmpty(userNO)) {
                qwIm.eq(BusiTaskIm::getOperUser, userNO);
            }
            BusiTaskIm taskIm = taskImService.getOne(qwIm, false);
            if (taskIm == null) {
                throw new JeecgBootException("S018(93):扫描的托盘不存在于系统，请联系管理人员确认");
            }
            boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
            if (stockFlag) {
                throw new JeecgBootException("S018(94):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
            }
            // 更新盛具使用信息
            resourceUse.setLinkLineItemNo(taskIm.getLineItemNo());
            resourseUseService.updateById(resourceUse);
            BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;
            // 更新任务状态
            taskIm.setCompleteNum(completeNum.add(new BigDecimal(fbNum)));
            if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
                taskIm.setOperTime(new Date());
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                // 翻包任务完成的时候查询当前任务托盘是否还有未完成的翻包任务，没有的话就发起一个托盘盛具回空任务
                taskShangjuService.generateShangjuhuikong(taskIm);
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
            }
            // 查询当前任务托盘是否还有未完成的翻包任务没有的话更新托盘状态未未使用
            String stackNo1 = taskIm.getStackNo();
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getStackNo, stackNo1);
            qwTask.eq(BusiTaskIm::getTaskType, taskIm.getTaskType());
            qwTask.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
            qwTask.eq(BusiTaskIm::getLinkType, taskIm.getLinkType());
            int count = taskImService.count(qwTask);
            if (count == 0) {
                BaseContainerType containerType1 = wmsContainerUtil.getByStackNo(stackNo);
                containerType1.setIsUse("0");
                containerTypeService.updateById(containerType1);
            }
            taskImService.updateById(taskIm);
            taskIm.setCompleteNum(new BigDecimal(fbNum));
            taskIm.setTaskStatus(TASK_STATUS_YWC);
            BusiTaskIm newTaskIm = taskImService.fulfilTask(taskIm, stackNo);
            if (newTaskIm != null) {
                newTaskIm.setStackNo(stackNo);
                taskImService.updateById(newTaskIm);
            }
            return null;
            //出库
        } else if (CommonConstant.TASK_TYPE_CHUKU_STACK_ONE.equals(listType)) { // 出库
            //  出库
            log.info("pda请求参数:{}", apiEntity);
            String taskNo = apiEntity.getQuery07();
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getTaskNo, taskNo);
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_CHUKU);
            qwTask.le(BusiTaskIm::getCompleteNum, 0);
            List<BusiTaskIm> taskIms = taskImService.list(qwTask);
            if (taskIms == null || taskIms.size() == 0) {
                throw new JeecgBootException("S018(95):未找此盛具对应任务");
            }
            for (BusiTaskIm taskIm : taskIms) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(96):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
                // 这里不改变任务状态
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskImService.updateById(taskIm);
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
                // 生成工时资源使用表
                resourseUseService.generateResourse(taskIm.getWarehouseCode(), taskIm.getTaskNo(), taskIm.getOperUser());
                // 插入正负库存，正库存的仓位地址先用操作人编码，后续配送到指定位置时在进行更新操作
                stockService.saveFkc(taskIm.getAttr4(), taskIm.getCompleteNum(), taskIm.getLinkNo());
            }
        } else if (CommonConstant.TASK_TYPE_CHUKU_STACK_FULFIL.equals(listType)) { // 出库任务完成
            //  出库任务完成
            log.info("pda请求参数:{}", apiEntity);
            String reviewNum = apiEntity.getQuery04();
            String taskNo = apiEntity.getQuery07();
            List<BusiTaskIm> taskIms = taskImService.list(Wrappers.<BusiTaskIm>lambdaQuery()
                    .eq(BusiTaskIm::getTaskNo, taskNo));
            for (BusiTaskIm taskIm : taskIms) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
                if (stockFlag) {
                    throw new JeecgBootException("S018(97):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
                }
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskIm.setOperTime(new Date());
                taskIm.setConfirmNum(new BigDecimal(StringUtils.isBlank(reviewNum) ? "0" : reviewNum));
                taskIm.setCompleteNum(new BigDecimal(StringUtils.isBlank(reviewNum) ? "0" : reviewNum));
                taskImService.updateById(taskIm);
                // 插入历史任务
                String hisId = taskImHisService.saveTaskImHis(taskIm, taskIm.getCompleteNum());
                // 任务完成时生成确认收货单
                shouhuoConfirmService.generateShouConfirm(hisId, "");
            }
        } else if (CommonConstant.TASK_TYPE_ECFJ_STACK_ONE.equals(listType)) { // 二次分拣 添加盛具资源使用
            //  翻包任务 添加盛具资源使用
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery02();
            String linkType = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            Map<String, String> map = new HashMap<String, String>();
            // 先查询盛具信息
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
            if (containerType == null) {
                throw new JeecgBootException("S018(98):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            // 插入盛具资源使用
            BusiResourseUse resourseUse = new BusiResourseUse();
            resourseUse.setResourseNo(containerType.getContainerNo());
            resourseUse.setResourceType(containerType.getContainerType());
            resourseUse.setBeginTime(new Date());
            resourseUse.setUseNum(BigDecimal.ONE);
            resourseUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
            resourseUse.setLinkNo(linkNo);
            resourseUse.setLinkType(linkType);
            resourseUseService.save(resourseUse);
            return map;
        } else if (CommonConstant.TASK_TYPE_ECFJ_STACK_FULFIL.equals(listType)) { // 二次分拣任务完成任务
            //  翻包完成 修改库存
            log.info("pda请求参数:{}", apiEntity);
            String userNO = apiEntity.getUserNO();
            String linkNo = apiEntity.getQuery01();
            String linkType = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String stackNo = apiEntity.getQuery04();
            String fbNum = apiEntity.getQuery05();
            String sno = apiEntity.getQuery10();//面单号
            // 检验当前盛具是否是本次任务收的
            BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
            if (containerType == null) {
                throw new JeecgBootException("S018(99):盛具不存在于系统数据库内，请联系系统管理员进行添加！");
            }
            stackNo = containerType.getContainerNo();
            LambdaQueryWrapper<BusiResourseUse> qwRes = new LambdaQueryWrapper<>();
            qwRes.eq(BusiResourseUse::getResourseNo, containerType.getContainerNo());
            qwRes.eq(BusiResourseUse::getLinkNo, linkNo);
            qwRes.eq(BusiResourseUse::getLinkType, linkType);
            BusiResourseUse resourceUse = resourseUseService.getOne(qwRes, false);
            if (resourceUse == null) {
                throw new JeecgBootException("S018(100):未收当前盛具，请重新扫描盛具RFID");
            }
            // 拿到当前翻包任务
            LambdaQueryWrapper<BusiTaskIm> qwIm = new LambdaQueryWrapper<>();
            qwIm.eq(BusiTaskIm::getTaskNo, taskNo);
            qwIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            BusiTaskIm taskIm = taskImService.getOne(qwIm, false);
            if (taskIm == null) {
                throw new JeecgBootException("S018(101):扫描的托盘不存在于系统，请联系管理人员确认");
            }
            boolean stockFlag = stockFreezeService.checkStockFreeze(taskIm);
            if (stockFlag) {
                throw new JeecgBootException("S018(102):库存被冻结，请让当班管理人员联系账务部解冻后再操作");
            }
            // 更新盛具使用信息
            resourceUse.setLinkLineItemNo(taskIm.getLineItemNo());
            resourseUseService.updateById(resourceUse);
            BigDecimal completeNum = taskIm.getCompleteNum() != null ? taskIm.getCompleteNum() : BigDecimal.ZERO;
            // 更新任务状态
            taskIm.setCompleteNum(completeNum.add(new BigDecimal(fbNum)));
            if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
                taskIm.setOperTime(new Date());
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                // 翻包任务完成的时候查询当前任务托盘是否还有未完成的翻包任务，没有的话就发起一个托盘盛具回空任务
                taskShangjuService.generateShangjuhuikong(taskIm);
                // 释放仓位资源使用表
                resourseUseService.releaseResourceBin(taskIm);
            }
            // 查询当前任务托盘是否还有未完成的翻包任务没有的话更新托盘状态未未使用
            String stackNo1 = taskIm.getStackNo();
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.eq(BusiTaskIm::getStackNo, stackNo1);
            qwTask.eq(BusiTaskIm::getTaskType, taskIm.getTaskType());
            qwTask.eq(BusiTaskIm::getLinkNo, taskIm.getLinkNo());
            qwTask.eq(BusiTaskIm::getLinkType, taskIm.getLinkType());
            int count = taskImService.count(qwTask);
            if (count == 0) {
                BaseContainerType containerType1 = wmsContainerUtil.getByStackNo(stackNo1);
                containerType1.setIsUse("0");
                containerTypeService.updateById(containerType1);
            }
            taskImService.updateById(taskIm);
            taskIm.setCompleteNum(new BigDecimal(fbNum));
            taskIm.setTaskStatus(TASK_STATUS_YWC);
            if (StringUtils.isNotEmpty(apiEntity.getQuery11())) {
                taskIm.setOmsOrderid(apiEntity.getQuery11());
            }
            if (StringUtils.isNotEmpty(apiEntity.getQuery13())) {
                taskIm.setCustomsClearance(apiEntity.getQuery13());
            }
            BusiTaskIm newTaskIm = taskImService.fulfilTask(taskIm, stackNo);
            if (newTaskIm != null) {
                newTaskIm.setStackNo(stackNo);
                newTaskIm.setExpressNo(sno);
                try {
                    LambdaQueryWrapper<BusiDayPlan> qwbusidayplan = new LambdaQueryWrapper<>();
                    qwbusidayplan.eq(BusiDayPlan::getExpressNo, sno);
                    BusiDayPlan one = busiDayPlanService.getOne(qwbusidayplan, false);
                    if (one != null) {
                        newTaskIm.setWarehouseCode(one.getWarehouseCode());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                taskImService.updateById(newTaskIm);
            }
        }
        return newTaskNo;
    }
}
