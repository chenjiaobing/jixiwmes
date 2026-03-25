package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.models.auth.In;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 分拣线二号
 * @TableName V_SORTING_LINE_TWO
 */
@Data
@TableName("V_SORTING_LINE_TWO")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="V_SORTING_LINE_TWO对象", description="分拣线二号")
public class VSortingLineTwo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日期
     */
    private String pickdate;

    /**
     * 批次
     */
    private String batchno;

    /**
     * 卷烟编码
     */
    private String productcode;

    /**
     * 卷烟名称
     */
    private String productname;

    /**
     * 订单量
     */
    private String pickqty;

    /**
     *库存
     */
    private String remaincapacity;

    /**
     *缺货
     */
    private String lessqtytiao;

    /**
     *补货数
     */
    private Integer needqtytiao;
}