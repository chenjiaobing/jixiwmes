package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.PasswordUtil;
import com.base.common.util.oConvertUtils;
import com.base.modules.system.entity.SysUser;
import com.base.modules.system.service.ISysUserService;
import com.base.boot.basecloud.wms.basic.entity.BaseUser;
import com.base.boot.basecloud.wms.basic.entity.BaseUserConf;
import com.base.boot.basecloud.wms.basic.mapper.BaseUserConfMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseUserMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 人员管理(主)
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseUserServiceImpl extends ServiceImpl<BaseUserMapper, BaseUser> implements IBaseUserService {

    @Autowired
    private BaseUserMapper baseUserMapper;
    @Autowired
    private BaseUserConfMapper baseUserConfMapper;
    @Autowired
    private ISysUserService sysUserService;

    @Override
    @Transactional
    public void saveMain(BaseUser baseUser, List<BaseUserConf> baseUserConfList) {
        baseUserMapper.insert(baseUser);

        Result<SysUser> result = new Result<SysUser>();
        try {
            // TODO: 2022/8/18 通过手机号 判读用户是否存在
            SysUser userold = this.sysUserService.getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, baseUser.getUserNo()));
            if (userold == null) {
                SysUser user = new SysUser();
                user.setUsername(baseUser.getUserNo());
                user.setPassword(baseUser.getPassword());
                user.setWorkNo(baseUser.getUserNo());
                user.setRealname(baseUser.getUserName());
                user.setCreateTime(new Date());//设置创建时间
                String salt = oConvertUtils.randomGen(8);
                user.setSalt(salt);
                String passwordEncode = PasswordUtil.encrypt(user.getUsername(), user.getPassword(), salt);
                user.setPassword(passwordEncode);
                user.setStatus(1);
                user.setDelFlag(CommonConstant.DEL_FLAG_0);
                user.setRelTenantIds(baseUser.getRelTenantIds());
                // 保存用户走一个service 保证事务
                sysUserService.saveUser(user, baseUser.getSelectedRole(), null);
            }else{
                userold.setPassword(baseUser.getPassword());
                sysUserService.changePassword(userold);
            }
            result.success("添加成功！");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            result.error500("S010(01):添加捕捉异常，操作失败");
        }

        if (baseUserConfList != null && baseUserConfList.size() > 0) {
            for (BaseUserConf entity : baseUserConfList) {
                //外键设置
                entity.setUserNo(baseUser.getUserNo());
                baseUserConfMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void updateMain(BaseUser baseUser, List<BaseUserConf> baseUserConfList) {
        baseUserMapper.updateById(baseUser);
//        if(StringUtil.isNotEmpty(baseUser.getPassword())){
//            SysUser sysUser = this.sysUserService.getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, baseUser.getUserNo()));
//            sysUser.setPassword(baseUser.getPassword());
//            sysUserService.changePassword(sysUser);
//        }

        //1.先删除子表数据
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            baseUserConfMapper.deleteByMainIdOracle(baseUser.getId());
        }else {
            baseUserConfMapper.deleteByMainId(baseUser.getId());
        }

        //2.子表数据重新插入
        if (baseUserConfList != null && baseUserConfList.size() > 0) {
            for (BaseUserConf entity : baseUserConfList) {
                //外键设置
                entity.setUserNo(baseUser.getUserNo());
                baseUserConfMapper.insert(entity);
            }
        }
    }

    @Override
    @Transactional
    public void delMain(String id) {
        BaseUser user = getById(id);
        if (!CommonConstant.USER_DATA_AUTH_ADMIN.equals(user.getUserNo())) {
            SysUser sysUser = sysUserService.getUserByName(user.getUserNo());
            if (sysUser != null) {
                sysUserService.deleteUser(sysUser.getId());
            }
        }
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            baseUserConfMapper.deleteByMainIdOracle(id);
        }else {
            baseUserConfMapper.deleteByMainId(id);
        }
        baseUserMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void delBatchMain(Collection<? extends Serializable> idList) {
        for (Serializable id : idList) {
            BaseUser user = getById(id);
            if (!CommonConstant.USER_DATA_AUTH_ADMIN.equals(user.getUserNo())) {
                SysUser sysUser = sysUserService.getUserByName(user.getUserNo());
                if (sysUser != null) {
                    sysUserService.deleteUser(sysUser.getId());
                }
            }
            if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
                baseUserConfMapper.deleteByMainIdOracle(id.toString());
            }else {
                baseUserConfMapper.deleteByMainId(id.toString());
            }
            baseUserMapper.deleteById(id);
        }
    }

    @Override
    public BaseUser getByRfid(String rfid) {
        return baseUserMapper.getByRfid(rfid);
    }

    @Override
    public List<BaseUser> getByOperType(String bc, String operType) {
        return baseUserMapper.getByOperType(bc,operType);
    }

    @Override
    public List<Map<String, String>> getUserGZL(String taskType) {
        return baseUserMapper.getUserGZL(taskType);
    }

    @Override
    public List<Map<String, String>> getList(String workClass) {
        return baseUserMapper.getList(workClass);
    }

}
