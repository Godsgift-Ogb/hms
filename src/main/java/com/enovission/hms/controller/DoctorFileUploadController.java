package com.enovission.hms.controller;

import com.enovission.hms.service.FileStorageService;
import com.enovission.hms.service.serviceImpl.FileStorageServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/doctorFileUpload")
@Tag(name = "Doctor File Upload Management Apis")
public class DoctorFileUploadController {
    private final FileStorageService fileStorageService;
    private static final Logger log = Logger.getLogger(DoctorFileUploadController.class.getName());

    public DoctorFileUploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }


    @Operation(
            summary = "File Upload",
            description = "Doctor Uploads a File as a Means Of Identification"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Uploaded file"
    )
    @PostMapping("/upload-file/{doctorId}")
    public boolean uploadFile(@RequestParam("file") MultipartFile file, @PathVariable  Long doctorId) throws IOException {
        try{
            fileStorageService.uploadFile(file, doctorId);
            return true;
        }catch (IOException e) {
            log.log(Level.SEVERE, "Exception during upload", e);
        }
        return false;
    }
}

