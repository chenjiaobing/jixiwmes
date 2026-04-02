package com.base.modules.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.modules.app.entity.WmsAppFunction;
import com.base.modules.app.entity.WmsAppRole;
import com.base.modules.app.entity.WmsAppUser;
import com.base.modules.app.service.IWmsAppFunctionService;
import com.base.modules.app.service.IWmsAppRoleService;
import com.base.modules.app.service.IWmsAppUserService;

import com.base.modules.system.service.ISysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(tags="WMS-APP模块")
@RestController
@RequestMapping("/wmsapi/wmsapp")
@Slf4j
public class WmsAppController {

    @Autowired
    private IWmsAppUserService mesAppUserService;

    @Autowired
    private IWmsAppRoleService mesAppRoleService;

    @Autowired
    private IWmsAppFunctionService mesAppFunctionService;

    @Autowired
    private ISysDictService sysDictService;

    /**
     * 通过id查询
     *
     * @return
     */
    @AutoLog(value = "主数据—APP功能模块查询")
    @ApiOperation(value="主数据—APP功能模块查询", notes="主数据—APP功能模块查询")
    @GetMapping(value = "/appfunctionList")
    public Result<?> appfunctionList(@RequestParam(name="type", required = false) String type) {
        // 获取登录用户信息
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if(sysUser==null){
            return Result.error("C004(01):未获取到当前登录用户的信息!");
        }
        //获取用户名(唯一)
        String username = sysUser.getUsername();
        System.err.println(sysUser.getUsername());
        //根据用户名，获取APP用户
        QueryWrapper<WmsAppUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("appuser_code",username);
        WmsAppUser mesAppUser = mesAppUserService.getOne(queryWrapper);
        if(mesAppUser==null){
            return Result.error("C004(02):未找到APP用户信息！");
        }
        //获取用户角色Id
        String roleId =mesAppUser.getApproleId();
        System.err.println(roleId);
        //根据用户角色Id，获取APP角色集合
        QueryWrapper<WmsAppRole> wrapper = new QueryWrapper<>();
        wrapper.in("id",roleId.split(","));
        List<WmsAppRole> mesAppRole = mesAppRoleService.list(wrapper);
        if(mesAppRole==null){
            return Result.error("C004(03):未找到APP角色信息！");
        }
        String funidstr = "";
        for (WmsAppRole role : mesAppRole) {
            //拼接获取的APP模块id
            funidstr = funidstr + ","+role.getAppmodelId();
            System.err.println(funidstr);
        }
        //根据APP模块id，获取APP功能模块集合
        QueryWrapper<WmsAppFunction> funcwrapper = new QueryWrapper<>();
        funcwrapper.lambda().in(WmsAppFunction::getId,funidstr.split(",")).eq(WmsAppFunction::getIfBind,"0").eq(type != null && type !="",WmsAppFunction::getType,type).orderByAsc(WmsAppFunction::getAppmodelSort);
        List<WmsAppFunction> mesAppFunctions = mesAppFunctionService.list(funcwrapper);
        if(mesAppFunctions==null){
            return Result.error("C004(04):未找到APP功能模块信息");
        }
        return Result.ok(mesAppFunctions.toString());
    }

}
