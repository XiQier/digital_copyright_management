package com.qukuailian.drp.modules.config.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.modules.config.entity.SensitiveWord;
import com.qukuailian.drp.modules.config.mapper.SensitiveWordMapper;
import com.qukuailian.drp.modules.config.service.SensitiveWordService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 敏感词服务实现。
 * 负责检测文本是否命中敏感词、过滤敏感内容以及查询当前启用词库。
 */
@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {

    /**
     * 检查文本是否包含敏感词。
     * 适合在提交举报、作品描述等场景提前做内容治理。
     */
    @Override
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String normalized = text.toLowerCase();
        return this.lambdaQuery()
                .eq(SensitiveWord::getEnabled, 1)
                .list()
                .stream()
                .map(SensitiveWord::getWord)
                .filter(word -> word != null && !word.isBlank())
                .map(String::toLowerCase)
                .anyMatch(normalized::contains);
    }

    /**
     * 过滤文本中的敏感词。
     * 返回值通常会把命中的敏感内容替换为脱敏占位符。
     */
    @Override
    public String filterSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String result = text;
        for (SensitiveWord w : this.lambdaQuery().eq(SensitiveWord::getEnabled, 1).list()) {
            if (w.getWord() != null && !w.getWord().isBlank()) {
                String word = w.getWord();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < word.length(); i++) {
                    sb.append("*");
                }
                result = result.replaceAll("(?i)" + Pattern.quote(word), sb.toString());
            }
        }
        return result;
    }

    /**
     * 获取当前启用的敏感词列表。
     * 该结果是检测与过滤逻辑的基础数据来源。
     */
    @Override
    public java.util.List<String> getEnabledWords() {
        return this.lambdaQuery()
                .eq(SensitiveWord::getEnabled, 1)
                .list()
                .stream()
                .map(SensitiveWord::getWord)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取文本中命中的敏感词（去重，按词库顺序输出）。
     */
    @Override
    public List<String> getMatchedSensitiveWords(String text) {
        if (text == null || text.isBlank()) {
            return java.util.Collections.emptyList();
        }

        String normalized = text.toLowerCase();
        LinkedHashSet<String> matched = new LinkedHashSet<>();

        this.lambdaQuery()
                .eq(SensitiveWord::getEnabled, 1)
                .list()
                .stream()
                .map(SensitiveWord::getWord)
                .filter(word -> word != null && !word.isBlank())
                .forEach(word -> {
                    if (normalized.contains(word.toLowerCase())) {
                        matched.add(word);
                    }
                });

        return List.copyOf(matched);
    }
}
