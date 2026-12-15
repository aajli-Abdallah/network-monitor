package com.networkmonitor.controller;

import com.networkmonitor.model.Device;
import com.networkmonitor.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeviceRepository deviceRepository;

    private Device testDevice;

    @BeforeEach
    void setUp() {
        deviceRepository.deleteAll();
        testDevice = deviceRepository.save(Device.builder()
                .ipAddress("192.0.2.1")
                .macAddress("aa:bb:cc:dd:ee:ff")
                .hostname("test-host.local")
                .vendor("Test Vendor")
                .status(Device.DeviceStatus.ONLINE)
                .responseTimeMs(5L)
                .build());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllDevices_returnsPageWithDevice() throws Exception {
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].ipAddress", is("192.0.2.1")));
    }

    @Test
    void getAllDevices_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getDeviceById_existingDevice_returnsDevice() throws Exception {
        mockMvc.perform(get("/api/devices/" + testDevice.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ipAddress", is("192.0.2.1")))
                .andExpect(jsonPath("$.macAddress", is("aa:bb:cc:dd:ee:ff")))
                .andExpect(jsonPath("$.status", is("ONLINE")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getDeviceById_nonExistentDevice_returns404() throws Exception {
        mockMvc.perform(get("/api/devices/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getOnlineDevices_returnsOnlyOnlineDevices() throws Exception {
        mockMvc.perform(get("/api/devices/online"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status", is("ONLINE")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void updateDevice_setsAliasAndNotes() throws Exception {
        mockMvc.perform(put("/api/devices/" + testDevice.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"alias": "My Test Device", "notes": "Important server"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alias", is("My Test Device")))
                .andExpect(jsonPath("$.notes", is("Important server")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteDevice_existingDevice_returns204() throws Exception {
        mockMvc.perform(delete("/api/devices/" + testDevice.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteDevice_nonExistentDevice_returns404() throws Exception {
        mockMvc.perform(delete("/api/devices/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
