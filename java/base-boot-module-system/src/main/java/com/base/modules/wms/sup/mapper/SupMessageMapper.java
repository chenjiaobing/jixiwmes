package com.base.modules.wms.sup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.sup.entity.SupMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商消息通知表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Mapper
public interface SupMessageMapper extends BaseMapper<SupMessage> {

    /**
     * 查询未读消息数量
     * @param supplierCode 供应商编码
     * @return 未读消息数量
     */
    int countUnreadMessages(@Param("supplierCode") String supplierCode);

    /**
     * 查询消息列表
     * @param supplierCode 供应商编码
     * @param messageType 消息类型
     * @param isRead 是否已读
     * @param params 其他参数
     * @return 消息列表
     */
    List<SupMessage> selectMessageList(@Param("supplierCode") String supplierCode,
                                       @Param("messageType") String messageType,
                                       @Param("isRead") String isRead,
                                       @Param("params") Map<String, Object> params);

    /**
     * 批量标记为已读
     * @param messageIds 消息 ID 列表
     * @return 影响行数
     */
    int batchMarkAsRead(@Param("messageIds") List<String> messageIds);

    /**
     * 删除过期消息
     * @param days 天数 (删除 N 天前的消息)
     * @return 影响行数
     */
    int deleteExpiredMessages(@Param("days") int days);
}
