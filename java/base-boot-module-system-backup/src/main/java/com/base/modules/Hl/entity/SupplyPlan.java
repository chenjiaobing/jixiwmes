package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.persistence.PrimaryKeyJoinColumn;
import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName SUPPLY_PLAN
 */
@TableName(value ="SUPPLY_PLAN")
@Data
public class SupplyPlan implements Serializable {
    /**
     * 分拣日期
     */
    @PrimaryKeyJoinColumn
    private String pickdate;

    /**
     * 分拣批次
     */
    @PrimaryKeyJoinColumn
    private String batchno;

    /**
     * 分拣线
     */
    @PrimaryKeyJoinColumn
    private String sortlinecode;

    /**
     * 补货顺序
     */
    @PrimaryKeyJoinColumn
    private Integer planno;

    /**
     * 烟仓号
     */
    private Integer channelid;

    /**
     * 卷烟编码
     */
    private String productcode;

    /**
     * 卷烟名称
     */
    private String productname;

    /**
     * 件烟码
     */
    private String piecebitcode;

    /**
     * 补货数量
     */
    private Integer quantity;

    /**
     * 扫描枪状态
     */
    private String scanstatus1;

    /**
     * 
     */
    private Date scantime1;

    /**
     * 补货状态
     */
    private String supplystatus;

    /**
     * 
     */
    private Date supplytime;

    /**
     * 
     */
    private String createtime;

    /**
     * 
     */
    private Integer exitno;

    /**
     * 
     */
    private String hoststatus;

    /**
     * 首轮补货
     */
    private Integer firstround;

    /**
     * 
     */
    private Integer sortpickno;

    /**
     * 
     */
    private Integer sortpicknoflag;

    /**
     * 
     */
    private Integer realplanno;

    /**
     * 补货方式 1手动，0自动
     */
    private String manualautosupply;

    /**
     * 
     */
    private String scanstatus2;

    /**
     * 
     */
    private Date scantime2;

    /**
     * 
     */
    private String scanstatus3;

    /**
     * 
     */
    private Date scantime3;

    /**
     * 
     */
    private String mergestatus;

    /**
     * 
     */
    private Integer sublineid;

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
        SupplyPlan other = (SupplyPlan) that;
        return (this.getPickdate() == null ? other.getPickdate() == null : this.getPickdate().equals(other.getPickdate()))
            && (this.getBatchno() == null ? other.getBatchno() == null : this.getBatchno().equals(other.getBatchno()))
            && (this.getSortlinecode() == null ? other.getSortlinecode() == null : this.getSortlinecode().equals(other.getSortlinecode()))
            && (this.getPlanno() == null ? other.getPlanno() == null : this.getPlanno().equals(other.getPlanno()))
            && (this.getChannelid() == null ? other.getChannelid() == null : this.getChannelid().equals(other.getChannelid()))
            && (this.getProductcode() == null ? other.getProductcode() == null : this.getProductcode().equals(other.getProductcode()))
            && (this.getProductname() == null ? other.getProductname() == null : this.getProductname().equals(other.getProductname()))
            && (this.getPiecebitcode() == null ? other.getPiecebitcode() == null : this.getPiecebitcode().equals(other.getPiecebitcode()))
            && (this.getQuantity() == null ? other.getQuantity() == null : this.getQuantity().equals(other.getQuantity()))
            && (this.getScanstatus1() == null ? other.getScanstatus1() == null : this.getScanstatus1().equals(other.getScanstatus1()))
            && (this.getScantime1() == null ? other.getScantime1() == null : this.getScantime1().equals(other.getScantime1()))
            && (this.getSupplystatus() == null ? other.getSupplystatus() == null : this.getSupplystatus().equals(other.getSupplystatus()))
            && (this.getSupplytime() == null ? other.getSupplytime() == null : this.getSupplytime().equals(other.getSupplytime()))
            && (this.getCreatetime() == null ? other.getCreatetime() == null : this.getCreatetime().equals(other.getCreatetime()))
            && (this.getExitno() == null ? other.getExitno() == null : this.getExitno().equals(other.getExitno()))
            && (this.getHoststatus() == null ? other.getHoststatus() == null : this.getHoststatus().equals(other.getHoststatus()))
            && (this.getFirstround() == null ? other.getFirstround() == null : this.getFirstround().equals(other.getFirstround()))
            && (this.getSortpickno() == null ? other.getSortpickno() == null : this.getSortpickno().equals(other.getSortpickno()))
            && (this.getSortpicknoflag() == null ? other.getSortpicknoflag() == null : this.getSortpicknoflag().equals(other.getSortpicknoflag()))
            && (this.getRealplanno() == null ? other.getRealplanno() == null : this.getRealplanno().equals(other.getRealplanno()))
            && (this.getManualautosupply() == null ? other.getManualautosupply() == null : this.getManualautosupply().equals(other.getManualautosupply()))
            && (this.getScanstatus2() == null ? other.getScanstatus2() == null : this.getScanstatus2().equals(other.getScanstatus2()))
            && (this.getScantime2() == null ? other.getScantime2() == null : this.getScantime2().equals(other.getScantime2()))
            && (this.getScanstatus3() == null ? other.getScanstatus3() == null : this.getScanstatus3().equals(other.getScanstatus3()))
            && (this.getScantime3() == null ? other.getScantime3() == null : this.getScantime3().equals(other.getScantime3()))
            && (this.getMergestatus() == null ? other.getMergestatus() == null : this.getMergestatus().equals(other.getMergestatus()))
            && (this.getSublineid() == null ? other.getSublineid() == null : this.getSublineid().equals(other.getSublineid()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getPickdate() == null) ? 0 : getPickdate().hashCode());
        result = prime * result + ((getBatchno() == null) ? 0 : getBatchno().hashCode());
        result = prime * result + ((getSortlinecode() == null) ? 0 : getSortlinecode().hashCode());
        result = prime * result + ((getPlanno() == null) ? 0 : getPlanno().hashCode());
        result = prime * result + ((getChannelid() == null) ? 0 : getChannelid().hashCode());
        result = prime * result + ((getProductcode() == null) ? 0 : getProductcode().hashCode());
        result = prime * result + ((getProductname() == null) ? 0 : getProductname().hashCode());
        result = prime * result + ((getPiecebitcode() == null) ? 0 : getPiecebitcode().hashCode());
        result = prime * result + ((getQuantity() == null) ? 0 : getQuantity().hashCode());
        result = prime * result + ((getScanstatus1() == null) ? 0 : getScanstatus1().hashCode());
        result = prime * result + ((getScantime1() == null) ? 0 : getScantime1().hashCode());
        result = prime * result + ((getSupplystatus() == null) ? 0 : getSupplystatus().hashCode());
        result = prime * result + ((getSupplytime() == null) ? 0 : getSupplytime().hashCode());
        result = prime * result + ((getCreatetime() == null) ? 0 : getCreatetime().hashCode());
        result = prime * result + ((getExitno() == null) ? 0 : getExitno().hashCode());
        result = prime * result + ((getHoststatus() == null) ? 0 : getHoststatus().hashCode());
        result = prime * result + ((getFirstround() == null) ? 0 : getFirstround().hashCode());
        result = prime * result + ((getSortpickno() == null) ? 0 : getSortpickno().hashCode());
        result = prime * result + ((getSortpicknoflag() == null) ? 0 : getSortpicknoflag().hashCode());
        result = prime * result + ((getRealplanno() == null) ? 0 : getRealplanno().hashCode());
        result = prime * result + ((getManualautosupply() == null) ? 0 : getManualautosupply().hashCode());
        result = prime * result + ((getScanstatus2() == null) ? 0 : getScanstatus2().hashCode());
        result = prime * result + ((getScantime2() == null) ? 0 : getScantime2().hashCode());
        result = prime * result + ((getScanstatus3() == null) ? 0 : getScanstatus3().hashCode());
        result = prime * result + ((getScantime3() == null) ? 0 : getScantime3().hashCode());
        result = prime * result + ((getMergestatus() == null) ? 0 : getMergestatus().hashCode());
        result = prime * result + ((getSublineid() == null) ? 0 : getSublineid().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", pickdate=" + pickdate +
                ", batchno=" + batchno +
                ", sortlinecode=" + sortlinecode +
                ", planno=" + planno +
                ", channelid=" + channelid +
                ", productcode=" + productcode +
                ", productname=" + productname +
                ", piecebitcode=" + piecebitcode +
                ", quantity=" + quantity +
                ", scanstatus1=" + scanstatus1 +
                ", scantime1=" + scantime1 +
                ", supplystatus=" + supplystatus +
                ", supplytime=" + supplytime +
                ", createtime=" + createtime +
                ", exitno=" + exitno +
                ", hoststatus=" + hoststatus +
                ", firstround=" + firstround +
                ", sortpickno=" + sortpickno +
                ", sortpicknoflag=" + sortpicknoflag +
                ", realplanno=" + realplanno +
                ", manualautosupply=" + manualautosupply +
                ", scanstatus2=" + scanstatus2 +
                ", scantime2=" + scantime2 +
                ", scanstatus3=" + scanstatus3 +
                ", scantime3=" + scantime3 +
                ", mergestatus=" + mergestatus +
                ", sublineid=" + sublineid +
                ", serialVersionUID=" + serialVersionUID +
                "]";
        return sb;
    }
}