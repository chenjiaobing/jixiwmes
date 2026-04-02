package com.base.modules.quartz.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.*;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.mapper.BaseGoodsSupplyMapper;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.di.service.IDiItDsService;
import com.base.modules.wms.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class LwGoodsTaskJob implements Job {
    @Autowired
    private IBaseGoodsService baseGoodsService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IDiItDsService diItDsService;
    @Autowired
    private IConfWhPickService confWhPickService;
    private String parameter;
    @Autowired
    private BaseGoodsSupplyMapper baseGoodsSupplyMapper;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" goodstask开始时间:" + DateUtils.getTimestamp()));
        try{
            goodstask(parameter);
            log.info(String.format(" goodstask成功结束时间:" + DateUtils.getTimestamp()));
        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" goodstask失败结束时间:" + DateUtils.getTimestamp()));

        }

    }

    private void goodstask(String parameterin){
        MMI002Req req = new MMI002Req();
        String updateType = sysDictService.queryDictUpdateType();
        //判断获取起初数据还是增量数据
        if ("2".equals(updateType)) {
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            req.setBeginDate(date);
            req.setEndDate(date);
            req.setBeginTime("000000");
            req.setEndTime("235959");
            if (StringUtil.isNotEmpty(parameterin)) {
                req.setFactory(parameterin);
            }
            req.setZtab3("X");
        } else {
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            if (StringUtil.isEmpty(req.getBeginDate())) {
                req.setBeginDate("19900101");
            }
            if (StringUtil.isEmpty(req.getEndDate())) {
                req.setEndDate(date);
            }
            req.setBeginTime("000000");
            req.setEndTime("235959");
            if (StringUtil.isNotEmpty(parameter)) {
                req.setFactory(parameter);
            }
            req.setZtab3("X");
            String begindate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "begindate");
            String enddate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "enddate");
            if(StringUtil.isNotEmpty(begindate)){
                req.setBeginDate(begindate);
            }
            if(StringUtil.isNotEmpty(enddate)){
                req.setEndDate(enddate);
            }

        }
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("MMI002");
        String s = JSON.toJSONString(req);
        JSONObject jsonObject = JSONObject.parseObject(s);
        paramsBO.setReqparams(jsonObject);
        RetDataBO retDataBO = CallOutUtils.callOutSap(paramsBO, "", updateType + "job");
        String msgty = retDataBO.getMsgty();
        if ("S".equals(msgty)) {
            JSONArray resp = retDataBO.getResp();
            for (Object o : resp) {
                JSONObject res = (JSONObject) o;
                ResMI002 resMI002 = res.toJavaObject(ResMI002.class);
                BaseGoods goods = new BaseGoods();
                String matnr = resMI002.getMatnr();
                String maktx = resMI002.getMaktx();
                String matkl = resMI002.getMatkl();
                String mbrsh = resMI002.getMbrsh();
                String mtart = resMI002.getMtart();
                String meins = resMI002.getMeins();
                String bismt = resMI002.getBismt();
                String brgew = resMI002.getBrgew();
                String ntgew = resMI002.getNtgew();
                String gewei = resMI002.getGewei();
                String groes = resMI002.getGroes();
                String normt = resMI002.getNormt();
//                String bstrf = resMI002.getBstrf();
                String mhdhb = resMI002.getMhdhb();//获取保质期

                String bstrf = "";
                String matgr = "";
                String factory = "";
                String lgpro = "";
                String lgfsb = "";
                try {
                    ArrayList<ResMI002Ztab3> ztab3 = resMI002.getZtab3();//获取ztab3
                    bstrf = ztab3.get(0).getBstrf();//获取最小包装数
                    matgr = ztab3.get(0).getMatgr();//获取物料需求
                    factory = ztab3.get(0).getFactory();
                    lgpro = ztab3.get(0).getLgpro();
                    lgfsb = ztab3.get(0).getLgfsb();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                goods.setMaterialCode(matnr);
                goods.setMaterialName(maktx);
                goods.setMbrsh(mbrsh);
                goods.setLcBinNo(matgr);
                if(StringUtil.isEmpty(goods.getLcBinNo())){
                    goods.setLcBinNo("A");
                }
                goods.setGoodsType("1001");
                goods.setBasicUnit(meins);
                goods.setMatkl(matkl);
                goods.setBismt(bismt);
                goods.setGw(brgew);
                goods.setNw(ntgew);
                goods.setGewei(gewei);
                goods.setGroes(groes);//规格
                goods.setNormt(normt);
//                list.add(goods);
                goods.setActDay(mhdhb);//保质期
                String materialCode = goods.getMaterialCode();
                QueryWrapper<BaseGoods> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("material_code", materialCode);
                List<BaseGoods> list1 = baseGoodsService.list(queryWrapper);
                if (!CollectionUtils.isEmpty(list1)) {
                    String id = list1.get(0).getId();
                    goods.setId(id);
                }
                baseGoodsService.saveOrUpdate(goods);
                QueryWrapper<BaseGoodsSupply> qw = new QueryWrapper<BaseGoodsSupply>();
                qw.eq("material_code", goods.getMaterialCode());
                List<BaseGoodsSupply> baseGoodsSupplies = baseGoodsSupplyMapper.selectList(qw);
                for (BaseGoodsSupply baseGoodsSupply : baseGoodsSupplies) {
                    baseGoodsSupply.setEachDBoxNum(bstrf);
                    baseGoodsSupplyMapper.updateById(baseGoodsSupply);
                }
                if (CollectionUtils.isEmpty(baseGoodsSupplies)) {
                    String warehouseCode = "";
                    if (StringUtil.isNotEmpty(factory) && StringUtil.isNotEmpty(lgpro)) {
                        try {
                            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
                            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getFactory, factory);
                            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getAddrNo, lgpro);
                            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
                            warehouseCode = one.getWarehouseCode();
                        } catch (Exception e) {
                        }
                    }else{
                        continue;
                    }
                    BaseGoodsSupply baseGoodsSupply = new BaseGoodsSupply();
                    baseGoodsSupply.setMaterialCode(goods.getMaterialCode());
                    baseGoodsSupply.setWarehouseCode(warehouseCode);
                    baseGoodsSupply.setEachDBoxNum(bstrf);
                }
            }
        }
    }
}
