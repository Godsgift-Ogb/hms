package com.enovission.hms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentConfirmationDto {
    private String adminIdentityCardNumber;
    private String doctorIdentityCardNumber;
    private Long appointmentId;
}
