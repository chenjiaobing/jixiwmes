package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 出库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiOmInfoService extends IService<BusiOmInfo> {

    List<BusiOmInfo> getBusiOmInfoBcNo(@Param("ids") List<String> ids);

	List<BusiOmInfo>     selectByMainId(String mainId);

    Page<BusiOmInfo> getBusiOmInfoPage(Page<BusiOmInfo> page, BusiOmInfo busiOm);

    Integer getPlanNumAll(ShujuReportVo record);

    Integer getExpressNoGroupBy(String omNo);

    Page<BusiOmInfo> getOmInfoJoinOmList(Page<BusiOmInfo> page, BusiOmInfo omInfo);

    BusiOmInfo getByLineItemNo(String omNo, String lineItemNo);
}
