package com.md.basePlatform.repository.mapper;

import com.md.basePlatform.domain.Drone;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis 无人机 Mapper（由 {@link com.md.basePlatform.BasePlatformApplication} 上
 * {@code @MapperScan} 扫描注册，勿再标 {@code @Mapper} 以免重复代理导致 XML 未绑定）。
 */
public interface DroneMapper {

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 实体或 null
     */
    Drone findById(@Param("id") Long id);

    /**
     * 查询全部。
     *
     * @return 列表
     */
    List<Drone> findAll();

    /**
     * 插入并回填主键。
     *
     * @param drone 实体
     * @return 影响行数
     */
    int insert(Drone drone);

    /**
     * 更新。
     *
     * @param drone 实体
     * @return 影响行数
     */
    int update(Drone drone);

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}
