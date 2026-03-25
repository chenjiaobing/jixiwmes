package com.base.modules.feign;


import com.base.common.api.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月25日 10:46
 */
@FeignClient(value = "base-cfca")
@Component
public interface CfcaFeign {

    /**
     * 注册
     *
     * @return
     */
    @GetMapping(value = "/wms/api/cfca3002")
    Result<?> cfca3002(@RequestParam(name = "enterpriseName", required = false) String enterpriseName,
                       @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
                       @RequestParam(name = "identNo", required = false) String identNo,
                       @RequestParam(name = "email", required = false) String email,
                       @RequestParam(name = "mobilePhone", required = false) String landlinePhone,
                       @RequestParam(name = "landlinePhone", required = false) String mobilePhone,
                       @RequestParam(name = "authenticationMode", required = false) String authenticationMode,
                       @RequestParam(name = "transactorName", required = false) String transactorName);


//    /**
//     * 创建合同
//     * @param createContractVO
//     * @return
//     */
//     @PostMapping(value = "/wms/api/cfca3201")
//     Result<?> cfca3201(@RequestBody CreateContractVO createContractVO);


//    /**
//     * 上传签署合同
//     * @param uploadContractVO
//     * @return
//     */
//    @PostMapping(value = "/wms/api/cfca3203")
//    Result<?>cacf3203(@RequestBody UploadContractVO uploadContractVO);

    /**
     * 个人开户
     *
     * @param personName
     * @param identTypeCode
     * @param identNo
     * @param mobilePhone
     * @param email
     * @param authenticationMode
     * @return
     */
    @GetMapping(value = "/wms/api/cfca3001")
    Result cfca3001(@RequestParam(name = "personName", required = false) String personName,
                    @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
                    @RequestParam(name = "identNo", required = false) String identNo,
                    @RequestParam(name = "mobilePhone", required = false) String mobilePhone,
                    @RequestParam(name = "email", required = false) String email,
                    @RequestParam(name = "authenticationMode", required = false) String authenticationMode);


    /**
     * 发送验证码
     *
     * @param userId
     * @param projectCode
     * @return
     */
    @GetMapping("/wms/api/cfca3101")
    Result cfca3101(@RequestParam(name = "userId", required = false) String userId,
                    @RequestParam(name = "projectCode", required = false) String projectCode
    );

    @GetMapping("/wms/api/cfca3102")
    Result cfca3102(@RequestParam(name = "userId", required = false) String userId,
                    @RequestParam(name = "projectCode", required = false) String projectCode,
                    @RequestParam(name = "checkCode", required = false) String checkCode
    );


//    @PostMapping("/wms/api/cfca3203")
//    Result<?> cfca3203(@RequestPart("file") MultipartFile file,
//                       @RequestParam("userId") String userId);

    @PostMapping("/wms/api/cfca3203")
    Result<?> cfca3203(@RequestParam("path") String path,@RequestParam("userId") String userId,@RequestParam("projectCode") String projectCode,@RequestParam("type") String type);


    @GetMapping("/wms/api/cfcaDownload")
    Result<?> cfcaDownload(@RequestParam("contractNo") String contractNo);

}
