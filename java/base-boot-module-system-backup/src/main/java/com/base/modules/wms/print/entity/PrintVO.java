package com.base.modules.wms.print.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * 打印结构实体类
 * 用于定义打印模板的结构和内容
 */
@ApiModel(value = "打印结构", description = "打印结构")
public class PrintVO {

    @ApiModelProperty(value = "标题")
    private String docTitle;
    
    @ApiModelProperty(value = "状态")
    private String docStatus;
    
    @ApiModelProperty(value = "二维码")
    private String qrContent;
    
    @ApiModelProperty(value = "打印内容")
    private String printContent;
    
    @ApiModelProperty(value = "高度")
    private String docHeight;
    
    @ApiModelProperty(value = "宽度")
    private String docWidth;
    
    @ApiModelProperty(value = "标题列表")
    private List<HeaderVO> headerVOList = new ArrayList<>();
    
    @ApiModelProperty(value = "表头标题列表")
    private List<TableHeader> tableHeaderList = new ArrayList<>();
    
    @ApiModelProperty(value = "表内容")
    private List<TableRow> tableRowList = new ArrayList<>();
    
    @ApiModelProperty(value = "打印底部内容")
    private List<FooterContent> footerContentList = new ArrayList<>();
    
    @ApiModelProperty(value = "按钮列表")
    private List<FooterButton> footerButtonList = new ArrayList<>();

    // Getter and Setter methods
    public String getDocTitle() {
        return docTitle;
    }

    public void setDocTitle(String docTitle) {
        this.docTitle = docTitle;
    }

    public String getDocStatus() {
        return docStatus;
    }

    public void setDocStatus(String docStatus) {
        this.docStatus = docStatus;
    }

    public String getQrContent() {
        return qrContent;
    }

    public void setQrContent(String qrContent) {
        this.qrContent = qrContent;
    }

    public String getPrintContent() {
        return printContent;
    }

    public void setPrintContent(String printContent) {
        this.printContent = printContent;
    }

    public String getDocHeight() {
        return docHeight;
    }

    public void setDocHeight(String docHeight) {
        this.docHeight = docHeight;
    }

    public String getDocWidth() {
        return docWidth;
    }

    public void setDocWidth(String docWidth) {
        this.docWidth = docWidth;
    }

    public List<HeaderVO> getHeaderVOList() {
        return headerVOList;
    }

    public void setHeaderVOList(List<HeaderVO> headerVOList) {
        this.headerVOList = headerVOList;
    }

    public List<TableHeader> getTableHeaderList() {
        return tableHeaderList;
    }

    public void setTableHeaderList(List<TableHeader> tableHeaderList) {
        this.tableHeaderList = tableHeaderList;
    }

    public List<TableRow> getTableRowList() {
        return tableRowList;
    }

    public void setTableRowList(List<TableRow> tableRowList) {
        this.tableRowList = tableRowList;
    }

    public List<FooterContent> getFooterContentList() {
        return footerContentList;
    }

    public void setFooterContentList(List<FooterContent> footerContentList) {
        this.footerContentList = footerContentList;
    }

    public List<FooterButton> getFooterButtonList() {
        return footerButtonList;
    }

    public void setFooterButtonList(List<FooterButton> footerButtonList) {
        this.footerButtonList = footerButtonList;
    }

    /**
     * 添加标题到标题列表
     * @param headerVO 标题对象
     */
    public void addHeaderVO(HeaderVO headerVO) {
        this.headerVOList.add(headerVO);
    }

    /**
     * 添加表头到表头列表
     * @param tableHeader 表头对象
     */
    public void addTableHeader(TableHeader tableHeader) {
        this.tableHeaderList.add(tableHeader);
    }

    /**
     * 添加表行到表内容列表
     * @param tableRow 表行对象
     */
    public void addTableRow(TableRow tableRow) {
        this.tableRowList.add(tableRow);
    }

    /**
     * 添加底部内容到底部内容列表
     * @param footerContent 底部内容对象
     */
    public void addFooterContent(FooterContent footerContent) {
        this.footerContentList.add(footerContent);
    }

    /**
     * 添加按钮到按钮列表
     * @param footerButton 按钮对象
     */
    public void addFooterButton(FooterButton footerButton) {
        this.footerButtonList.add(footerButton);
    }

    /**
     * 清空所有列表数据
     */
    public void clearAllLists() {
        this.headerVOList.clear();
        this.tableHeaderList.clear();
        this.tableRowList.clear();
        this.footerContentList.clear();
        this.footerButtonList.clear();
    }
}
