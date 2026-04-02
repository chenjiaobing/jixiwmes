package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 入库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiImInfoService extends IService<BusiImInfo> {

	List<BusiImInfo> selectByMainId(String mainId);

    List<BusiImInfo> getListJoinIm();

    BusiImInfo getByImNoLineItemNo(String linkNo, String linkLineItemNo);

    int updateImSta(String imNo,String im_Sta);

    int  updateState(String imNos);

    int saveState(String linkNo,String imNos);

    int updateStates(String imNo,String fileUrl);

    int  updateStatePda(String query01,String stat);

    void updateStateXiajia(String query10, String stat);

    Page<BusiImInfo> getImInfoJoinImList(Page<BusiImInfo> page, BusiImInfo imInfo);
}
