package com.md.basePlatform.repository.impl;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.repository.DroneRepository;
import com.md.basePlatform.repository.mapper.DroneMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 无人机数据访问实现（委托 MyBatis Mapper）。
 */
@Repository
public class DroneRepositoryImpl implements DroneRepository {

    private final DroneMapper droneMapper;

    public DroneRepositoryImpl(DroneMapper droneMapper) {
        this.droneMapper = droneMapper;
    }

    @Override
    public Optional<Drone> findById(Long id) {
        return Optional.ofNullable(droneMapper.findById(id));
    }

    @Override
    public List<Drone> findAll() {
        return droneMapper.findAll();
    }

    @Override
    public void save(Drone drone) {
        droneMapper.insert(drone);
    }

    @Override
    public void update(Drone drone) {
        droneMapper.update(drone);
    }

    @Override
    public void deleteById(Long id) {
        droneMapper.deleteById(id);
    }
}
