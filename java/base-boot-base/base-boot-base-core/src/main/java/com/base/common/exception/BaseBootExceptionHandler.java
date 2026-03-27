package com.base.common.exception;

import com.base.common.api.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.connection.PoolException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 全局异常处理器
 *
 * @author base-boot
 */
@RestControllerAdvice
@Slf4j
public class BaseBootExceptionHandler {

	/**
	 * 自定义业务异常
	 */
	@ExceptionHandler(BaseBootException.class)
	public Result<?> handleBaseBootException(BaseBootException e) {
		log.error("自定义异常：{}", e.getMessage(), e);
		return Result.error(e.getMessage());
	}

	/**
	 * 404 找不到路径
	 */
	@ExceptionHandler(NoHandlerFoundException.class)
	public Result<?> handleNoHandlerFoundException(NoHandlerFoundException e) {
		log.error("404错误：{}", e.getMessage(), e);
		return Result.error(404, "路径不存在，请检查路径是否正确");
	}

	/**
	 * 数据库唯一索引冲突
	 */
	@ExceptionHandler(DuplicateKeyException.class)
	public Result<?> handleDuplicateKeyException(DuplicateKeyException e) {
		log.error("数据库唯一索引冲突：{}", e.getMessage(), e);
		return Result.error("数据库中已存在该记录");
	}

	/**
	 * 权限不足
	 */
	@ExceptionHandler({UnauthorizedException.class, AuthorizationException.class})
	public Result<?> handleAuthorizationException(Exception e) {
		log.error("权限异常：{}", e.getMessage(), e);
		return Result.noauth("没有权限，请联系管理员授权");
	}

	/**
	 * 请求方法不支持 GET/POST/PUT
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public Result<?> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
		StringBuilder sb = new StringBuilder();
		sb.append("不支持【").append(e.getMethod()).append("】请求方法，支持：");

		String[] supportedMethods = e.getSupportedMethods();
		if (supportedMethods != null) {
			for (String method : supportedMethods) {
				sb.append(method).append("、");
			}
			// 删除最后一个多余的顿号
			sb.setLength(sb.length() - 1);
		}

		log.error("请求方法错误：{}", sb, e);
		return Result.error(405, sb.toString());
	}

	/**
	 * 文件上传超出大小限制
	 */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public Result<?> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
		log.error("文件上传过大：{}", e.getMessage(), e);
		return Result.error("文件大小超出限制，请压缩文件或降低质量！");
	}

	/**
	 * 数据库字段超长/约束异常
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public Result<?> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
		log.error("数据字段异常：{}", e.getMessage(), e);
		return Result.error("字段太长或数据格式错误，请检查输入内容");
	}

	/**
	 * Redis 连接池异常
	 */
	@ExceptionHandler(PoolException.class)
	public Result<?> handlePoolException(PoolException e) {
		log.error("Redis连接异常：{}", e.getMessage(), e);
		return Result.error("Redis 连接异常，请稍后重试");
	}

	/**
	 * 兜底：所有未捕获异常
	 */
	@ExceptionHandler(Exception.class)
	public Result<?> handleGlobalException(Exception e) {
		log.error("系统异常：", e);
		return Result.error("操作失败，系统出现未知异常");
	}

}