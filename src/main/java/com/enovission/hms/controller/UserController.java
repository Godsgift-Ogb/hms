package com.enovission.hms.controller;

import com.enovission.hms.dto.*;
import com.enovission.hms.service.UserService;
import com.enovission.hms.utils.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User Account Management Apis")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Create a New User",
            description = "Creating a new User And Assigning an Identity Card Id"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Created"
    )
    @PostMapping("/create")
    public ResponseEntity<Response> userRegistration(@RequestBody UserDTO userDto){
       Response userReg =  userService.userRegistration(userDto);
       return new ResponseEntity<>(userReg, HttpStatus.OK);
    }

    @Operation(
            summary = "Log In a New User",
            description = "Logging In a New User To Have Access To The App"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Created Generates Token"
    )
    @PostMapping("/login")
    public ResponseEntity<Response> loginUser(@RequestBody LoginDTO loginDTO){
        Response userLogin =  userService.loginUser(loginDTO);
        return new ResponseEntity<>(userLogin, HttpStatus.OK);
    }
    @Operation(
            summary = "Appointments Of a User",
            description = "A Logged in User Able To Have Access To His/Her Appointments"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 lists Of Appointments"
    )
    @PostMapping("/viewAppointments")
    public ResponseEntity<Response<?>> viewAppointments(@RequestBody IdentityCardDto identityCardDto){
        Response<?> viewAppointments =  userService.viewAppointments(identityCardDto);
        return new ResponseEntity<>(viewAppointments, HttpStatus.OK);
    }

    @Operation(
            summary = "User Details",
            description = "A Logged in User Able To See His/Her Details"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 User Details"
    )
    @PostMapping("/viewPatient")
    public ResponseEntity<Response<?>> viewPatient(@RequestBody IdentityCardDto identityCardDto){
        Response<?> viewPatient =  userService.viewPatientProfile(identityCardDto);
        return new ResponseEntity<>(viewPatient, HttpStatus.OK);
    }

    @Operation(
            summary = "Doctor Details",
            description = "A Logged in Doctor Able To See His/Her Details"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Doctor Details"
    )
    @PostMapping("/viewDoctor")
    public ResponseEntity<Response<?>> viewDoctor(@RequestBody IdentityCardDto identityCardDto){
        Response<?> viewDoctor =  userService.viewDoctorProfile(identityCardDto);
        return new ResponseEntity<>(viewDoctor, HttpStatus.OK);
    }

    @Operation(
            summary = "Forgot Password",
            description = "Any User Can Access This End Point It Sends a Token To The User Email"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Sends a Token To User Email"
    )
    @PostMapping("/forgotPassword")
    public ResponseEntity<Response<?>> forgotPassword(@RequestBody ForgotPasswordDto ForgotPasswordDto){
        Response<?> forgotPassword =  userService.forgotPassword(ForgotPasswordDto);
        return new ResponseEntity<>(forgotPassword, HttpStatus.OK);
    }

    @Operation(
            summary = "Reset Password",
            description = "Any User Can Access This End Point It Uses The Token To Set a New Password"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Updates Password"
    )
    @PostMapping("/resetPassword")
    public ResponseEntity<Response<?>> resetPassword(@RequestBody ResetPasswordDto resetPasswordDto){
        Response<?> resetPassword =  userService.resetPassword(resetPasswordDto);
        return new ResponseEntity<>(resetPassword, HttpStatus.OK);
    }

    @Operation(
            summary = "Update Email",
            description = "Any User Can Access This End Point It Updates The User Email"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Updates Email"
    )
    @PostMapping("/updateEmail")
    public ResponseEntity<Response<?>> updateEmail(@RequestBody ForgotPasswordDto forgotPasswordDto){
        Response<?> updateEmail =  userService.updateEmail(forgotPasswordDto);
        return new ResponseEntity<>(updateEmail, HttpStatus.OK);
    }

    @Operation(
            summary = "List Of Doctor",
            description = "This Shows All Doctors In Viva"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 List OfDoctors"
    )
    @PostMapping("/doctorLists")
    public ResponseEntity<Response<?>> doctorLists(@RequestBody IdentityCardDto identityCardDto){
        Response<?> doctorLists =  userService.listOfDoctors(identityCardDto);
        return new ResponseEntity<>(doctorLists, HttpStatus.OK);
    }

    @Operation(
            summary = "Appointment Confirmation",
            description = "The Admin Updates Pending Appointments To Confirmed And Assigns a Doctor"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201  Appointment Confirmation"
    )
    @PostMapping("/appointmentConfirmation")
    public ResponseEntity<Response<?>> appointmentConfirmation(@RequestBody AppointmentConfirmationDto appointmentConfirmationDto){
        Response<?> appointmentConfirmation =  userService.appointmentConfirmation(appointmentConfirmationDto);
        return new ResponseEntity<>(appointmentConfirmation, HttpStatus.OK);
    }

    @Operation(
            summary = "Updates a User To Admin",
            description = "This Updates a User To An Admin"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 Updated User as an Admin"
    )
    @GetMapping("/userToAdmin/{id}")
    public ResponseEntity<Response<?>> userToAdmin(@PathVariable Long id){
        Response<?> userToAdmin =  userService.UserToAdmin(id);
        return new ResponseEntity<>(userToAdmin, HttpStatus.OK);
    }

    @Operation(
            summary = "Confirmed Appointments",
            description = "This Brings Out The List Of Confirmed Appointments"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 list Of Confirmed Appointments"
    )
    @PostMapping("/viewListOfConfirmedAppointments")
    public ResponseEntity<Response<?>> confirmedAppointments(){
        Response<?> confirmedAppointments =  userService.ListOfConfirmedAppointments();
        return new ResponseEntity<>(confirmedAppointments, HttpStatus.OK);
    }

    @Operation(
            summary = "Pending Appointments",
            description = "This Brings Out The List Of Pending Appointments"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 list Of Pending Appointments"
    )
    @PostMapping("/viewListOfPendingAppointments")
    public ResponseEntity<Response<?>> pendingAppointments(@RequestBody IdentityCardDto identityCardDto){
        Response<?> pendingAppointments =  userService.ListOfPendingAppointments(identityCardDto);
        return new ResponseEntity<>(pendingAppointments, HttpStatus.OK);
    }

}
