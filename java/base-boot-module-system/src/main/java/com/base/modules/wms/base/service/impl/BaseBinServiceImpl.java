package com.base.modules.wms.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.mapper.BaseBinMapper;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.base.modules.wms.config.service.IConfStrategyGrOrderByService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseBinServiceImpl extends ServiceImpl<BaseBinMapper, BaseBin> implements IBaseBinService {

    @Autowired
    private IConfStrategyGrOrderByService confStrategyGrOrderByService;
    @Autowired
    private BaseBinMapper binMapper;

    @Override
    public BaseBin getByBinNoOrRfid(String binNo) {
        if (StringUtils.isBlank(binNo)){
            return null;
        }
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getBinNo,binNo)
                        .or()
                .eq(BaseBin::getRfid,binNo)
                .or()
                .eq(BaseBin::getBinBarCode,binNo);
        return this.getOne(qwBin,false);
    }
    @Override
    public BaseBin getByBinNoOrRfid(String binNo,String WhNo) {
        if (StringUtils.isBlank(binNo)){
            return null;
        }
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getWarehouseCode,WhNo);
        qwBin.and(q -> {
            q.eq(BaseBin::getBinNo,binNo)
                    .or().eq(BaseBin::getRfid,binNo)
                    .or().eq(BaseBin::getBinBarCode,binNo);
        });
        return this.getOne(qwBin,false);
    }
    @Override
    public String getOverflowBinNumBySupplyNo(String supplierCode) {
        return binMapper.getOverflowBinNumBySupplyNo(supplierCode);
    }

    /**
     * Attr5为设备编号
     * @param macNo
     * @return
     */
    @Override
    public BaseBin getByMacNo(String macNo) {
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getAttr5,macNo);

        return this.getOne(qwBin,false);
    }

    @Override
    public List<BaseBin> getBinsByStorTypeNo(String storTypeNo,String warehouseCode) {
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getGoodsStorTypeNo,storTypeNo);
        qwBin.eq(BaseBin::getWarehouseCode,warehouseCode);
        return list(qwBin);
    }

    @Override
    public List<BaseBin> getBlankBinListXYZOrderBy(String warehouseCode, String storeType, List<String> excBinNos, String roadWay, List<String> binArea, String materialCode, String row) {
        ConfStrategyGrOrderBy confStrategyGrOrderBy = confStrategyGrOrderByService.getByWhNoStoreType(warehouseCode,storeType);
        String orderBy = "";
        if (confStrategyGrOrderBy != null){
            String attr5 = confStrategyGrOrderBy.getAttr5();
            if (StringUtils.isNotBlank(attr5)){
                orderBy = attr5;
            }
        }
        if (StringUtils.isBlank(orderBy)){
            orderBy = "ORDER BY A.BIN_GROUP ASC,A.AXIS_A DESC,A.AXIS_Z ASC,A.AXIS_Z0 DESC,A.AXIS_Y ASC,A.AXIS_X ASC";
        }
        return binMapper.selectBlankBinListXYZOrderBy(warehouseCode,storeType,excBinNos,roadWay,orderBy,binArea,materialCode,row);
    }
    public void updateAttr2ByBinNo(String binNo, String status) {
        if (StringUtils.isNotBlank(binNo)){
            String binNoLike = binNo.substring(0, binNo.length() - 1);
            LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
            qwBin.likeRight(BaseBin::getBinNo,binNoLike);
            List<BaseBin> binList = this.list(qwBin);
            for (BaseBin baseBin : binList) {
                baseBin.setAttr2(status);
            }
            this.updateBatchById(binList);
        }
    }
}
