package com.base.modules.system.service;

import com.base.modules.system.entity.SysAnnouncement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 系统通告表
 * @Author: base-boot
 * @Date:  2019-01-02
 * @Version: V1.0
 */
public interface ISysAnnouncementService extends IService<SysAnnouncement> {

	void saveAnnouncement(SysAnnouncement sysAnnouncement);

	boolean upDateAnnouncement(SysAnnouncement sysAnnouncement);

	void saveSysAnnouncement(String title, String msgContent);

	Page<SysAnnouncement> querySysCementPageByUserId(Page<SysAnnouncement> page, String userId, String msgCategory);


}
