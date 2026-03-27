package com.base.common.api.vo;

import com.base.common.constant.CommonConstant;
import com.base.common.util.InterExpUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 全局统一返回结果类
 * 项目所有接口统一使用该类返回，规范格式：success + code + message + result
 *
 * @author base-boot
 * @email baseos@163.com
 * @date 2019年1月19日
 */
@Data
@ApiModel(value = "全局统一返回结果")
public class Result<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 成功标志：true=成功，false=失败
	 */
	@ApiModelProperty(value = "成功标志")
	private boolean success = true;

	/**
	 * 返回消息
	 */
	@ApiModelProperty(value = "返回消息")
	private String message = "操作成功！";

	/**
	 * OCR 专用返回数据（String 类型，只存字符串）
	 * 【重要】不能传 List/对象，否则会报类型转换错误
	 */
	@ApiModelProperty(value = "OCR返回数据")
	private String res;

	/**
	 * 返回码：200成功 500错误 401未登录 403无权限
	 */
	@ApiModelProperty(value = "返回码")
	private Integer code = CommonConstant.SC_OK_200;

	/**
	 * 返回数据对象（泛型，支持对象、List、Map等）
	 */
	@ApiModelProperty(value = "返回数据")
	private T result;

	/**
	 * 服务器时间戳
	 */
	@ApiModelProperty(value = "服务器时间戳")
	private long timestamp = System.currentTimeMillis();

	// ====================== 快速构造方法 ======================

	public Result() {
	}

	public static Result<?> ok(String msg) {
		Result<?> result = new Result<>();
		result.setSuccess(true);
		result.setCode(CommonConstant.SC_OK_200);
		result.setMessage(InterExpUtil.exp(msg));
		return result;
	}

	public static Result<?> ok() {
		Result<?> result = new Result<>();
		result.setSuccess(true);
		result.setCode(CommonConstant.SC_OK_200);
		result.setMessage(InterExpUtil.exp("操作成功！"));
		return result;
	}

	// ====================== 链式调用 ======================

	/**
	 * 链式设置成功信息
	 */
	public Result<T> success(String message) {
		this.message = InterExpUtil.exp(message);
		this.code = CommonConstant.SC_OK_200;
		this.success = true;
		return this;
	}

	/**
	 * 链式设置500错误
	 */
	public Result<T> error500(String message, String... condition) {
		this.message = InterExpUtil.exp(message, condition);
		this.code = CommonConstant.SC_INTERNAL_SERVER_ERROR_500;
		this.success = false;
		return this;
	}

	/**
	 * 链式设置500错误
	 */
	public Result<T> error500(String message) {
		this.message = InterExpUtil.exp(message, (String) null);
		this.code = CommonConstant.SC_INTERNAL_SERVER_ERROR_500;
		this.success = false;
		return this;
	}

	// ====================== 成功返回 ======================

	/**
	 * 成功（无数据）
	 */
	public static <T> Result<T> OK() {
		Result<T> r = new Result<>();
		r.setSuccess(true);
		r.setCode(CommonConstant.SC_OK_200);
		r.setMessage(InterExpUtil.exp("成功"));
		return r;
	}

	/**
	 * 成功（带数据）
	 */
	public static <T> Result<T> OK(T data) {
		Result<T> r = new Result<>();
		r.setSuccess(true);
		r.setCode(CommonConstant.SC_OK_200);
		r.setResult(data);
		return r;
	}

	/**
	 * 成功（带消息+数据）
	 */
	public static <T> Result<T> OK(String msg, T data) {
		Result<T> r = new Result<>();
		r.setSuccess(true);
		r.setCode(CommonConstant.SC_OK_200);
		r.setMessage(InterExpUtil.exp(msg, (String) null));
		r.setResult(data);
		return r;
	}

	/**
	 * 成功（带消息+数据+动态参数）
	 */
	public static <T> Result<T> OK(String msg, T data, String... condition) {
		Result<T> r = new Result<>();
		r.setSuccess(true);
		r.setCode(CommonConstant.SC_OK_200);
		r.setMessage(InterExpUtil.exp(msg, condition));
		r.setResult(data);
		return r;
	}

	// ====================== 失败返回 ======================

	/**
	 * 错误（带消息+数据+参数）
	 */
	public static <T> Result<T> error(String msg, T data, String... condition) {
		Result<T> r = new Result<>();
		r.setSuccess(false);
		r.setCode(CommonConstant.SC_INTERNAL_SERVER_ERROR_500);
		r.setMessage(InterExpUtil.exp(msg, condition));
		r.setResult(data);
		return r;
	}

	/**
	 * 错误（默认500）
	 */
	public static Result<Object> error(String msg) {
		return error(CommonConstant.SC_INTERNAL_SERVER_ERROR_500, msg, (String) null);
	}

	/**
	 * 错误（500+动态参数）
	 */
	public static Result<Object> error(String msg, String... condition) {
		return error(CommonConstant.SC_INTERNAL_SERVER_ERROR_500, msg, condition);
	}

	/**
	 * 错误（自定义状态码）
	 */
	public static Result<Object> error(int code, String msg) {
		Result<Object> r = new Result<>();
		r.setCode(code);
		r.setMessage(InterExpUtil.exp(msg, (String) null));
		r.setSuccess(false);
		return r;
	}

	/**
	 * 错误（自定义状态码+动态参数）
	 */
	public static Result<Object> error(int code, String msg, String... condition) {
		Result<Object> r = new Result<>();
		r.setCode(code);
		r.setMessage(InterExpUtil.exp(msg, condition));
		r.setSuccess(false);
		return r;
	}

	// ====================== 特殊状态 ======================

	/**
	 * 无权限访问
	 */
	public static Result<Object> noauth(String msg) {
		return error(CommonConstant.SC_BASE_NO_AUTHZ, msg);
	}

	/**
	 * 在线开发专用字段，不返回前端
	 */
	@JsonIgnore
	private String onlTable;

}