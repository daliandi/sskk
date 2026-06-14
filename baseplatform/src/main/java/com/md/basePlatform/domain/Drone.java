package com.md.basePlatform.domain;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 无人机领域实体，映射表 {@code drone}。
 * <p>
 * 用户填写名称、序列号及可选规格字段；{@link #aiAttributes} 在保存/更新时由
 * {@link com.md.basePlatform.service.ai.DroneAiAttributeService} 自动生成（JSON 文本）。
 * 校验注解由 Hibernate Validator 6.0 在 Controller 层 {@code @Valid} 触发。
 */
public class Drone implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank
    @Size(max = 128)
    private String name;

    @NotBlank
    @Size(max = 64)
    private String serialNumber;

    /** 空机重量（kg） */
    @DecimalMin(value = "0", inclusive = true, message = "不能为负")
    @DecimalMax(value = "9999", message = "数值过大")
    private Double emptyWeightKg;

    /** 最大起飞重量（kg） */
    @DecimalMin(value = "0", inclusive = true, message = "不能为负")
    @DecimalMax(value = "9999", message = "数值过大")
    private Double maxTakeoffWeightKg;

    /** 续航时间（分钟） */
    @Min(0)
    @Max(value = 99999, message = "数值过大")
    private Integer enduranceMinutes;

    /** 电池容量（mAh） */
    @Min(0)
    @Max(value = 999999, message = "数值过大")
    private Integer batteryCapacityMah;

    /** 最大飞行高度（米） */
    @Min(0)
    @Max(value = 20000, message = "数值过大")
    private Integer maxAltitudeMeters;

    /** 最大水平速度（km/h） */
    @DecimalMin(value = "0", inclusive = true, message = "不能为负")
    @DecimalMax(value = "500", message = "数值过大")
    private Double maxHorizontalSpeedKmh;

    /** 相机规格描述 */
    @Size(max = 256)
    private String cameraSpec;

    /** 抗风等级（级） */
    @Min(0)
    @Max(value = 12, message = "一般为 0–12 级")
    private Integer windResistanceLevel;

    /**
     * AI 生成的规格属性（JSON 文本）。
     */
    @Size(max = 4000)
    private String aiAttributes;

    @Size(max = 512)
    private String remark;

    private String createdAt;
    private String updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Double getEmptyWeightKg() {
        return emptyWeightKg;
    }

    public void setEmptyWeightKg(Double emptyWeightKg) {
        this.emptyWeightKg = emptyWeightKg;
    }

    public Double getMaxTakeoffWeightKg() {
        return maxTakeoffWeightKg;
    }

    public void setMaxTakeoffWeightKg(Double maxTakeoffWeightKg) {
        this.maxTakeoffWeightKg = maxTakeoffWeightKg;
    }

    public Integer getEnduranceMinutes() {
        return enduranceMinutes;
    }

    public void setEnduranceMinutes(Integer enduranceMinutes) {
        this.enduranceMinutes = enduranceMinutes;
    }

    public Integer getBatteryCapacityMah() {
        return batteryCapacityMah;
    }

    public void setBatteryCapacityMah(Integer batteryCapacityMah) {
        this.batteryCapacityMah = batteryCapacityMah;
    }

    public Integer getMaxAltitudeMeters() {
        return maxAltitudeMeters;
    }

    public void setMaxAltitudeMeters(Integer maxAltitudeMeters) {
        this.maxAltitudeMeters = maxAltitudeMeters;
    }

    public Double getMaxHorizontalSpeedKmh() {
        return maxHorizontalSpeedKmh;
    }

    public void setMaxHorizontalSpeedKmh(Double maxHorizontalSpeedKmh) {
        this.maxHorizontalSpeedKmh = maxHorizontalSpeedKmh;
    }

    public String getCameraSpec() {
        return cameraSpec;
    }

    public void setCameraSpec(String cameraSpec) {
        this.cameraSpec = cameraSpec;
    }

    public Integer getWindResistanceLevel() {
        return windResistanceLevel;
    }

    public void setWindResistanceLevel(Integer windResistanceLevel) {
        this.windResistanceLevel = windResistanceLevel;
    }

    public String getAiAttributes() {
        return aiAttributes;
    }

    public void setAiAttributes(String aiAttributes) {
        this.aiAttributes = aiAttributes;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
