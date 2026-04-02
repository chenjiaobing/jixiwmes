package com.base.modules.jeeoms.feign;

import com.base.common.api.vo.Result;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BaseGoodsPageVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiImPageVo;
import com.base.modules.jeeoms.upsEntity.vo.wmsVo.BusiOmPageVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月25日 10:46
 */
@FeignClient(value = "base-system")
@Component
public interface WmsFeign {

    /**
     * 查询入库预约单据
     * @param id
     * @return
     */
    @GetMapping(value = "/busi/busiIm/queryById")
    Result<?> queryPageList(@RequestParam(name="id",required=true) String id);

    /**
     * 新增入库预约单据
     * @param busiImPageVo
     * @return
     */
    @PostMapping(value = "/busi/busiIm/add")
    Result<?> addbusiIm(@RequestBody BusiImPageVo busiImPageVo);

    /**
     * 新增出库预约单据
     * @param busiOmPageVo
     * @return
     */
    @PostMapping(value = "/busi/busiOm/add")
    Result<?> addbusiOm(@RequestBody BusiOmPageVo busiOmPageVo);

    /**
     * 新增出库预约单据
     * @param busiOmPageVo
     * @return
     */
    @PostMapping(value = "/busi/busiOm/adds")
    Result<?> addbusiOms(@RequestBody BusiOmPageVo busiOmPageVo);

    /**
     * 新增出库预约单据
     * @param baseGoodsPageVo
     * @return
     */
    @PostMapping(value = "/base/baseGoods/add")
    Result<?> addbaseGoods(@RequestBody BaseGoodsPageVo baseGoodsPageVo);

    /**
     * 查询供应商
     * @param supplyNo
     * @return
     */
    @GetMapping(value = "/base/baseSupply/listBaseSupply")
    Result<?> listbaseSupply(@RequestParam(name="supplyNo", defaultValue="1") String supplyNo);




    /**
     * 查询供应商用户
     * @return
     */
    @GetMapping(value = "/base/baseUser/listBaseUserConf")
    Result<?> listBaseUserConf(@RequestParam(name="workNo") String workNo,
                               @RequestParam(name="confItemType") String confItemType);


    /**
     * 查询仓库
     * @return
     */
    @GetMapping(value = "/wmsConfig/confWh/listConfWh")
    Result<?> listConfWh(@RequestParam(name="warehouseCode") String warehouseCode);


}
