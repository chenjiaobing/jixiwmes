package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * 表内容实体类
 * 用于定义打印模板中的表内容信息
 */
@ApiModel(value = "表内容", description = "表内容")
public class TableRow {
    @ApiModelProperty(value = "第几行")
    private String rowNum;
    
    @ApiModelProperty(value = "内容列表")
    private List<TableContent> tableContentList = new ArrayList<>();

    public String getRowNum() {
        return rowNum;
    }

    public void setRowNum(String rowNum) {
        this.rowNum = rowNum;
    }

    public List<TableContent> getTableContentList() {
        return tableContentList;
    }

    public void setTableContentList(List<TableContent> tableContentList) {
        this.tableContentList = tableContentList;
    }

    /**
     * 添加表格内容到列表
     * @param tableContent 表格内容对象
     */
    public void addTableContent(TableContent tableContent) {
        this.tableContentList.add(tableContent);
    }

    /**
     * 清空表格内容列表
     */
    public void clearTableContentList() {
        this.tableContentList.clear();
    }
}
