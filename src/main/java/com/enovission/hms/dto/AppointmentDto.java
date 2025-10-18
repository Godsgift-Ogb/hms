package com.enovission.hms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointmentDto {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String description;
    private String patientIdentityCardNumber;
}
