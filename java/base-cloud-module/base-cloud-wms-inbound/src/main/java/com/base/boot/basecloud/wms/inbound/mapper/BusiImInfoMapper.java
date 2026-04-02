package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.inbound.entity.BusiImInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 入库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiImInfoMapper extends BaseMapper<BusiImInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BusiImInfo> selectByMainId(@Param("mainId") String mainId);

    List<BusiImInfo> getListJoinIm();

	int updateImSta(String imNo, String im_sta);

    int updateState(String imNos);

    int saveState(String linkNo, String imNos);

    int updateStates(String imNo,String fileUrl);

    int updateStatePda(String imNo,String stat);

    void updateStatePdaXiajia(String query10, String stat);

    List<BusiImInfo> perform(@Param("linkNo") String linkNo);

    Page<BusiImInfo> getImInfoJoinImList(Page<BusiImInfo> page,@Param("param") BusiImInfo param);
}
