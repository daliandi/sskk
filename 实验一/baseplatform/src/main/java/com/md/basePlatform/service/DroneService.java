package com.md.basePlatform.service;

import com.md.basePlatform.domain.Drone;

import java.util.List;
import java.util.Optional;

/**
 * 无人机业务接口。
 */
public interface DroneService {

    /**
     * 列表查询。
     *
     * @return 全部无人机
     */
    List<Drone> list();

    /**
     * 详情。
     *
     * @param id 主键
     * @return Optional
     */
    Optional<Drone> get(Long id);

    /**
     * 新增（写入前自动生成 AI 属性）。
     *
     * @param drone 表单数据
     */
    void create(Drone drone);

    /**
     * 修改（保存前刷新 AI 属性）。
     *
     * @param drone 表单数据
     */
    void update(Drone drone);

    /**
     * 删除。
     *
     * @param id 主键
     */
    void delete(Long id);
}
