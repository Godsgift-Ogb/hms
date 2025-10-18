package com.enovission.hms.controller;

import com.enovission.hms.dto.DoctorDTO;
import com.enovission.hms.entity.Doctor;
import com.enovission.hms.service.DoctorService;
import com.enovission.hms.utils.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctor")
@Tag(name = "Doctor Management Apis")
public class DoctorController {
    private  final DoctorService doctorService;
    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @Operation(
            summary = "Creates a New Doctor",
            description = "Creates a New Doctor With Special Details"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Creates a New Doctor"
    )
    @PostMapping("/create")
    public ResponseEntity <Response> createDoctor(@RequestBody DoctorDTO doctorDTO){
        Response createDoctor = doctorService.doctorRegistration(doctorDTO);
        return new ResponseEntity<>(createDoctor, HttpStatus.OK);

    }
}
