package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.dto.DoctorDTO;
import com.enovission.hms.entity.Doctor;
import com.enovission.hms.repo.DoctorRepo;
import com.enovission.hms.service.FileStorageService;
import jakarta.persistence.Id;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Optional;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private final DoctorRepo doctorRepo;
    private static final String STORAGE_DIRECTORY = "E:\\New folder";

    public FileStorageServiceImpl(DoctorRepo doctorRepo) {
        this.doctorRepo = doctorRepo;
    }
    @Override
    public void uploadFile(MultipartFile fileToSave, Long doctorId) throws IOException {
        Optional<Doctor> findDoctor = doctorRepo.findById(doctorId);
        if (findDoctor.isPresent()) {
            var targetFile = new File(STORAGE_DIRECTORY + File.separator + fileToSave.getOriginalFilename());
            if (!Objects.equals(targetFile.getParent(), STORAGE_DIRECTORY)) {
                throw new SecurityException("Unsupported filename!");
            }
            Files.copy(fileToSave.getInputStream(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        if (fileToSave == null) {
            throw new NullPointerException("fileToSave is null");
        }

    }
}

