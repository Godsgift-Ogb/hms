package com.enovission.hms.service;

import com.enovission.hms.dto.*;
import com.enovission.hms.utils.Response;

public interface UserService {
    Response<?> userRegistration(UserDTO userDTO);
    Response<?> loginUser(LoginDTO loginDTO);
    Response<?> viewAppointments(IdentityCardDto identityCardDto);
    Response<?> viewPatientProfile(IdentityCardDto identityCardDto);
    Response<?> viewDoctorProfile(IdentityCardDto identityCardDto);
    Response<?> forgotPassword(ForgotPasswordDto ForgotPasswordDto);
    Response<?> resetPassword(ResetPasswordDto resetPasswordDto);
    Response<?> updateEmail(ForgotPasswordDto forgotPasswordDto);
    Response<?> listOfDoctors(IdentityCardDto identityCardDto);
    Response<?> appointmentConfirmation(AppointmentConfirmationDto appointmentConfirmationDto);
    Response<?>UserToAdmin(Long id);
    Response<?>ListOfConfirmedAppointments();
    Response<?>ListOfPendingAppointments(IdentityCardDto identityCardDto);
}
