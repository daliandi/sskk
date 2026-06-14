package com.md.basePlatform.repository;

import com.md.basePlatform.domain.Drone;

import java.util.List;
import java.util.Optional;

/**
 * 无人机数据访问接口。
 */
public interface DroneRepository {

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return Optional 包装
     */
    Optional<Drone> findById(Long id);

    /**
     * 查询全部。
     *
     * @return 列表
     */
    List<Drone> findAll();

    /**
     * 保存（插入）。
     *
     * @param drone 实体
     */
    void save(Drone drone);

    /**
     * 更新。
     *
     * @param drone 实体
     */
    void update(Drone drone);

    /**
     * 删除。
     *
     * @param id 主键
     */
    void deleteById(Long id);
}
