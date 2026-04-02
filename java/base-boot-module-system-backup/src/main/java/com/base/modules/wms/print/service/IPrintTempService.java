package com.base.modules.wms.print.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.pdaapi.entity.ApiResultEntity;
import com.base.modules.wms.print.entity.PrintTemp;
import com.base.modules.wms.print.entity.PrintTempDetail;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: print_temp
 * @Author: base-boot
 * @Date:   2022-07-12
 * @Version: V1.0
 */
public interface IPrintTempService extends IService<PrintTemp> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(PrintTemp printTemp, List<PrintTempDetail> printTempDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(PrintTemp printTemp, List<PrintTempDetail> printTempDetailList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	/**
	 * 打印返回数据
	 * @param tempNo
	 * @return
	 */
    List<ApiResultEntity> getlist(String tempNo);

	/**
	 * 打印返回数据
	 * @param tempNo
	 * @return
	 */
    List<Map<String, Object>> getlist2(String tempNo, String query01);
	List<Map<String, Object>> getlistok(PrintTemp printTemp);
	/**
	 * 打印返回数据
	 * @param tempNo
	 * @return
	 */
    List<ApiResultEntity> getlist3(String tempNo, String query01, String query06);

}
