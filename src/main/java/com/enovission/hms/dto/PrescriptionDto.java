package com.enovission.hms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionDto {
    private String medicationName;
    private String dosage;
    private String dosageForm;
    private String reasonForPrescription;
    private Long appointmentId;
    private String identityCardNumber;
}
