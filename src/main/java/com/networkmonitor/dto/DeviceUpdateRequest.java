package com.networkmonitor.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceUpdateRequest {

    @Size(max = 255, message = "Alias must not exceed 255 characters")
    private String alias;

    @Size(max = 5000, message = "Notes must not exceed 5000 characters")
    private String notes;
}
