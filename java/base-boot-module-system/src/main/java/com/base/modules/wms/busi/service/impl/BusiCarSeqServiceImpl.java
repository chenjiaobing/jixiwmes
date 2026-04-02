package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.busi.entity.BusiCarSeq;
import com.base.modules.wms.busi.entity.BusiIm;
import com.base.modules.wms.busi.mapper.BusiCarSeqMapper;
import com.base.modules.wms.busi.service.IBusiCarSeqService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;
import java.util.Map;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 车辆排队表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiCarSeqServiceImpl extends ServiceImpl<BusiCarSeqMapper, BusiCarSeq> implements IBusiCarSeqService {

    @Autowired
    private BusiCarSeqMapper carSeqMapper;
    @Autowired
    private IBusiTaskImService taskImService;
    @Override
    public void generateCarSeq(BusiIm busiIm) {
        BusiCarSeq carSeq = new BusiCarSeq();
        carSeq.setPlatformCode(busiIm.getPlatformCode());   // 月台编码	platform_code
//        carSeq.setPlatform();   // 月台名称	platform
        carSeq.setCarNo(busiIm.getCarNo());  // 车牌号	car_no
        carSeq.setDriver(busiIm.getDriver()); // 司机	driver
        carSeq.setDriverTel(busiIm.getDriverTel());  // 司机电话	driver_tel
        carSeq.setOrderStatus(CAR_SEQ_STATUS_ZT);    // 排队状态	order_status
        carSeq.setPriority(busiIm.getPriority());   // 优先级	priority
//        carSeq.setIsUrgent();   // 是否加急	is_urgent
//        carSeq.setApproUser();  // 审批人	appro_user
//        carSeq.setApproTime();  // 审批时间	appro_time
//        carSeq.setCheckUser();  // 登记人	check_user
//        carSeq.setCheckTime();// 登记时间	check_time
//        carSeq.setCheckIn();    // 登记入口	check_in
        carSeq.setIsYuyue(busiIm.getIsYuyue());     // 是否预约	is_yuyue
        carSeq.setPlanTime(busiIm.getExpectTime());  // 预约到达时间	plan_time

//        carSeq.setActLeaveTime();  // 实际开始时间	act_time
        carSeq.setStatus(TASK_STATUS_WWC); // 状态
        carSeq.setSupplierCode(busiIm.getSupplierCode());
        carSeq.setSupplierName(busiIm.getSupplierName());
        carSeq.setLinkNo(busiIm.getImNo());
        carSeq.setLinkType(busiIm.getOrderType());
        carSeq.setImNos(busiIm.getImNos());
        carSeqMapper.insert(carSeq);
    }

    /**
     * 物理删除排队信息通过收货单号
     * @param imNo
     */
    @Override
    public void deleteByImNo(String imNo) {
        carSeqMapper.deleteByImNo(imNo);
    }

    @Override
    public BusiCarSeq getByImNo(String imNo) {
        LambdaQueryWrapper<BusiCarSeq> qwCar = new LambdaQueryWrapper<>();
        qwCar.eq(BusiCarSeq::getLinkNo,imNo);
        return this.getOne(qwCar,false);
    }

    @Override
    public List<Map> getBusiCarSeqInfoByStatus(String carStatus) {
        return carSeqMapper.getBusiCarSeqInfoByStatus(carStatus);
    }

    @Override
    public List<Map> getBusiImInfo() {
        return carSeqMapper.getBusiImInfo();
    }

    @Override
    public List<Map> getWhtotalinfo() {
        return carSeqMapper.getWhtotalinfo();
    }

    @Override
    public List<Map> getUnShangjiaInfo(String tasktype) {
        return carSeqMapper.getUnShangjiaInfo(tasktype);
    }

    @Override
    public List<Map> getSupUseInfo() {
        return carSeqMapper.getSupUseInfo();
    }

    @Override
    public List<Map> getImUnCheck() {
        return carSeqMapper.getImUnCheck();
    }

    @Override
    public Map<String, String> getStatusTotal() {
        return carSeqMapper.getStatusTotal();
    }

    @Override
    public List<Map> getImBaoCheck() {
        return carSeqMapper.getImBaoCheck();
    }

    @Override
    public List<Map> getImSongCheck() {
        return carSeqMapper.getImSongCheck();
    }
}
