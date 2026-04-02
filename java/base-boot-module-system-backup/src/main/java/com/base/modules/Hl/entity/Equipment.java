package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName EQUIPMENT
 */
@TableName(value ="EQUIPMENT")
@Data
public class Equipment implements Serializable {
    /**
     * 
     */
    @TableId
    private String equipmentnumber;

    /**
     * 
     */
    private String description;

    /**
     * 
     */
    private String statecode;

    /**
     * 
     */
    private String runcode;

    /**
     * 
     */
    private String typecode;

    /**
     * 
     */
    private String wcsposition;

    /**
     * 
     */
    private Date updatetime;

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
    private String field3;

    /**
     * 
     */
    private String errordesc;

    @Dict(dicCode = "is_equipmentstatus")
    private String equipmentstatus;
    /**绑定巷道*/
    private Integer attr1;
    private String attr2;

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
        Equipment other = (Equipment) that;
        return (this.getEquipmentnumber() == null ? other.getEquipmentnumber() == null : this.getEquipmentnumber().equals(other.getEquipmentnumber()))
            && (this.getDescription() == null ? other.getDescription() == null : this.getDescription().equals(other.getDescription()))
            && (this.getStatecode() == null ? other.getStatecode() == null : this.getStatecode().equals(other.getStatecode()))
            && (this.getRuncode() == null ? other.getRuncode() == null : this.getRuncode().equals(other.getRuncode()))
            && (this.getTypecode() == null ? other.getTypecode() == null : this.getTypecode().equals(other.getTypecode()))
            && (this.getWcsposition() == null ? other.getWcsposition() == null : this.getWcsposition().equals(other.getWcsposition()))
            && (this.getEquipmentstatus() == null ? other.getEquipmentstatus() == null : this.getEquipmentstatus().equals(other.getEquipmentstatus()))
            && (this.getUpdatetime() == null ? other.getUpdatetime() == null : this.getUpdatetime().equals(other.getUpdatetime()))
            && (this.getField1() == null ? other.getField1() == null : this.getField1().equals(other.getField1()))
            && (this.getField2() == null ? other.getField2() == null : this.getField2().equals(other.getField2()))
            && (this.getField3() == null ? other.getField3() == null : this.getField3().equals(other.getField3()))
            && (this.getErrordesc() == null ? other.getErrordesc() == null : this.getErrordesc().equals(other.getErrordesc()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getEquipmentnumber() == null) ? 0 : getEquipmentnumber().hashCode());
        result = prime * result + ((getDescription() == null) ? 0 : getDescription().hashCode());
        result = prime * result + ((getStatecode() == null) ? 0 : getStatecode().hashCode());
        result = prime * result + ((getRuncode() == null) ? 0 : getRuncode().hashCode());
        result = prime * result + ((getTypecode() == null) ? 0 : getTypecode().hashCode());
        result = prime * result + ((getWcsposition() == null) ? 0 : getWcsposition().hashCode());
        result = prime * result + ((getEquipmentstatus() == null) ? 0 : getEquipmentstatus().hashCode());
        result = prime * result + ((getUpdatetime() == null) ? 0 : getUpdatetime().hashCode());
        result = prime * result + ((getField1() == null) ? 0 : getField1().hashCode());
        result = prime * result + ((getField2() == null) ? 0 : getField2().hashCode());
        result = prime * result + ((getField3() == null) ? 0 : getField3().hashCode());
        result = prime * result + ((getErrordesc() == null) ? 0 : getErrordesc().hashCode());
        return result;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", equipmentnumber=" + equipmentnumber +
                ", description=" + description +
                ", statecode=" + statecode +
                ", runcode=" + runcode +
                ", typecode=" + typecode +
                ", wcsposition=" + wcsposition +
                ", equipmentstatus=" + equipmentstatus +
                ", updatetime=" + updatetime +
                ", field1=" + field1 +
                ", field2=" + field2 +
                ", field3=" + field3 +
                ", errordesc=" + errordesc +
                ", serialVersionUID=" + serialVersionUID +
                "]";
        return sb;
    }
}