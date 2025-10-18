package com.enovission.hms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class DoctorDTO {
    private Long id;
    private String university;
    private String idCardNumber;
    private String graduationYear;
    private String certificates;
    private String specialisation;
    private Long experience;
    private Long userId;
}
