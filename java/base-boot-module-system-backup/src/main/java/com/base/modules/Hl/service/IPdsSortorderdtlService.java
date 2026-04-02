package com.base.modules.Hl.service;

import com.base.modules.Hl.entity.PdsSortorderdtl;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: pds_sortorderdtl
 * @Author: base-boot
 * @Date:   2023-10-12
 * @Version: V1.0
 */
public interface IPdsSortorderdtlService extends IService<PdsSortorderdtl> {

	List<PdsSortorderdtl> selectByMainId(String mainId);
}
