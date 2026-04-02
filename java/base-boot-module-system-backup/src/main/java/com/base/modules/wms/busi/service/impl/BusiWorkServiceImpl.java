package com.base.modules.wms.busi.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.UUIDGenerator;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.lwwms.push.controller.LwPushItemController;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiProcessInfoMapper;
import com.base.modules.wms.busi.mapper.BusiWorkInfoMapper;
import com.base.modules.wms.busi.mapper.BusiWorkMapper;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiWorkLogInfoService;
import com.base.modules.wms.busi.service.IBusiWorkService;
import com.base.modules.wms.busi.vo.BusiOmPage;
import com.base.modules.wms.util.WmsGenerateTaskUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.fasterxml.jackson.databind.ser.Serializers;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiWorkServiceImpl extends ServiceImpl<BusiWorkMapper, BusiWork> implements IBusiWorkService {

    @Autowired
    private BusiWorkMapper busiWorkMapper;
    @Autowired
    private BusiWorkInfoMapper busiWorkInfoMapper;
    @Autowired
    private BusiProcessInfoMapper busiProcessInfoMapper;
    @Autowired
    private IBusiOmService busiOmService;
    @Autowired
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private LwPushItemController lwPushItemController;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private BusiImBoxServiceImpl busiImBoxService;

    @Autowired
    private ISysDictService dictService;
    @Autowired
    private IBusiWorkLogInfoService BusiWorkLogInfoService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBaseBinService baseBinService;

    @Override
    @Transactional
    public void saveMain(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList) {
        busiWorkMapper.insert(busiWork);
        if (busiWorkInfoList != null && busiWorkInfoList.size() > 0) {
            int i = 10;
            for (BusiWorkInfo entity : busiWorkInfoList) {
                //外键设置
                entity.setWorkNo(busiWork.getWorkNo());
                entity.setLineItemNo(i + "");
                if (entity.getCompleteNum() == null) {
                    entity.setCompleteNum(new BigDecimal("0"));
                }
                i += 10;
                busiWorkInfoMapper.insert(entity);
            }
        }
    }

    @Override
    public void copyMain(String workNo, BigDecimal planNum, String boxNoS, String workLine, String linkNo) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiWork work = this.lambdaQuery().eq(BusiWork::getWorkNo, workNo).one();
        //根据加工车间查找收货仓库
        String shlgort = dictService.getTextByCode("BusigetlgortbyworkFarm", work.getWorkFarm());
        //启用配置不使用直投
        String isnousesgtld = dictService.getTextByCode("busiworkconfig", "isnousesgtld");
        if (StringUtil.isEmpty(shlgort)) {
            throw new JeecgBootException("根据加工车间找不到收货仓库！配置BusigetlgortbyworkFarm" + work.getWorkFarm());
        }
        BigDecimal orderPlanNum = work.getPlanNum();
        if (work != null) {
            String workNO = DateUtils.getDataString(DateUtils.yyyymmddhhmmss.get());
            work.setCreateBy(null);
            work.setCreateTime(null);
            work.setUpdateTime(null);
            work.setUpdateBy(null);
            work.setId(null);
            work.setStatus("已完成");
            work.setPlanNum(planNum);
            work.setWorkNo(work.getPlanNo() + "-" + workNO);
            log.info("手工投料单当前操作人:" + login.getUsername() + " 单号:" + work.getWorkNo());
            work.setRemark(boxNoS);
            work.setAttr5("未生成");
            work.setLinkNo(linkNo);
            if (StringUtil.isEmpty(workLine)) {
                workLine = "扣料工单";
            }
            work.setWorkLine(workLine);
            List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoMapper.selectByMainId(workNo);
            for (BusiWorkInfo busiWorkInfo : busiWorkInfoList) {
                busiWorkInfo.setId(null);
                busiWorkInfo.setCreateBy(null);
                busiWorkInfo.setCreateTime(null);
                busiWorkInfo.setUpdateTime(null);
                busiWorkInfo.setUpdateBy(null);
                BaseGoods goods = wmsGoodsUtil.getGoods(busiWorkInfo.getMaterialCode());

                if (!"Y".equals(isnousesgtld)) {
                    String lcBinNo = "B";
                    if (goods != null) {
                        lcBinNo = goods.getLcBinNo();
                    }
                    if ("A".equals(lcBinNo) || "C".equals(lcBinNo) || "D".equals(lcBinNo)) {
                        busiWorkInfo.setPlanNum(BigDecimal.ZERO);
                        continue;
                    }
                }


                try {
                    BigDecimal zjplanNum = planNum.divide(orderPlanNum, 6, RoundingMode.UP).multiply(busiWorkInfo.getPlanNum());
                    int unitScale = 3;
                    if (goods != null) {
                        unitScale = wmsGoodsUtil.getUnitScale(goods.getBasicUnit());
                    }
                    busiWorkInfo.setPlanNum(zjplanNum.setScale(unitScale, RoundingMode.HALF_UP));
                } catch (Exception e) {

                }
            }
            saveMain(work, busiWorkInfoList);
            try {
                this.batchOm(work.getId(), work.getCreateBy());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    @Transactional
    public void saveMainall(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList, List<BusiProcessInfo> busiProcessInfoList) {
        busiWorkMapper.insert(busiWork);
        if (!CollectionUtils.isEmpty(busiWorkInfoList)) {
            int i = 10;
            for (BusiWorkInfo entity : busiWorkInfoList) {
                //外键设置
                entity.setWorkNo(busiWork.getWorkNo());
                entity.setAttr3(busiWork.getWorkNo());//工单
                entity.setAttr4(busiWork.getAttr4());//预留项目
                entity.setLineItemNo(i + "");
                if (entity.getCompleteNum() == null) {
                    entity.setCompleteNum(new BigDecimal("0"));
                }
                i += 10;
                busiWorkInfoMapper.insert(entity);
            }
        }
        if (!CollectionUtils.isEmpty(busiProcessInfoList)) {

            for (BusiProcessInfo entity : busiProcessInfoList) {
                //外键设置
                entity.setQuery01(busiWork.getWorkNo());
                entity.setQuery07(busiWork.getWorkNo() + "-" + entity.getQuery02() + "-" + entity.getQuery03() + "-" + entity.getQuery04());


                busiProcessInfoMapper.insert(entity);
            }
        }
    }

    @Override
    public synchronized void batchSAP(String id, String userName) throws Exception {
        BusiWork byId = this.getById(id);
        String code = byId.getWorkNo() + "-" + userName;
        String ruleNo = "9999";
        lwPushItemController.migo(code, ruleNo);
    }


    @Override
    public void batchOm(String id, String userName) throws Exception {
        String autoxiajia = sysDictService.queryDictTextByKey("worker_order_rule", "autoxiajia");
        String usebaogong = sysDictService.queryDictTextByKey("worker_order_rule", "usebaogong");//Y 是启用，不配置不启用
        boolean isfaliaobin = false;
        BusiWork byId = this.getById(id);
        String faliaowhno = byId.getWarehouseCode();
        if (StringUtil.isEmpty(byId.getWarehouseCode())) {
            return;
        }
        if ("Y".equals(usebaogong)) {
            isfaliaobin = true;
        } else if (StringUtil.isNotEmpty(usebaogong)) {
            if (usebaogong.contains(faliaowhno)) {
                isfaliaobin = true;
            }
        }
        if (StringUtil.isNotEmpty(byId.getAttr5()) && "已生成".equals(byId.getAttr5())) {
            return;
        } else {
            String attr3 = "";

            if (isfaliaobin) {
                List<BusiWorkLogInfo> busiWorkLogInfos = BusiWorkLogInfoService.selectByMainId(byId.getPlanNo());
                for (BusiWorkLogInfo busiWorkLogInfo : busiWorkLogInfos) {
                    if (StringUtil.isEmpty(attr3)) {
                        if (!StringUtil.isEmpty(busiWorkLogInfo.getMacBin())) {
                            attr3 = busiWorkLogInfo.getMacBin();
                        }
                    } else {
                        if (!StringUtil.isEmpty(busiWorkLogInfo.getMacBin())) {
                            attr3 = attr3 + "," + busiWorkLogInfo.getMacBin();
                        }
                    }
                }
                if (StringUtil.isEmpty(attr3)) {
                    attr3 = "未投料";
                } else {
                    String[] split = attr3.split(",");
                    List<String> splitbin = new ArrayList<>();
                    for (String s : split) {
                        BaseBin byBinNoOrRfid = baseBinService.getByBinNoOrRfid(s);
                        if (byBinNoOrRfid != null) {
                            splitbin.add(byBinNoOrRfid.getBinNo());
                        }
                    }
                    if (CollectionUtil.isNotEmpty(splitbin)) {
                        attr3 = String.join(",", splitbin);
                    } else {
                        attr3 = "未投料";
                    }
                }
            }
            List<BusiOmInfo> busiOmInfoList = new ArrayList<>();
            String code = byId.getWorkNo() + "-" + userName;
            BusiOmPage busiOmPage = new BusiOmPage();
            busiOmPage.setOmNo(code);
            busiOmPage.setAttr3(attr3);
            busiOmPage.setPlanNo(byId.getPlanNo());
            busiOmPage.setPlanId(byId.getAttr4());//预留项目
            busiOmPage.setEndTime(byId.getPlanTime());
            busiOmPage.setPlanTime(new Date());
            busiOmPage.setPlanUser("");
            busiOmPage.setRemark(byId.getRemark());
            busiOmPage.setOmType(ReqTypeConstant.REQ_TYPE_SGTLD);
            busiOmPage.setPriority("0");
            busiOmPage.setWarehouseCode(faliaowhno);
            busiOmPage.setLinkNo(byId.getPlanNo());
            busiOmPage.setLinkType("");
            busiOmPage.setIsGenerate(BUSI_DEFAULT_STATUS_0);
            busiOmPage.setStatus(TASK_DAYPLAN_STATUS_WWC);
            List<BusiWorkInfo> busiWorkInfoList = busiWorkInfoMapper.selectByMainId(byId.getWorkNo());
            for (BusiWorkInfo apiEntity : busiWorkInfoList) {
                BusiOmInfo busiOmInfo = new BusiOmInfo();
                busiOmInfo.setOmNo(code);
                busiOmInfo.setMaterialCode(apiEntity.getMaterialCode());
                busiOmInfo.setMaterialName(apiEntity.getMaterialName());
                if (apiEntity.getPlanNum() == null) {
                    continue;
                }
                busiOmInfo.setPlanNum(apiEntity.getPlanNum());
                busiOmInfo.setUnit(apiEntity.getUnit());
                busiOmInfo.setGenNum(new BigDecimal("0"));
                busiOmInfo.setStatus("");
                busiOmInfo.setAttr2(apiEntity.getAttr2());//预留号
                busiOmInfo.setAttr3(byId.getPlanNo());//工单编号
                busiOmInfo.setAttr4(byId.getAttr4());//预留项目
                busiOmInfo.setLineItemNo(byId.getAttr4() + apiEntity.getAttr2());//预留项目
                busiOmInfo.setIsReverse(0);
                busiOmInfo.setSpecs("");
                busiOmInfo.setBoxNum(new BigDecimal("0"));
                busiOmInfo.setBoxNo("");
                busiOmInfo.setSupplierCode(apiEntity.getSupplierCode());
                busiOmInfo.setSupplierName(apiEntity.getSupplierName());
                busiOmInfo.setBcNo("");
                busiOmInfoList.add(busiOmInfo);
            }
            BusiOm busiOm = new BusiOm();
            BeanUtils.copyProperties(busiOmPage, busiOm);
            busiOmService.saveMain(busiOm, busiOmInfoList);
            //数据字典配置是否生成发料任务  默认等于true
            String autofaliao = sysDictService.queryDictTextByKey("worker_order_rule", "autofaliao");
            if (!"true".equals(autofaliao)) {
                wmsGenerateTaskUtil.generateFaliaobyOm(code);
                if ("true".equals(autoxiajia)) {
                    busiTaskImService.BatchOpTaskType(code, userName, TASK_TYPE_FALIAO);
                }
            }
        }
        byId.setAttr5("已生成");
        this.updateById(byId);
    }

    public BusiImBox getBusiImBoxByLinkNo(String workNo) {
        LambdaQueryWrapper<BusiImBox> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiImBoxLambdaQueryWrapper.eq(BusiImBox::getLinkNo, workNo);
        BusiImBox busiImBox = busiImBoxService.getOne(busiImBoxLambdaQueryWrapper);
        return busiImBox;
    }


    @Override
    @Transactional
    public void updateMain(BusiWork busiWork, List<BusiWorkInfo> busiWorkInfoList) {
        busiWorkMapper.updateById(busiWork);
        //1.先删除子表数据
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
            busiWorkInfoMapper.deleteByMainIdOracle(busiWork.getId());
        } else {
            busiWorkInfoMapper.deleteByMainId(busiWork.getId());
        }
        //2.子表数据重新插入
        if (busiWorkInfoList != null && busiWorkInfoList.size() > 0) {
            for (BusiWorkInfo entity : busiWorkInfoList) {
                //外键设置
                entity.setWorkNo(busiWork.getWorkNo());
                busiWorkInfoMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
            busiWorkInfoMapper.deleteByMainIdOracle(id);
            busiProcessInfoMapper.deleteByMainIdOracle(id);
        } else {
            busiWorkInfoMapper.deleteByMainId(id);
            busiProcessInfoMapper.deleteByMainId(id);
        }
        busiWorkMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)) {
                busiWorkInfoMapper.deleteByMainIdOracle(id.toString());
            } else {
                busiWorkInfoMapper.deleteByMainId(id.toString());
            }
            busiWorkMapper.deleteById(id);
        }
    }

    @Override
    public BusiWork getByWorkNo(String workNo) {
        LambdaQueryWrapper<BusiWork> qwWork = new LambdaQueryWrapper<>();
        qwWork.eq(BusiWork::getWorkNo, workNo);

        return this.getOne(qwWork, false);
    }

    @Override
    public Map<String, String> getStatusTotal(String auth) {
        return busiWorkMapper.getStatusTotal(auth);
    }

}
