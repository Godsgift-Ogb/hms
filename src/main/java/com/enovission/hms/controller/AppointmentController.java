package com.enovission.hms.controller;

import com.enovission.hms.dto.AppointmentDto;
import com.enovission.hms.dto.IdentityCardDto;
import com.enovission.hms.dto.UserDTO;
import com.enovission.hms.repo.UserRepo;
import com.enovission.hms.service.AppointmentService;
import com.enovission.hms.service.UserService;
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
@RequestMapping("/api/appointment")
@Tag(name = "Appointment Management Apis")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Operation(
            summary = "Books Appointments",
            description = "The User Books an Appointments "
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Creates a New Doctor"
    )
    @PostMapping("/bookAppointment")
    public ResponseEntity<Response> bookAppointment(@RequestBody AppointmentDto appointmentDto){
        Response bookAppointment =  appointmentService.bookAppointment(appointmentDto);
        return new ResponseEntity<>(bookAppointment, HttpStatus.OK);
    }


}
