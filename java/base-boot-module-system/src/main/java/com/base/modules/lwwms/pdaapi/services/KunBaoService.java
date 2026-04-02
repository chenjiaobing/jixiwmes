package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 捆包服务类
 * 
 * 功能描述：处理 PDA 捆包业务逻辑
 * - 捆包保存和验证
 * - 物料序列号管理
 * - 合板标签打印
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KunBaoService {

    @Autowired
    private IBusiImBoxService busiImBoxService;

    /**
     * 捆包保存主方法
     * 
     * @param apiEntity API 请求参数
     * @return 空字符串
     */
    public String sxkunbaobaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 物料_SN
        String query04 = apiEntity.getQuery04(); // 新叉板
        String query06 = apiEntity.getQuery06(); // 交货单
        String query07 = apiEntity.getQuery07(); // 包数
        String query08 = apiEntity.getQuery08(); // 仓库
        String query10 = apiEntity.getQuery10(); // 打印机 IP
        String query11 = apiEntity.getQuery11(); // 唛头流水

        log.info("捆包保存开始，query03={}, query04={}, query06={}", query03, query04, query06);
        
        try {
            // 1. 参数验证
            if (StrUtil.isBlank(query03)) {
                throw new JeecgBootException("T001(001): 物料序列号不能为空");
            }
            if (StrUtil.isBlank(query04)) {
                throw new JeecgBootException("T001(002): 新叉板号不能为空");
            }
            if (StrUtil.isBlank(query06)) {
                throw new JeecgBootException("T001(003): 交货单号不能为空");
            }
            
            // 2. 解析序列号（逗号分隔）
            String[] serialNumbers = query03.split(",");
            List<String> snList = new ArrayList<>();
            for (String sn : serialNumbers) {
                if (StrUtil.isNotBlank(sn)) {
                    snList.add(sn.trim());
                }
            }
            
            if (CollectionUtil.isEmpty(snList)) {
                throw new JeecgBootException("T001(004): 有效的物料序列号不能为空");
            }
            
            // 3. 查询现有的箱记录
            LambdaQueryWrapper<BusiImBox> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(BusiImBox::getSerialNumber, snList);
            queryWrapper.eq(BusiImBox::getLinkNo, query06); // 交货单号
            List<BusiImBox> existingBoxes = busiImBoxService.list(queryWrapper);
            
            if (CollectionUtil.isEmpty(existingBoxes)) {
                throw new JeecgBootException("T001(005): 未找到对应的箱记录，请检查序列号和交货单号");
            }
            
            // 4. 更新箱记录的叉板号
            List<BusiImBox> updateList = new ArrayList<>();
            for (BusiImBox box : existingBoxes) {
                box.setStackNo(query04); // 更新箱号/叉板号
                updateList.add(box);
            }
            
            // 5. 批量更新
            boolean updateSuccess = busiImBoxService.updateBatchById(updateList);
            if (!updateSuccess) {
                throw new JeecgBootException("T001(006): 更新捆包记录失败");
            }
            
            log.info("捆包保存成功，更新{}条记录", updateList.size());
            
            // 6. TODO: 如果需要打印标签，调用打印服务
            // if (needPrintLabel) {
            //     printService.printPalletLabel(query04, query10, query11);
            // }
            
        } catch (JeecgBootException e) {
            log.error("捆包保存失败：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("捆包保存异常", e);
            throw new JeecgBootException("T001(999): 捆包保存失败：" + e.getMessage());
        }
        
        return "";
    }
}
