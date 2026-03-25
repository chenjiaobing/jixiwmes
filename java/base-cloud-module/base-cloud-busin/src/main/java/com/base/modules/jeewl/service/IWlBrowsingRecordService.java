package com.base.modules.jeewl.service;

import com.base.modules.jeewl.entity.WlBrowsingRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 浏览记录表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface IWlBrowsingRecordService extends IService<WlBrowsingRecord> {

    void saveWlBrowsingRecord(WlBrowsingRecord wlBrowsingRecord);
}
