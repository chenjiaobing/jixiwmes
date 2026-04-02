package com.base.boot.basecloud.wms.outbound.mapper;

import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.outbound.entity.BusiOmInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.boot.basecloud.wms.outbound.vo.ShujuReportVo;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 出库详细表
 * @Author: base-boot c5668
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiOmInfoMapper extends BaseMapper<BusiOmInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);
	boolean deleteByMainIdOracle(@Param("mainId") String mainId);

	List<BusiOmInfo> selectByMainId(@Param("mainId") String mainId);

    Page<BusiOmInfo> getBusiOmInfoPage(Page<BusiOmInfo> page,@Param("busiOm") BusiOmInfo busiOm);
    List<BusiOmInfo> getBusiOmInfoBcNo(@Param("ids") List<String> ids);

	Integer getPlanNumAll(@Param("param") ShujuReportVo param);

	Integer getExpressNoGroupBy(@Param("omNo") String omNo);

    void saveState(String omsOrderid, String omNo);

	Page<BusiOmInfo> getOmInfoJoinOmList(Page<BusiOmInfo> page,@Param("param") BusiOmInfo omInfo);
}
