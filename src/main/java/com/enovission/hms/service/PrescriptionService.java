package com.enovission.hms.service;

import com.enovission.hms.dto.PrescriptionDto;
import com.enovission.hms.utils.Response;

public interface PrescriptionService {
    Response<?> givesPrescription(PrescriptionDto prescriptionDto);
}
