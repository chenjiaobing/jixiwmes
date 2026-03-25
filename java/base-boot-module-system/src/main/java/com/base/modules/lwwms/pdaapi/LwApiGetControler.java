package com.base.modules.lwwms.pdaapi;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.modules.lwwms.pdaapi.entity.ApiResultEntity;
import com.base.modules.lwwms.pdaapi.service.ILWWmsPdaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;

/**
 * @Description: PDA任务查询api
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Api(tags="PDA任务查询api")
@RestController
@RequestMapping("/base/lwpdaGapi")
@Slf4j
public class LwApiGetControler {
    @Autowired
    private ILWWmsPdaService wmsPdaService;
    @AutoLog(value = "PDA任务查询接口")
    @ApiOperation(value="PDA任务查询接口", notes="PDA任务查询接口")
    @GetMapping(value = "/getList")
    public Result<?> getlist(@RequestParam(name="listType", required = true) String listType,
//                             @RequestParam(name="username", required = false) String username,
                              @RequestParam(name="query02", required = false) String query02,
                             @RequestParam(name="query03", required = false) String query03,
                             @RequestParam(name="query04", required = false) String query04,
                             @RequestParam(name="query05", required = false) String query05,
                             @RequestParam(name="query06", required = false) String query06,
                             @RequestParam(name="query07", required = false) String query07,
                             @RequestParam(name="query08", required = false) String query08,
                             @RequestParam(name="query09", required = false) String query09,
                             @RequestParam(name="query10", required = false) String query10,
                             @RequestParam(name="pageNo", required = false, defaultValue="1") Integer pageNo,
                             @RequestParam(name="pageSize", required = false, defaultValue="15") Integer pageSize,
                             HttpServletRequest req) {
        if(StringUtils.isBlank(listType)){
            return Result.error("C001(01):任务类型需前端传入");
        }
        if (StringUtils.isBlank(query02)) {
            if(StringUtils.isBlank(query03)){
                if (StringUtils.isBlank(query04)) {
                    return Result.OK("C001(02):查询参数需前端传入请扫描");
                }
            }
        }
        LoginUser loginUser = null;
        try {
            loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            loginUser = new LoginUser();
            loginUser.setUsername("admin");
        }
        Page<ApiResultEntity> page = new Page<>(pageNo, pageSize);
        HashMap<String,String> querymap = new HashMap<>();
        try {
            querymap.put("query01",loginUser.getUsername());
        }catch (Exception e){
            querymap.put("query01","admin");
        }

        querymap.put("query02",query02);
        querymap.put("query03",query03);
        querymap.put("query04",query04);
        querymap.put("query05",query05);
        querymap.put("query06",query06);
        querymap.put("query07",query07);
        querymap.put("query08",query08);
        querymap.put("query09",query09);
        querymap.put("query10",query10);
        Page<ApiResultEntity> apiResultEntityPage = wmsPdaService.queryListType01(page, querymap, listType,pageNo, pageSize);
        if(CollectionUtils.isEmpty(apiResultEntityPage.getRecords())){
            return Result.error("C001(03):查询不到数据");
        }else {
            return Result.OK(apiResultEntityPage);
        }
    }
}
