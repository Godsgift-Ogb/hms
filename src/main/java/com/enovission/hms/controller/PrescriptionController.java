package com.enovission.hms.controller;

import com.enovission.hms.dto.AppointmentDto;
import com.enovission.hms.dto.PrescriptionDto;
import com.enovission.hms.service.PrescriptionService;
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
@RequestMapping("/api/prescription")
@Tag(name = "Prescription Management Apis")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @Operation(
            summary = "Prescription",
            description = "The Doctor Gives Prescription Using The Appointment And Updates Status To Done"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 New Prescription Created"
    )
    @PostMapping("/givesPrescription")
    public ResponseEntity<Response> givesPrescription(@RequestBody PrescriptionDto prescriptionDto){
        Response givesPrescription =  prescriptionService.givesPrescription(prescriptionDto);
        return new ResponseEntity<>(givesPrescription, HttpStatus.OK);
    }

}
