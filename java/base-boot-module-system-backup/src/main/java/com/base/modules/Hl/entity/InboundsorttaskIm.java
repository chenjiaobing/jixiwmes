package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName INBOUNDSORTTASK_IM
 */
@TableName(value ="INBOUNDSORTTASK_IM")
@Data
public class InboundsorttaskIm implements Serializable {
    /**
     * 主键ID
     */
    @TableId
    private String id;

    /**
     * 入库日期yyyy-MM-dd
     */
    private String inbounddate;

    /**
     * 码垛类型：自动，人工
     */
    private String docktype;

    /**
     * 存储区域：H , L
     */
    private String inboundarea;

    /**
     * 入库单号
     */
    private String ordernum;

    /**
     * 顺序号
     */
    private Long planno;

    /**
     * 一号工程码
     */
    private String onecode;

    /**
     * 每托箱数
     */
    private String mtrrateqty;

    /**
     * 每箱条数
     */
    private String trayProp;

    /**
     * 垛型
     */
    private String trayType;

    /**
     * 物料编码
     */
    private String itemid;

    /**
     * 物料名称
     */
    private String itemname;

    /**
     * 总箱数
     */
    private String itemtotalqty;

    /**
     * 当前箱数
     */
    private String qty;

    /**
     * 每箱长度
     */
    private String plength;

    /**
     * 每箱宽度
     */
    private String pwidth;

    /**
     * 每箱高度
     */
    private String pheigth;

    /**
     * 每箱重量
     */
    private String pweight;

    /**
     * 是否过扫描
     */
    private String scaned;

    /**
     * 扫描时间
     */
    private Date scantime;

    /**
     * 创建时间
     */
    private Date createtime;

    /**
     * 完成时间
     */
    private Date finishtime;

    /**
     * 任务状态
     */
    private String status;

    /**
     * 件烟码
     */
    private String piecebarcode;

    /**
     * 扫描重量
     */
    private String scanedweight;

    /**
     * 卸货月台
     */
    private String platId;

    /**
     * 
     */
    private String field1;

    /**
     * 
     */
    private String field2;

    /**
     * 
     */
    private Long field3;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        InboundsorttaskIm other = (InboundsorttaskIm) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getInbounddate() == null ? other.getInbounddate() == null : this.getInbounddate().equals(other.getInbounddate()))
            && (this.getDocktype() == null ? other.getDocktype() == null : this.getDocktype().equals(other.getDocktype()))
            && (this.getInboundarea() == null ? other.getInboundarea() == null : this.getInboundarea().equals(other.getInboundarea()))
            && (this.getOrdernum() == null ? other.getOrdernum() == null : this.getOrdernum().equals(other.getOrdernum()))
            && (this.getPlanno() == null ? other.getPlanno() == null : this.getPlanno().equals(other.getPlanno()))
            && (this.getOnecode() == null ? other.getOnecode() == null : this.getOnecode().equals(other.getOnecode()))
            && (this.getMtrrateqty() == null ? other.getMtrrateqty() == null : this.getMtrrateqty().equals(other.getMtrrateqty()))
            && (this.getTrayProp() == null ? other.getTrayProp() == null : this.getTrayProp().equals(other.getTrayProp()))
            && (this.getTrayType() == null ? other.getTrayType() == null : this.getTrayType().equals(other.getTrayType()))
            && (this.getItemid() == null ? other.getItemid() == null : this.getItemid().equals(other.getItemid()))
            && (this.getItemname() == null ? other.getItemname() == null : this.getItemname().equals(other.getItemname()))
            && (this.getItemtotalqty() == null ? other.getItemtotalqty() == null : this.getItemtotalqty().equals(other.getItemtotalqty()))
            && (this.getQty() == null ? other.getQty() == null : this.getQty().equals(other.getQty()))
            && (this.getPlength() == null ? other.getPlength() == null : this.getPlength().equals(other.getPlength()))
            && (this.getPwidth() == null ? other.getPwidth() == null : this.getPwidth().equals(other.getPwidth()))
            && (this.getPheigth() == null ? other.getPheigth() == null : this.getPheigth().equals(other.getPheigth()))
            && (this.getPweight() == null ? other.getPweight() == null : this.getPweight().equals(other.getPweight()))
            && (this.getScaned() == null ? other.getScaned() == null : this.getScaned().equals(other.getScaned()))
            && (this.getPiecebarcode() == null ? other.getPiecebarcode() == null : this.getPiecebarcode().equals(other.getPiecebarcode()))
            && (this.getScanedweight() == null ? other.getScanedweight() == null : this.getScanedweight().equals(other.getScanedweight()))
            && (this.getPlatId() == null ? other.getPlatId() == null : this.getPlatId().equals(other.getPlatId()))
            && (this.getScantime() == null ? other.getScantime() == null : this.getScantime().equals(other.getScantime()))
            && (this.getCreatetime() == null ? other.getCreatetime() == null : this.getCreatetime().equals(other.getCreatetime()))
            && (this.getFinishtime() == null ? other.getFinishtime() == null : this.getFinishtime().equals(other.getFinishtime()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getField1() == null ? other.getField1() == null : this.getField1().equals(other.getField1()))
            && (this.getField2() == null ? other.getField2() == null : this.getField2().equals(other.getField2()))
            && (this.getField3() == null ? other.getField3() == null : this.getField3().equals(other.getField3()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getInbounddate() == null) ? 0 : getInbounddate().hashCode());
        result = prime * result + ((getDocktype() == null) ? 0 : getDocktype().hashCode());
        result = prime * result + ((getInboundarea() == null) ? 0 : getInboundarea().hashCode());
        result = prime * result + ((getOrdernum() == null) ? 0 : getOrdernum().hashCode());
        result = prime * result + ((getPlanno() == null) ? 0 : getPlanno().hashCode());
        result = prime * result + ((getOnecode() == null) ? 0 : getOnecode().hashCode());
        result = prime * result + ((getMtrrateqty() == null) ? 0 : getMtrrateqty().hashCode());
        result = prime * result + ((getTrayProp() == null) ? 0 : getTrayProp().hashCode());
        result = prime * result + ((getTrayType() == null) ? 0 : getTrayType().hashCode());
        result = prime * result + ((getItemid() == null) ? 0 : getItemid().hashCode());
        result = prime * result + ((getItemname() == null) ? 0 : getItemname().hashCode());
        result = prime * result + ((getItemtotalqty() == null) ? 0 : getItemtotalqty().hashCode());
        result = prime * result + ((getQty() == null) ? 0 : getQty().hashCode());
        result = prime * result + ((getPlength() == null) ? 0 : getPlength().hashCode());
        result = prime * result + ((getPwidth() == null) ? 0 : getPwidth().hashCode());
        result = prime * result + ((getPheigth() == null) ? 0 : getPheigth().hashCode());
        result = prime * result + ((getPweight() == null) ? 0 : getPweight().hashCode());
        result = prime * result + ((getScaned() == null) ? 0 : getScaned().hashCode());
        result = prime * result + ((getScanedweight() == null) ? 0 : getScanedweight().hashCode());
        result = prime * result + ((getPiecebarcode() == null) ? 0 : getPiecebarcode().hashCode());
        result = prime * result + ((getPlatId() == null) ? 0 : getPlatId().hashCode());
        result = prime * result + ((getScantime() == null) ? 0 : getScantime().hashCode());
        result = prime * result + ((getCreatetime() == null) ? 0 : getCreatetime().hashCode());
        result = prime * result + ((getFinishtime() == null) ? 0 : getFinishtime().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getField1() == null) ? 0 : getField1().hashCode());
        result = prime * result + ((getField2() == null) ? 0 : getField2().hashCode());
        result = prime * result + ((getField3() == null) ? 0 : getField3().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", inbounddate=" + inbounddate +
                ", docktype=" + docktype +
                ", inboundarea=" + inboundarea +
                ", ordernum=" + ordernum +
                ", planno=" + planno +
                ", onecode=" + onecode +
                ", mtrrateqty=" + mtrrateqty +
                ", trayProp=" + trayProp +
                ", trayType=" + trayType +
                ", itemid=" + itemid +
                ", itemname=" + itemname +
                ", itemtotalqty=" + itemtotalqty +
                ", qty=" + qty +
                ", plength=" + plength +
                ", pwidth=" + pwidth +
                ", pheigth=" + pheigth +
                ", pweight=" + pweight +
                ", scaned=" + scaned +
                ", piecebarcode=" + piecebarcode +
                ", scanedweight=" + scanedweight +
                ", platId=" + platId +
                ", scantime=" + scantime +
                ", createtime=" + createtime +
                ", finishtime=" + finishtime +
                ", status=" + status +
                ", field1=" + field1 +
                ", field2=" + field2 +
                ", field3=" + field3 +
                ", serialVersionUID=" + serialVersionUID +
                "]";
        return sb;
    }
}
