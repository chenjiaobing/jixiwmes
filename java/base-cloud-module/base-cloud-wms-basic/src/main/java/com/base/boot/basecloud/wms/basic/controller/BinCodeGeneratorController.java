package com.base.boot.basecloud.wms.basic.controller;

import com.base.common.api.vo.Result;
import com.base.boot.basecloud.wms.basic.service.IBinCodeGeneratorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Description: 仓位编码生成控制器
 * @Author: base-boot
 * @Date:   2024-01-01
 * @Version: V1.0
 */
@Api(tags="仓位编码生成")
@RestController
@RequestMapping("/base/binCodeGenerator")
public class BinCodeGeneratorController {

    @Autowired
    private IBinCodeGeneratorService binCodeGeneratorService;

    /**
     * 生成高架库仓位编码
     *
     * @param prefix 编码前缀
     * @param channelGroup 通道组别
     * @param level 货位层数
     * @param binNumber 货位编号
     * @return 生成的仓位编码
     */
    @ApiOperation(value="生成高架库仓位编码", notes="根据前缀、通道组别、层数和货位编号生成高架库仓位编码")
    @GetMapping(value = "/generateHighRackBinCode")
    public Result<?> generateHighRackBinCode(
            @ApiParam(name="prefix", value="编码前缀", required=true) @RequestParam String prefix,
            @ApiParam(name="channelGroup", value="通道组别", required=true) @RequestParam Integer channelGroup,
            @ApiParam(name="level", value="货位层数", required=true) @RequestParam Integer level,
            @ApiParam(name="binNumber", value="货位编号", required=true) @RequestParam Integer binNumber) {
        try {
            String binCode = binCodeGeneratorService.generateHighRackBinCode(prefix, channelGroup, level, binNumber);
            return Result.OK("生成成功", binCode);
        } catch (Exception e) {
            return Result.error("生成失败: " + e.getMessage());
        }
    }

    /**
     * 生成平库仓位编码
     *
     * @param prefix 编码前缀
     * @param binGroup 库位组别
     * @param binSequence 库位序列
     * @param side 左右标识（L/R）
     * @return 生成的仓位编码
     */
    @ApiOperation(value="生成平库仓位编码", notes="根据前缀、库位组别、序列和左右标识生成平库仓位编码")
    @GetMapping(value = "/generateFlatWarehouseBinCode")
    public Result<?> generateFlatWarehouseBinCode(
            @ApiParam(name="prefix", value="编码前缀", required=true) @RequestParam String prefix,
            @ApiParam(name="binGroup", value="库位组别", required=true) @RequestParam Integer binGroup,
            @ApiParam(name="binSequence", value="库位序列", required=true) @RequestParam Integer binSequence,
            @ApiParam(name="side", value="左右标识（L/R）", required=true) @RequestParam String side) {
        try {
            String binCode = binCodeGeneratorService.generateFlatWarehouseBinCode(prefix, binGroup, binSequence, side);
            return Result.OK("生成成功", binCode);
        } catch (Exception e) {
            return Result.error("生成失败: " + e.getMessage());
        }
    }

    /**
     * 批量生成仓位编码
     *
     * @param prefix 编码前缀
     * @param warehouseType 仓库类型（G-高架库，A-平库）
     * @param params 生成参数
     * @return 生成的仓位编码列表
     */
    @ApiOperation(value="批量生成仓位编码", notes="根据前缀、仓库类型和参数批量生成仓位编码")
    @PostMapping(value = "/batchGenerateBinCodes")
    public Result<?> batchGenerateBinCodes(
            @ApiParam(name="prefix", value="编码前缀", required=true) @RequestParam String prefix,
            @ApiParam(name="warehouseType", value="仓库类型（G-高架库，A-平库）", required=true) @RequestParam String warehouseType,
            @ApiParam(name="params", value="生成参数", required=true) @RequestBody Map<String, Object> params) {
        try {
            List<String> binCodes = binCodeGeneratorService.batchGenerateBinCodes(prefix, warehouseType, params);
            return Result.OK("生成成功", binCodes);
        } catch (Exception e) {
            return Result.error("生成失败: " + e.getMessage());
        }
    }

}
