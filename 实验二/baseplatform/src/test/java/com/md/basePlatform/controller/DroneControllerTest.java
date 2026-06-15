package com.md.basePlatform.controller;

import com.md.basePlatform.domain.Drone;
import com.md.basePlatform.service.DroneService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DroneControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DroneService droneService;

    @Test
    void should_redirect_after_create_when_valid() throws Exception {
        mockMvc.perform(post("/drones")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Test Drone")
                        .param("serialNumber", "SN-100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/drones"));

        verify(droneService).create(any(Drone.class));
    }

    @Test
    void should_return_list_page_with_vue_and_db_profile() throws Exception {
        when(droneService.list()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/drones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/webjars/vue/3.4.27/dist/vue.global.prod.js")))
                .andExpect(content().string(containsString("sqlite")));
    }
}
