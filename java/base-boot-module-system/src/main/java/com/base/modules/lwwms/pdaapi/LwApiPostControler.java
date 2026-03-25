package com.base.modules.lwwms.pdaapi;

import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantConfig;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.BootException;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;

/**
 * @Description: PDA任务添加更新api
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Api(tags = "PDA任务添加更新api")
@RestController
@RequestMapping("/base/lwpdaPapi")
@Slf4j
public class LwApiPostControler {
    @Autowired
    private ILWWmsPdaService wmsPdaService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RedissonClient redissonClient;
    @AutoLog(value = "PDA任务添加更新api-任务信息更新")
    @ApiOperation(value = "PDA任务添加更新api-任务信息更新", notes = "PDA任务添加更新api-任务信息更新")
    @PostMapping(value = "/postdata")
    public Result<?> postdata(@RequestBody ApiEntity apiEntity,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = null;
        try {
            loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            apiEntity.setUserNO(loginUser.getWorkNo());
        } catch (Exception e) {
            loginUser = new LoginUser();
            loginUser.setUsername("admin");
            apiEntity.setUserNO("admin");
        }
        long i = 60;
        Result<?> result = Result.OK();
        String rediskey;
        String rediskey1;
        String workNo;
        TreeSet<String> listKey = new TreeSet<>();
        workNo = loginUser.getWorkNo();
        rediskey = workNo+"postdata"+apiEntity.getId();
        rediskey1 = workNo+"postdata:two"+apiEntity.getId();
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_XIAJIA)) {
            rediskey = CommonConstant.REDIS_WMS_ORDERNO+apiEntity.getQuery01();
            rediskey1 = CommonConstant.REDIS_WMS_STACKNO+apiEntity.getQuery11();
            listKey.add(rediskey);
            listKey.add(rediskey1);
        } else if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIANYAN)) {
            rediskey = CommonConstant.REDIS_WMS_ORDERNO+apiEntity.getQuery01();
            rediskey1 = "WMS:ORDERNO:LINE:NO:"+apiEntity.getQuery26();
            listKey.add(rediskey);
            listKey.add(rediskey1);
            i = 300;
        }else if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ACTNARU)){
            rediskey = CommonConstant.REDIS_WMS_ORDERNO+apiEntity.getQuery01();// 单号
            listKey.add(rediskey);
        }else if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_NARU)){
            rediskey = CommonConstant.REDIS_WMS_STACKNO+apiEntity.getQuery06(); // 箱号
            listKey.add(rediskey);
        }else if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKU)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JSZFXZ)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_FXZZJS)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIPEI)) {
            if (StringUtils.isNotBlank(apiEntity.getQuery27())){
                String[] split = apiEntity.getQuery27().split(",");
                for (String s : split) {
                    rediskey = CommonConstant.REDIS_WMS_STACKNO+s; // 箱号
                    listKey.add(rediskey);
                }
            }
        }else{
            listKey.add(rediskey);
            listKey.add(rediskey1);
        }
        List<RLock> listRLock = new ArrayList<>();
        String message = "";
        String message1 = "";
        try {
            boolean lockFlag = false;
            // 加锁
            for (String s : listKey) {
                RLock lock = redissonClient.getLock(s);
                listRLock.add(lock);
                boolean b = lock.tryLock(0,i, TimeUnit.SECONDS);
                if (!b){
                    if (s.startsWith(CommonConstant.REDIS_WMS_STACKNO)){
                        if (StringUtils.isBlank(message)){
                            message = String.format("C002(03):箱码正在操作中:%s", s.replace(CommonConstant.REDIS_WMS_STACKNO,""));
                        }else{
                            message = String.format("%s,%s",message, s.replace(CommonConstant.REDIS_WMS_STACKNO,""));
                        }
                    }
                    if (s.startsWith(CommonConstant.REDIS_WMS_ORDERNO)){
                        if (StringUtils.isBlank(message1)){
                            message1 = String.format("C002(04):单据正在操作中:%s", s.replace(CommonConstant.REDIS_WMS_ORDERNO,""));
                        }else{
                            message1 = String.format("%,%s",message1, s.replace(CommonConstant.REDIS_WMS_ORDERNO,""));
                        }
                    }
                    lockFlag = true;
                }
            }
            if (!lockFlag){
                result = wmsPdaService.updaeTaskType01(apiEntity);
            }else{
                if (StringUtils.isBlank(message1) && StringUtils.isBlank(message)){
                    message1 = "C002(05):请勿重复提交！";
                }else{
                    message1 = String.format("%;%s",message1, message);
                }
                result = Result.error(message1);
            }
        } catch (Exception e) {
            throw new BootException(e);
        }finally {
            for (RLock rLock : listRLock) {
                // 确保锁最终被释放
                if (rLock.isHeldByCurrentThread()) {
                    rLock.unlock(); // 解锁
                }
            }
        }
        return  result;
    }
    @AutoLog(value = "PDA打印")
    @ApiOperation(value = "PDA打印", notes = "PDA打印")
    @PostMapping(value = "/pdaPrint")
    public Result<?> pdaPrint(@RequestBody ApiEntity apiEntity,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        String rediskey = loginUser.getWorkNo()+"pdaPrint"+apiEntity.getId();
        if (redisUtil.hasKey(rediskey)) {
            return Result.error("C002(01):PDA打印,请勿重复提交！");
        } else {
            redisUtil.set(rediskey, rediskey, 5);
        }
        return  wmsPdaService.pdaPrint(apiEntity,apiEntity.getQuery29());
    }


    @AutoLog(value = "台式打印机")
    @ApiOperation(value = "台式打印机", notes = "台式打印机")
    @PostMapping(value = "/pdaPrint2")
    public Result<?> pdaPrint2(@RequestBody ApiEntity apiEntity,
                              HttpServletRequest req) throws Exception {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        apiEntity.setUserNO(loginUser.getWorkNo());
        String rediskey = loginUser.getWorkNo()+"pdaPrint"+apiEntity.getId();
        if (redisUtil.hasKey(rediskey)) {
            return Result.error("C002(02):台式打印机,请勿重复提交！");
        } else {
            redisUtil.set(rediskey, rediskey, 5);
        }
        return  wmsPdaService.pdaPrint2(apiEntity,apiEntity.getQuery29());
    }

}
