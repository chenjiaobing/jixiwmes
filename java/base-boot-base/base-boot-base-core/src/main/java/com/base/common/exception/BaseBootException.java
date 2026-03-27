package com.base.common.exception;

/**
 * 项目基础自定义异常
 * 所有业务异常可继承此类，或直接使用
 */
public class BaseBootException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public BaseBootException(String message) {
		super(message);
	}

	public BaseBootException(Throwable cause) {
		super(cause);
	}

	public BaseBootException(String message, Throwable cause) {
		super(message, cause);
	}
}