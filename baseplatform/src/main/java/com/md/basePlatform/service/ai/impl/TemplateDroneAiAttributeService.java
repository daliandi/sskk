package com.md.basePlatform.service.ai.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.ai.DroneAiAttributeService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * 模板化AI属性生成服务实现
 * <p>
 * 功能说明：
 * 1. 根据无人机名称和序列号自动生成规格属性
 * 2. 如果用户已填写某个规格，则使用用户填写的值；否则生成合理的默认值
 * 3. 输出中文键名的JSON格式，便于前端展示
 * 4. 可替换为真实大模型API实现
 * 
 * 生成的属性包括：
 * - 机型系列（根据名称推断）
 * - 空机重量、最大起飞重量
 * - 续航时间、电池容量
 * - 最大飞行高度、最大水平速度
 * - 相机规格、抗风等级
 */
@Service
public class TemplateDroneAiAttributeService implements DroneAiAttributeService {

    // JSON序列化工具
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成无人机AI属性JSON字符串
     * <p>
     * 工作流程：
     * 1. 使用名称和序列号作为随机种子（保证相同输入产生相同输出）
     * 2. 遍历所有规格属性，优先使用用户填写的值
     * 3. 未填写的属性根据机型推断生成合理的默认值
     * 4. 序列化为格式化的JSON字符串
     * 
     * @param drone 无人机实体（包含name和serialNumber）
     * @return JSON格式的属性字符串
     */
    @Override
    public String generateAttributes(Drone drone) {
        // 使用名称和序列号作为随机种子，保证相同输入产生相同输出
        String seed = Objects.toString(drone.getName(), "") + "|" + Objects.toString(drone.getSerialNumber(), "");
        Random rnd = new Random(seed.hashCode());

        // 使用LinkedHashMap保持属性顺序
        Map<String, Object> payload = new LinkedHashMap<>();
        
        // 1. 根据名称推断机型系列
        payload.put("机型系列", inferFamilyZh(drone.getName()));

        // 2. 空机重量（优先使用用户填写的值，否则生成0.2-1.1kg之间的随机值）
        double emptyKg = drone.getEmptyWeightKg() != null
                ? drone.getEmptyWeightKg()
                : round1(0.2d + rnd.nextDouble() * 0.9d);
        payload.put("空机重量（kg）", emptyKg);

        // 3. 最大起飞重量（优先用户值，否则基于空机重量生成合理值）
        double maxKg = drone.getMaxTakeoffWeightKg() != null
                ? drone.getMaxTakeoffWeightKg()
                : Math.max(round1(emptyKg + 0.05d), round1(emptyKg + 0.2d + rnd.nextDouble() * 1.5d));
        payload.put("最大起飞重量（kg）", maxKg);

        // 4. 续航时间（优先用户值，否则生成18-45分钟）
        int endurance = drone.getEnduranceMinutes() != null
                ? drone.getEnduranceMinutes()
                : 18 + rnd.nextInt(28);
        payload.put("续航时间（分钟）", endurance);

        // 5. 电池容量（优先用户值，否则生成1800-6000mAh）
        int batteryMah = drone.getBatteryCapacityMah() != null
                ? drone.getBatteryCapacityMah()
                : 1800 + rnd.nextInt(4200);
        payload.put("电池容量（mAh）", batteryMah);

        // 6. 最大飞行高度（优先用户值，否则生成120-600米）
        int altitude = drone.getMaxAltitudeMeters() != null
                ? drone.getMaxAltitudeMeters()
                : 120 + rnd.nextInt(480);
        payload.put("最大飞行高度（米）", altitude);

        // 7. 最大水平速度（优先用户值，否则生成15-70km/h）
        double speed = drone.getMaxHorizontalSpeedKmh() != null
                ? drone.getMaxHorizontalSpeedKmh()
                : round1(15d + rnd.nextDouble() * 55d);
        payload.put("最大水平速度（km/h）", speed);

        // 8. 相机规格（优先用户值，否则随机选择4K或5.1K）
        String camera = drone.getCameraSpec() != null && !drone.getCameraSpec().trim().isEmpty()
                ? drone.getCameraSpec().trim()
                : (rnd.nextBoolean() ? "4K/60fps" : "5.1K/50fps");
        payload.put("相机规格", camera);

        // 9. 抗风等级（优先用户值，否则生成4-6级）
        int wind = drone.getWindResistanceLevel() != null
                ? drone.getWindResistanceLevel()
                : 4 + rnd.nextInt(3);
        payload.put("抗风等级（级）", wind);

        // 10. 添加生成说明和版本信息
        payload.put("生成说明", "已合并表单参数与模板推断，可替换为真实大模型 API 输出");
        payload.put("生成器版本", "template-ai-v2-zh");

        // 序列化为格式化的JSON字符串
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            return "{\"错误\":\"JSON 编码失败\"}";
        }
    }

    /**
     * 根据无人机名称推断机型系列（中文）
     * <p>
     * 支持的机型识别：
     * - Mavic 系列（大疆御系列）
     * - Mini 系列（大疆迷你系列）
     * - 农业植保机（T40/T50等）
     * - FPV穿越机
     * - 默认：通用多旋翼
     * 
     * @param name 无人机名称
     * @return 机型系列中文名
     */
    private static String inferFamilyZh(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "通用多旋翼";
        }
        String n = name.toLowerCase();
        if (n.contains("mavic")) {
            return "大疆 Mavic 系列";
        }
        if (n.contains("mini")) {
            return "大疆 Mini 系列";
        }
        if (n.contains("农业") || n.contains("ag") || n.contains("t40") || n.contains("t50")) {
            return "农业植保 / 作业机";
        }
        if (n.contains("fpv") || n.contains("穿越")) {
            return "FPV / 穿越机";
        }
        return "通用多旋翼";
    }

    /**
     * 保留一位小数的四舍五入
     * 
     * @param v 原始值
     * @return 保留一位小数的结果
     */
    private static double round1(double v) {
        return Math.round(v * 10d) / 10d;
    }
}
