package com.enovission.hms.service;

import com.enovission.hms.dto.DoctorDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {

    void uploadFile(MultipartFile fileToSave,  Long doctorId) throws IOException;
}
