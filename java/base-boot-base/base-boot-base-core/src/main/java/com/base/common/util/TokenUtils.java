package com.base.common.util;

import com.base.common.api.CommonAPI;
import com.base.common.constant.CommonConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.LoginUser;

import javax.servlet.http.HttpServletRequest;

/**
 * Token 校验工具类
 * 功能：从请求中获取 Token、验证 Token 有效性、自动刷新 Token
 *
 * @author base-boot
 * @Date 2019/9/23 14:12
 */
@Slf4j
public class TokenUtils {

    /**
     * 从 HttpServletRequest 中获取 Token
     * 先从请求参数取，取不到再从请求头 X-Access-Token 取
     *
     * @param request 请求对象
     * @return token 令牌
     */
    public static String getTokenByRequest(HttpServletRequest request) {
        String token = request.getParameter("token");
        if (token == null) {
            token = request.getHeader("X-Access-Token");
        }
        return token;
    }

    /**
     * 验证 Token 有效性（带请求对象）
     * 1. 检查 Token 是否为空
     * 2. 解析 Token 获取用户名
     * 3. 校验用户是否存在、状态是否正常
     * 4. 校验 Token 是否过期，过期则自动刷新
     *
     * @param request    请求对象
     * @param commonAPI  用户接口
     * @param redisUtil  Redis 工具
     * @return 验证通过返回 true
     */
    public static boolean verifyToken(HttpServletRequest request, CommonAPI commonAPI, RedisUtil redisUtil) {
        log.debug("请求URL: {}", request.getRequestURL());
        String token = getTokenByRequest(request);

        if (StringUtils.isBlank(token)) {
            throw new AuthenticationException("Token不能为空!");
        }

        // 解密获得username，用于和数据库进行对比
        String username = JwtUtil.getUsername(token);
        if (username == null) {
            throw new AuthenticationException("Token非法无效!");
        }

        // 查询用户信息
        LoginUser user = commonAPI.getUserByName(username);
        if (user == null) {
            throw new AuthenticationException("用户不存在!");
        }

        // 判断用户状态
        if (user.getStatus() != 1) {
            throw new AuthenticationException("账号已锁定,请联系管理员!");
        }

        // 校验token是否超时失效 & 或者账号密码是否错误
        if (!jwtTokenRefresh(token, username, user.getPassword(), redisUtil, user)) {
            throw new AuthenticationException("Token失效，请重新登录");
        }

        return true;
    }

    /**
     * JWT Token 刷新机制
     * 1. 判断 Token 是否有效
     * 2. 无效则生成新 Token 并存入 Redis
     * 3. 有效则延长 Redis 过期时间
     *
     * @param token     旧token
     * @param userName  用户名
     * @param passWord  密码
     * @param redisUtil Redis工具
     * @param user      登录用户对象
     * @return 有效返回true
     */
    private static boolean jwtTokenRefresh(String token, String userName, String passWord, RedisUtil redisUtil, LoginUser user) {
        String cacheToken = StringUtils.isNotBlank(user.getNewToken()) ? user.getNewToken() : token;

        if (oConvertUtils.isNotEmpty(cacheToken)) {
            // 校验token有效性
            if (!JwtUtil.verify(cacheToken, userName, passWord)) {
                String newAuthorization = JwtUtil.sign(userName, passWord);
                // 更新新Token
                user.setNewToken(newAuthorization);
                // 重新存入Redis
                redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, user);
                // 设置Redis超时时间
                redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
            }
            return true;
        }
        return false;
    }

    /**
     * 验证 Token 有效性（不带请求，直接传 Token）
     *
     * @param token      令牌
     * @param commonAPI  用户接口
     * @param redisUtil  Redis工具
     * @return 验证通过返回true
     */
    public static boolean verifyToken(String token, CommonAPI commonAPI, RedisUtil redisUtil) {
        if (StringUtils.isBlank(token)) {
            throw new AuthenticationException("token不能为空!");
        }

        // 解密获得username
        String username = JwtUtil.getUsername(token);
        if (username == null) {
            throw new AuthenticationException("token非法无效!");
        }

        // 查询用户信息
        LoginUser user = commonAPI.getUserByName(username);
        if (user == null) {
            throw new AuthenticationException("用户不存在!");
        }

        // 判断用户状态
        if (user.getStatus() != 1) {
            throw new AuthenticationException("账号已被锁定,请联系管理员!");
        }

        // 校验token是否失效
        if (!jwtTokenRefresh(token, username, user.getPassword(), redisUtil, user)) {
            throw new AuthenticationException("Token失效，请重新登录!");
        }

        return true;
    }

}