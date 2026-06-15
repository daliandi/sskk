package com.md.basePlatform.controller;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.DroneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 无人机 RESTful API 控制器
 * 提供前后端分离的 JSON 格式接口，支持跨域访问
 * <p>
 * 接口列表：
 * - GET  /api/drones        获取所有无人机列表
 * - GET  /api/drones/{id}   获取单个无人机详情
 * - POST /api/drones        创建新无人机（AI自动生成属性）
 * - PUT  /api/drones/{id}   更新无人机信息（AI刷新属性）
 * - DELETE /api/drones/{id} 删除无人机
 */
@RestController
@RequestMapping("/api/drones")
@CrossOrigin(origins = "*")  // 允许跨域访问
public class DroneApiController {

    // 注入业务层服务（构造器注入方式）
    private final DroneService droneService;

    /**
     * 构造函数：依赖注入无人机业务服务
     * @param droneService 无人机业务逻辑服务
     */
    public DroneApiController(DroneService droneService) {
        this.droneService = droneService;
    }

    /**
     * 获取所有无人机列表
     * GET /api/drones
     * 
     * @return 包含所有无人机的列表（HTTP 200）
     */
    @GetMapping
    public ResponseEntity<List<Drone>> list() {
        // 调用业务层获取列表数据
        List<Drone> drones = droneService.list();
        // 返回成功响应，包含数据
        return ResponseEntity.ok(drones);
    }

    /**
     * 获取单个无人机详情
     * GET /api/drones/{id}
     * 
     * @param id 无人机ID
     * @return 找到返回无人机对象（HTTP 200），未找到返回404
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {
        // 根据ID查询无人机
        Optional<Drone> drone = droneService.get(id);
        if (drone.isPresent()) {
            // 找到数据，返回200和对象
            return ResponseEntity.ok(drone.get());
        } else {
            // 未找到，返回404 Not Found
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 创建新无人机
     * POST /api/drones
     * <p>
     * 创建时会自动调用AI服务生成规格属性
     * 
     * @param drone 前端提交的无人机数据（包含name和serialNumber）
     * @return 成功返回包含创建结果的Map，失败返回错误信息
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Drone drone) {
        try {
            // 调用业务层创建（内部会自动生成AI属性）
            droneService.create(drone);
            
            // 创建后重新查询获取完整数据（包含AI生成的属性）
            Drone created = droneService.get(drone.getId()).orElse(drone);
            
            // 返回成功响应
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "无人机创建成功，AI已生成规格属性",
                "data", created
            ));
        } catch (Exception e) {
            // 捕获异常，返回错误信息
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "创建失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 更新无人机信息
     * PUT /api/drones/{id}
     * <p>
     * 更新时会自动调用AI服务刷新规格属性
     * 
     * @param id    要更新的无人机ID
     * @param drone 前端提交的更新数据
     * @return 成功返回包含更新结果的Map，失败返回错误信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @RequestBody Drone drone) {
        try {
            // 设置要更新的ID
            drone.setId(id);
            
            // 调用业务层更新（内部会自动刷新AI属性）
            droneService.update(drone);
            
            // 更新后重新查询获取完整数据
            Drone updated = droneService.get(id).orElse(drone);
            
            // 返回成功响应
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "无人机更新成功，AI已刷新规格属性",
                "data", updated
            ));
        } catch (Exception e) {
            // 捕获异常，返回错误信息
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "更新失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 删除无人机
     * DELETE /api/drones/{id}
     * 
     * @param id 要删除的无人机ID
     * @return 成功返回成功消息，失败返回错误信息
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        try {
            // 调用业务层删除
            droneService.delete(id);
            
            // 返回成功响应
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "无人机删除成功"
            ));
        } catch (Exception e) {
            // 捕获异常，返回错误信息
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "删除失败: " + e.getMessage()
            ));
        }
    }
}
