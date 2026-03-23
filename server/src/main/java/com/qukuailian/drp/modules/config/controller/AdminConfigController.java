package com.qukuailian.drp.modules.config.controller;

import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.config.entity.SensitiveWord;
import com.qukuailian.drp.modules.config.entity.ViolationRule;
import com.qukuailian.drp.modules.config.service.SensitiveWordService;
import com.qukuailian.drp.modules.config.service.ViolationRuleService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 配置管理（管理员）控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "配置管理（管理员）")
@RestController
@RequestMapping("/api/admin/config")
public class AdminConfigController {

    @Resource
    private SensitiveWordService sensitiveWordService;

    @Resource
    private ViolationRuleService violationRuleService;

    /**
     * 分页查询敏感词。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "分页查询敏感词")
    @GetMapping("/sensitive-words")
    public Result<Page<SensitiveWord>> listSensitiveWords(@RequestParam(value = "page", defaultValue = "1") Long page,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        return Result.ok(sensitiveWordService.page(new Page<>(page, pageSize)));
    }

    /**
     * 保存敏感词。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "保存敏感词")
    @PostMapping("/sensitive-words")
    public Result<Boolean> saveSensitiveWord(@RequestBody SensitiveWord word) {
        LocalDateTime now = LocalDateTime.now();
        word.setUpdatedAt(now);

        // 兼容“新增 + 编辑复用同一个接口”：
        // - 新增：id 为空，执行 insert
        // - 编辑：id 不为空，执行 updateById，避免重复主键
        if (word.getId() == null) {
            word.setCreatedAt(now);
            return Result.ok(sensitiveWordService.save(word));
        }

        return Result.ok(sensitiveWordService.updateById(word));
    }

    /**
     * 删除敏感词。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "删除敏感词")
    @DeleteMapping("/sensitive-words/{id}")
    public Result<Boolean> deleteSensitiveWord(@PathVariable("id") Long id) {
        return Result.ok(sensitiveWordService.removeById(id));
    }

    /**
     * 分页查询违规规则。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "分页查询违规规则")
    @GetMapping("/violation-rules")
    public Result<Page<ViolationRule>> listViolationRules(@RequestParam(value = "page", defaultValue = "1") Long page,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        return Result.ok(violationRuleService.page(new Page<>(page, pageSize)));
    }

    /**
     * 保存违规规则。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "保存违规规则")
    @PostMapping("/violation-rules")
    public Result<Boolean> saveViolationRule(@RequestBody ViolationRule rule) {
        LocalDateTime now = LocalDateTime.now();
        rule.setUpdatedAt(now);

        // 兼容“新增 + 编辑复用同一个接口”：
        // - 新增：id 为空，执行 insert
        // - 编辑：id 不为空，执行 updateById，避免重复主键
        if (rule.getId() == null) {
            rule.setCreatedAt(now);
            return Result.ok(violationRuleService.save(rule));
        }

        return Result.ok(violationRuleService.updateById(rule));
    }

    /**
     * 删除违规规则。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "删除违规规则")
    @DeleteMapping("/violation-rules/{id}")
    public Result<Boolean> deleteViolationRule(@PathVariable("id") Long id) {
        return Result.ok(violationRuleService.removeById(id));
    }
}
