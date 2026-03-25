package com.base.modules.wms.report.mobile.entity;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;


@ApiModel(value="2级报表返回数据", description="2级报表返回数据")
public class reportDetail {
    @ApiModelProperty(value = "列表展示字段01")
    private String data01Show;
    @ApiModelProperty(value = "列表展示字段02")
    private String data02Show;
    private String data03Show;
    private String data04Show;
    private String data05Show;
    private String data06Show;
    private String data07Show;
    private String data08Show;
    private String data09Show;
    private String data10Show;
    private String data11Show;
    @ApiModelProperty(value = "列表展开展示字段01")
    private String data01Expand;
    private String data02Expand;
    private String data03Expand;
    private String data04Expand;
    private String data05Expand;
    private String data06Expand;
    private String data07Expand;
    private String data08Expand;
    private String data09Expand;
    private String data10Expand;
    @ApiModelProperty(value = "列表附件字段01")
    private String data01EAtta;
    private String data02EAtta;
    private String data03EAtta;
    private String data04EAtta;
    private String data05EAtta;
    private String data06EAtta;

    @ApiModelProperty(value = "子表01")
    List<reportDetail2> detail01 = new ArrayList<>();
    @ApiModelProperty(value = "子表02")
    List<reportDetail2> detail02 = new ArrayList<>();

    public String getData01Show() {
        return data01Show;
    }

    public void setData01Show(String data01Show) {
        this.data01Show = data01Show;
    }

    public String getData02Show() {
        return data02Show;
    }

    public void setData02Show(String data02Show) {
        this.data02Show = data02Show;
    }

    public String getData03Show() {
        return data03Show;
    }

    public void setData03Show(String data03Show) {
        this.data03Show = data03Show;
    }

    public String getData04Show() {
        return data04Show;
    }

    public void setData04Show(String data04Show) {
        this.data04Show = data04Show;
    }

    public String getData05Show() {
        return data05Show;
    }

    public void setData05Show(String data05Show) {
        this.data05Show = data05Show;
    }

    public String getData06Show() {
        return data06Show;
    }

    public void setData06Show(String data06Show) {
        this.data06Show = data06Show;
    }

    public String getData07Show() {
        return data07Show;
    }

    public void setData07Show(String data07Show) {
        this.data07Show = data07Show;
    }

    public String getData08Show() {
        return data08Show;
    }

    public void setData08Show(String data08Show) {
        this.data08Show = data08Show;
    }

    public String getData09Show() {
        return data09Show;
    }

    public void setData09Show(String data09Show) {
        this.data09Show = data09Show;
    }

    public String getData10Show() {
        return data10Show;
    }

    public void setData10Show(String data10Show) {
        this.data10Show = data10Show;
    }

    public String getData11Show() {
        return data11Show;
    }

    public void setData11Show(String data11Show) {
        this.data11Show = data11Show;
    }

    public String getData01Expand() {
        return data01Expand;
    }

    public void setData01Expand(String data01Expand) {
        this.data01Expand = data01Expand;
    }

    public String getData02Expand() {
        return data02Expand;
    }

    public void setData02Expand(String data02Expand) {
        this.data02Expand = data02Expand;
    }

    public String getData03Expand() {
        return data03Expand;
    }

    public void setData03Expand(String data03Expand) {
        this.data03Expand = data03Expand;
    }

    public String getData04Expand() {
        return data04Expand;
    }

    public void setData04Expand(String data04Expand) {
        this.data04Expand = data04Expand;
    }

    public String getData05Expand() {
        return data05Expand;
    }

    public void setData05Expand(String data05Expand) {
        this.data05Expand = data05Expand;
    }

    public String getData06Expand() {
        return data06Expand;
    }

    public void setData06Expand(String data06Expand) {
        this.data06Expand = data06Expand;
    }

    public String getData07Expand() {
        return data07Expand;
    }

    public void setData07Expand(String data07Expand) {
        this.data07Expand = data07Expand;
    }

    public String getData08Expand() {
        return data08Expand;
    }

    public void setData08Expand(String data08Expand) {
        this.data08Expand = data08Expand;
    }

    public String getData09Expand() {
        return data09Expand;
    }

    public void setData09Expand(String data09Expand) {
        this.data09Expand = data09Expand;
    }

    public String getData10Expand() {
        return data10Expand;
    }

    public void setData10Expand(String data10Expand) {
        this.data10Expand = data10Expand;
    }

    public String getData01EAtta() {
        return data01EAtta;
    }

    public void setData01EAtta(String data01EAtta) {
        this.data01EAtta = data01EAtta;
    }

    public String getData02EAtta() {
        return data02EAtta;
    }

    public void setData02EAtta(String data02EAtta) {
        this.data02EAtta = data02EAtta;
    }

    public String getData03EAtta() {
        return data03EAtta;
    }

    public void setData03EAtta(String data03EAtta) {
        this.data03EAtta = data03EAtta;
    }

    public String getData04EAtta() {
        return data04EAtta;
    }

    public void setData04EAtta(String data04EAtta) {
        this.data04EAtta = data04EAtta;
    }

    public String getData05EAtta() {
        return data05EAtta;
    }

    public void setData05EAtta(String data05EAtta) {
        this.data05EAtta = data05EAtta;
    }

    public String getData06EAtta() {
        return data06EAtta;
    }

    public void setData06EAtta(String data06EAtta) {
        this.data06EAtta = data06EAtta;
    }

    public List<reportDetail2> getDetail01() {
        return detail01;
    }

    public void setDetail01(List<reportDetail2> detail01) {
        this.detail01 = detail01;
    }

    public List<reportDetail2> getDetail02() {
        return detail02;
    }

    public void setDetail02(List<reportDetail2> detail02) {
        this.detail02 = detail02;
    }
}
