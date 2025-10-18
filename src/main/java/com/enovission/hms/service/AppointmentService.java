package com.enovission.hms.service;

import com.enovission.hms.dto.AppointmentDto;
import com.enovission.hms.utils.Response;

public interface AppointmentService {
    Response<?>bookAppointment(AppointmentDto appointmentDto);
}
