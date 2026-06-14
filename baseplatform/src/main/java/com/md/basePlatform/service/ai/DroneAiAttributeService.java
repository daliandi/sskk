package com.md.basePlatform.service.ai;

import com.md.basePlatform.domain.Drone;

/**
 * 根据无人机基础信息自动生成规格属性（对外可替换为真实大模型 API）。
 */
public interface DroneAiAttributeService {

    /**
     * 生成 AI 属性 JSON 字符串。
     *
     * @param drone 包含名称、序列号等上下文
     * @return JSON 文本
     */
    String generateAttributes(Drone drone);
}
