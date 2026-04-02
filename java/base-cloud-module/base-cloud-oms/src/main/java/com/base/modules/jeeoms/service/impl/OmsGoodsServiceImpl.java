package com.base.modules.jeeoms.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.entity.OmsGoods;
import com.base.modules.jeeoms.entity.OmsGoodsConfig;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.mapper.OmsGoodsConfigMapper;
import com.base.modules.jeeoms.mapper.OmsGoodsMapper;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import com.base.modules.jeeoms.service.IOmsGoodsService;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseGoodsPageVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseGoodsSupplyVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseSupplyVo;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_goods
 * @Author: base-boot
 * @Date: 2022-07-27
 * @Version: V1.0
 */
@Service
public class OmsGoodsServiceImpl extends ServiceImpl<OmsGoodsMapper, OmsGoods> implements IOmsGoodsService {

    @Autowired
    private OmsGoodsMapper omsGoodsMapper;
    @Autowired
    private OmsGoodsConfigMapper omsGoodsConfigMapper;
    @Autowired
    private IBaseUserConfService baseUserConfService;
    @Autowired
    private WmsFeign wmsFeign;

    @Override
    @Transactional
    public void saveMain(OmsGoods omsGoods, List<OmsGoodsConfig> omsGoodsConfigList) {
        omsGoodsMapper.insert(omsGoods);
        if (omsGoodsConfigList != null && omsGoodsConfigList.size() > 0) {
            for (OmsGoodsConfig entity : omsGoodsConfigList) {
                //外键设置
                entity.setOmsGoodsCode(omsGoods.getOmsGoodsCode());
                omsGoodsConfigMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void updateMain(OmsGoods omsGoods, List<OmsGoodsConfig> omsGoodsConfigList) {
        omsGoodsMapper.updateById(omsGoods);

        //1.先删除子表数据
        omsGoodsConfigMapper.deleteByMainId(omsGoods.getOmsGoodsCode());

        //2.子表数据重新插入
        if (omsGoodsConfigList != null && omsGoodsConfigList.size() > 0) {
            for (OmsGoodsConfig entity : omsGoodsConfigList) {
                //外键设置
                entity.setOmsGoodsCode(omsGoods.getOmsGoodsCode());
                omsGoodsConfigMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        OmsGoods omsGoods = this.getById(id);
        omsGoodsConfigMapper.deleteByMainId(omsGoods.getOmsGoodsCode());
        omsGoodsMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            OmsGoods omsGoods = this.getById(id);
            omsGoodsConfigMapper.deleteByMainId(omsGoods.getOmsGoodsCode());
            omsGoodsMapper.deleteById(id);
        }
    }

    @Override
    public Result<?> SyncItems(OmsGoods omsGoods) {
        BaseGoodsPageVo baseGoodsPageVo = new BaseGoodsPageVo();
		/**仓库编号*/
        baseGoodsPageVo.setWarehouseCode(omsGoods.getWarehouseCode());
        baseGoodsPageVo.setActDay(omsGoods.getActDay());
        //默认值
        baseGoodsPageVo.setIsActDay(0);
        baseGoodsPageVo.setIsActSeq("0");
        baseGoodsPageVo.setIsBatch(0);
        baseGoodsPageVo.setIsConfirm(0);
        baseGoodsPageVo.setIsDpp(0);
        baseGoodsPageVo.setIsRecheck(0);
        baseGoodsPageVo.setIsSourceBatch(0);
		/**物料分类描述*/
        baseGoodsPageVo.setGoodsTypeDesc(omsGoods.getOmsGoodsDetail());
		/**物料分类*/
        baseGoodsPageVo.setGoodsType(omsGoods.getOmsGoodsType());
		/**物料编码*/
        baseGoodsPageVo.setMaterialCode(omsGoods.getOmsGoodsCode());
        baseGoodsPageVo.setMaterialName(omsGoods.getOmsGoodsName());
		/**基本单位*/
        baseGoodsPageVo.setBasicUnit(omsGoods.getOmsGoodsUnit());
        try {
            //长
            baseGoodsPageVo.setLongs(new BigDecimal(omsGoods.getOmsLongs().toString()));
            //宽
            baseGoodsPageVo.setWidths(new BigDecimal(omsGoods.getOmsWidths().toString()));
            //高
            baseGoodsPageVo.setHeighs(new BigDecimal(omsGoods.getOmsHeighs().toString()));
            //净重
            baseGoodsPageVo.setNw(omsGoods.getOmsSuttle());
        }catch (Exception e){
            e.printStackTrace();
        }
        /**
         * 物料供应商信息(子)
         */
        List<BaseGoodsSupplyVo> supplyVos = new ArrayList<>();
        BaseGoodsSupplyVo supplyVo = new BaseGoodsSupplyVo();

        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String workNo = login.getWorkNo();
		Result<?> result = wmsFeign.listBaseUserConf(workNo, CommonConstant.USER_CONF_TYPE_DATA_AUTH);
		BaseUserConf dataisolation = new BaseUserConf();
		if (result.getCode() == 200){
			BaseUserConf baseUserConf = JSON.parseObject(result.getResult().toString(), BaseUserConf.class);
			if (baseUserConf != null) {
				dataisolation = baseUserConf;
			}
		}
        if (dataisolation != null && CollectionUtil.isNotEmpty(dataisolation.getSupplyNos())){
            //获取供应商
            Result<?> results = wmsFeign.listbaseSupply(dataisolation.getSupplyNo());
            if (results.getCode()==200){
                BaseSupplyVo baseSupplyVo = JSON.parseObject(results.getResult().toString(), BaseSupplyVo.class);
                if (baseSupplyVo!=null){
                    supplyVo.setWarehouseCode(omsGoods.getWarehouseCode());
                    /**供应商编码*/
                    supplyVo.setSupplyNo(baseSupplyVo.getSupplyNo());
                    /**供应商名称*/
                    supplyVo.setSupplierName(baseSupplyVo.getSupplyZhName());
                    /**供应商物料编码*/
                    supplyVo.setSupplyGoodsNo(omsGoods.getOmsGoodsCode());
                    /**堆码每层箱数*/
                    supplyVo.setDmNum(CommonConstant.WPS_TYPE_1);//先填默认值
                    /**每层箱数*/
                    supplyVo.setDmBoxNum(CommonConstant.WPS_TYPE_1);
                    /**每箱数量*/
                    supplyVo.setEachDBoxNum(CommonConstant.WPS_TYPE_1);
                    /**检验类型*/
                    supplyVo.setMianjianType(omsGoods.getMianjianType());
                }
            }
        }
        supplyVos.add(supplyVo);
        baseGoodsPageVo.setBaseGoodsSupplyList(supplyVos);
        return wmsFeign.addbaseGoods(baseGoodsPageVo);
    }
}
