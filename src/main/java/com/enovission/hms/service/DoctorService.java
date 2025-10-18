package com.enovission.hms.service;

import com.enovission.hms.dto.DoctorDTO;
import com.enovission.hms.dto.UserDTO;
import com.enovission.hms.utils.Response;

public interface DoctorService {
    Response doctorRegistration(DoctorDTO doctorDTO);

}
