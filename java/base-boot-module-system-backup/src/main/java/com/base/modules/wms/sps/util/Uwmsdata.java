package com.base.modules.wms.sps.util;


import io.swagger.annotations.ApiModelProperty;

 public class Uwmsdata {

	 /** 序列 */
	@ApiModelProperty(value = "序列")
 	private String data01;

	/** 内容 */
	@ApiModelProperty(value = "内容")
 	private String data02;
	 /** 备注 */
	@ApiModelProperty(value = "备注")
	private String data03;
//	@ApiModelProperty(value = "内容")
	private String data04;
//	@ApiModelProperty(value = "状态")
	private String data05;

	public String getData01() {
		return data01;
	}

	public void setData01(String data01) {
		this.data01 = data01;
	}

	public String getData02() {
		return data02;
	}

	public void setData02(String data02) {
		this.data02 = data02;
	}

	public String getData03() {
		return data03;
	}

	public void setData03(String data03) {
		this.data03 = data03;
	}

	public String getData04() {
		return data04;
	}

	public void setData04(String data04) {
		this.data04 = data04;
	}

	public String getData05() {
		return data05;
	}

	public void setData05(String data05) {
		this.data05 = data05;
	}
}
