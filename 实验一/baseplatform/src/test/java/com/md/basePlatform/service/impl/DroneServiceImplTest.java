package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.repository.DroneRepository;
import com.md.basePlatform.service.ai.DroneAiAttributeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DroneServiceImplTest {

    @Mock
    private DroneRepository droneRepository;

    @Mock
    private DroneAiAttributeService droneAiAttributeService;

    @InjectMocks
    private DroneServiceImpl droneService;

    @Test
    void should_persist_drone_with_ai_attributes_when_create() {
        when(droneAiAttributeService.generateAttributes(any(Drone.class))).thenReturn("{\"k\":\"v\"}");

        Drone input = new Drone();
        input.setName("DJI Mini");
        input.setSerialNumber("SN-001");

        droneService.create(input);

        ArgumentCaptor<Drone> captor = ArgumentCaptor.forClass(Drone.class);
        verify(droneRepository).save(captor.capture());
        Drone saved = captor.getValue();
        assertThat(saved.getAiAttributes()).contains("k");
        assertThat(saved.getCreatedAt()).isNotBlank();
        assertThat(saved.getUpdatedAt()).isNotBlank();
    }

    @Test
    void should_update_when_record_exists() {
        Drone existing = new Drone();
        existing.setId(1L);
        existing.setCreatedAt("2020-01-01T00:00:00");

        when(droneRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(droneAiAttributeService.generateAttributes(any(Drone.class))).thenReturn("{}");

        Drone update = new Drone();
        update.setId(1L);
        update.setName("X");
        update.setSerialNumber("Y");

        droneService.update(update);

        verify(droneRepository).update(any(Drone.class));
    }
}
