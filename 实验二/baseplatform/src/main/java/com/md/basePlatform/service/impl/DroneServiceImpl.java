package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.repository.DroneRepository;
import com.md.basePlatform.service.DroneService;
import com.md.basePlatform.service.ai.DroneAiAttributeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * 无人机业务层实现类
 * <p>
 * 负责处理无人机的核心业务逻辑，包括：
 * - CRUD操作
 * - AI属性自动生成
 * - 事务管理
 */
@Service
public class DroneServiceImpl implements DroneService {

    // 日期时间格式化器（ISO标准格式）
    private static final DateTimeFormatter TS = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // 依赖注入的数据访问层和AI服务
    private final DroneRepository droneRepository;           // 数据访问层
    private final DroneAiAttributeService droneAiAttributeService;  // AI属性生成服务

    /**
     * 构造函数：依赖注入
     * 
     * @param droneRepository           无人机数据访问接口
     * @param droneAiAttributeService   AI属性生成服务接口
     */
    public DroneServiceImpl(DroneRepository droneRepository,
                            DroneAiAttributeService droneAiAttributeService) {
        this.droneRepository = droneRepository;
        this.droneAiAttributeService = droneAiAttributeService;
    }

    /**
     * 获取所有无人机列表
     * 
     * @return 无人机列表
     */
    @Override
    public List<Drone> list() {
        // 直接委托数据访问层查询所有数据
        return droneRepository.findAll();
    }

    /**
     * 根据ID获取单个无人机
     * 
     * @param id 无人机ID
     * @return 包含无人机的Optional（可能为空）
     */
    @Override
    public Optional<Drone> get(Long id) {
        // 委托数据访问层根据ID查询
        return droneRepository.findById(id);
    }

    /**
     * 创建新无人机
     * <p>
     * 创建流程：
     * 1. 调用AI服务生成规格属性
     * 2. 设置创建时间和更新时间
     * 3. 保存到数据库
     * 
     * @param drone 无人机实体（包含name和serialNumber）
     */
    @Override
    @Transactional  // 开启事务管理
    public void create(Drone drone) {
        // 获取当前时间
        String now = LocalDateTime.now().format(TS);
        
        // 调用AI服务自动生成规格属性（JSON格式）
        drone.setAiAttributes(droneAiAttributeService.generateAttributes(drone));
        
        // 设置创建时间
        drone.setCreatedAt(now);
        // 设置更新时间
        drone.setUpdatedAt(now);
        
        // 保存到数据库
        droneRepository.save(drone);
    }

    /**
     * 更新无人机信息
     * <p>
     * 更新流程：
     * 1. 查询现有记录验证是否存在
     * 2. 保留原创建时间
     * 3. 调用AI服务重新生成规格属性
     * 4. 更新数据库
     * 
     * @param drone 包含更新数据的无人机实体
     * @throws IllegalArgumentException 如果无人机不存在
     */
    @Override
    @Transactional  // 开启事务管理
    public void update(Drone drone) {
        // 先查询现有记录，验证ID是否存在
        Drone existing = droneRepository.findById(drone.getId())
                .orElseThrow(() -> new IllegalArgumentException("无人机不存在: " + drone.getId()));
        
        // 获取当前时间
        String now = LocalDateTime.now().format(TS);
        
        // 保留原来的创建时间（不允许修改）
        drone.setCreatedAt(existing.getCreatedAt());
        
        // 调用AI服务重新生成规格属性（根据更新后的名称）
        drone.setAiAttributes(droneAiAttributeService.generateAttributes(drone));
        
        // 设置更新时间
        drone.setUpdatedAt(now);
        
        // 更新数据库
        droneRepository.update(drone);
    }

    /**
     * 删除无人机
     * 
     * @param id 要删除的无人机ID
     */
    @Override
    @Transactional  // 开启事务管理
    public void delete(Long id) {
        // 委托数据访问层删除
        droneRepository.deleteById(id);
    }
}
