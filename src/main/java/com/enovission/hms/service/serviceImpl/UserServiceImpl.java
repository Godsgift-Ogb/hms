package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.config.JwtTokenProvider;
import com.enovission.hms.dto.*;
import com.enovission.hms.entity.Appointment;
import com.enovission.hms.entity.PasswordResetToken;
import com.enovission.hms.entity.Role;
import com.enovission.hms.entity.User;
import com.enovission.hms.repo.AppointmentRepo;
import com.enovission.hms.repo.PasswordResetTokenRepo;
import com.enovission.hms.repo.UserRepo;
import com.enovission.hms.service.EmailService;
import com.enovission.hms.service.UserService;
import com.enovission.hms.utils.HospitalUtils;
import com.enovission.hms.utils.Response;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final  EmailService emailService;
    private final AppointmentRepo appointmentRepo;
    private final PasswordResetTokenRepo passwordResetTokenRepo;

    public UserServiceImpl(UserRepo userRepo, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, EmailService emailService, AppointmentRepo appointmentRepo, PasswordResetTokenRepo passwordResetTokenRepo) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.emailService = emailService;
        this.appointmentRepo = appointmentRepo;
        this.passwordResetTokenRepo = passwordResetTokenRepo;
    }

    @Override
    public Response<?> userRegistration(UserDTO userDTO) {
        Boolean userExist = userRepo.existsByEmail(userDTO.getEmail());
        if (userExist){
            return Response.builder()
                    .statusCode("404")
                    .statusMessage("User Already Exist")
                    .data(null)
                    .build();
        }
        if (userDTO.getPassword().length() < 8){
            return Response.builder()
                    .statusCode("404")
                    .statusMessage("Password Must Contain More Than 8 Characters")
                    .data(null)
                    .build();
        }
        if (!Pattern.compile("[A-Z]").matcher(userDTO.getPassword()).find()){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Password Must Contain at Least One Uppercase")
                    .data(null)
                    .build();
        }
        if (!Pattern.compile("[!@#$%^&*(),.?:{}|<>/\"]").matcher(userDTO.getPassword()).find()) {
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Password Must Contain at Least a Special Character")
                    .data(null)
                    .build();
        }
        User user = User.builder()
                .lastName(userDTO.getLastName())
                .firstName(userDTO.getFirstName())
                .otherName(userDTO.getOtherName())
                .email(userDTO.getEmail())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .gender(userDTO.getGender())
                .dateOfBirth(userDTO.getDateOfBirth())
                .address(userDTO.getAddress())
                .phoneNumber(userDTO.getPhoneNumber())
                .otherPhoneNumber(userDTO.getOtherPhoneNumber())
                .identityCardNumber(HospitalUtils.generateIdentityCardNumber())
                .role(Role.USER_PATIENT)
                .build();
        User saved = userRepo.save(user);
        EmailDTO emailDTO = EmailDTO.builder()
                .recipient(saved.getEmail())
                .messageBody("Congratulations! " + saved.getLastName() + " "+ saved.getFirstName() + " " + saved.getOtherName() + "\n" + "You have successfully created an account with Viva Hospital Ltd \n"+ "Your IdCardNumber is: "  + saved.getIdentityCardNumber())
                .subject("ACCOUNT CREATION")
                .build();
        emailService.sendEmailAlert(emailDTO);
        return Response.builder()
                .statusCode("200")
                .statusMessage("User Registered")
                .data(saved)
                .build();


    }
    @Override
    public Response<?> loginUser(LoginDTO loginDTO) {
        Authentication authentication = null;
        authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword())
        );
        //This finds the user trying to log in through the jwt token provider
        Optional<User> user = userRepo.findByEmail(jwtTokenProvider.getUsername(jwtTokenProvider.generateToken(authentication)));
        //this formats the time to what is required
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
        EmailDTO details = EmailDTO.builder()
                .subject("SUCCESSFUL LOGIN NOTIFICATION")
                .recipient(user.get().getEmail())
                .messageBody(" Dear " + user.get().getLastName()+ " " + user.get().getFirstName() + " " + user.get().getOtherName() + " \n"
                        +" You Have Successfully Logged Into Your VIVA HOSPITAL App On " + LocalDate.now().getMonth() + LocalDate.now().getDayOfMonth() +",\n" + " " +LocalDate.now().getYear() + " at " + LocalTime.now().format(formatter) +"\n \n \n"
                        +" If You Did Not Initiate This Log In, Please Change Your Password. \n \n \n"
                        + " Health Is Wealth Thank You.")
                .build();
        emailService.sendEmailAlert(details);
        return Response.builder()
                .statusCode("200")
                .statusMessage(jwtTokenProvider.generateToken((Authentication) authentication))
                .build();

    }
    @Override
    public Response<?> viewAppointments(IdentityCardDto identityCardDto) {
        //this gets the logged-in user email
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        // this finds the logged in patient through the role,email and identityCardNumber
        Optional<User> user = userRepo.findAnyUser(1L,loggedEmail, identityCardDto.getIdentityCardNumber());

        if (user.isPresent()) {
            List<Appointment> appointments = appointmentRepo.viewAllAppointment(user.get().getId());
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Appointments")
                    .data(appointments)
                    .build();
        }
        return Response.builder()
                .statusCode("404")
                .statusMessage("User Not Found")
                .data(null)
                .build();
    }

    @Override
    public Response<?> viewPatientProfile(IdentityCardDto identityCardDto) {
        //this finds the logged-in email
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        // this finds the logged in patient through the role,email and identityCardNumber
        Optional<User> user = userRepo.findAnyUser(1L,loggedEmail, identityCardDto.getIdentityCardNumber());
        if (user.isPresent()){
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Patient Profile")
                    .data(user.get())
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("Patient Not Found")
                .data(null)
                .build();
    }

    @Override
    public Response<?> viewDoctorProfile(IdentityCardDto identityCardDto) {
        //this finds the logged-in email
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        // this finds the logged in doctor through the role,email and identityCardNumber
        Optional<User> user = userRepo.findAnyUser(2L,loggedEmail, identityCardDto.getIdentityCardNumber());
        if (user.isPresent()){
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Doctor Profile")
                    .data(user.get())
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("Doctor Not Found")
                .data(null)
                .build();

    }

    @Override
    public Response<?> forgotPassword(ForgotPasswordDto forgotPasswordDto) {
        // Optional: Check that user exists using the email
        Optional<User> user = userRepo.findByEmail(forgotPasswordDto.getEmail());
        if (user.isEmpty()) {
            return Response.builder()
                    .statusCode("404")
                    .statusMessage("User Not Found")
                    .data(null)
                    .build();
        }

        //this generates a random uuid token
        String token = UUID.randomUUID().toString();

        //this is the time duration for the token expiration
        LocalDateTime expiry = LocalDateTime.now().plusHours(1);

        //creates a new passwordResetToken and saves to the database
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .email(forgotPasswordDto.getEmail())
                .expiration(expiry)
                .build();

        passwordResetTokenRepo.save(resetToken);

        //link to change your password sent to your email
        String resetLink = "http://localhost:7080/resetPassword?token=" + token;
        EmailDTO details = EmailDTO.builder()
                .subject("PASSWORD RESET")
                .recipient(user.get().getEmail())
                .messageBody("To reset your password, click the link below:\n" + resetLink)
                .build();
        emailService.sendEmailAlert(details);

        return Response.builder()
                .statusCode("200")
                .statusMessage("Reset Link Sent To Your Email Successfully")
                .build();

    }

    @Override
    public Response<?> resetPassword(ResetPasswordDto resetPasswordDto) {
        //this finds the passwordResetToken  from the database using the token
        Optional<PasswordResetToken> token = passwordResetTokenRepo.findByToken(resetPasswordDto.getToken());

        //this checks if the token is empty or if the token expiration is before the current date time
        if (token.isEmpty() || token.get().getExpiration().isBefore(LocalDateTime.now())){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Invalid or expired token")
                    .data(null)
                    .build();
        }

        // this gets the email using the passwordResetToken from the database
        String email = token.get().getEmail();

        Optional<User> user = userRepo.findByEmail(email);
        if (user.isEmpty()){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("User Not Found")
                    .data(null)
                    .build();
        }
        if (resetPasswordDto.getNewPassword().length() < 8){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Password Must Contain More Than 8 Characters")
                    .data(null)
                    .build();
        }
        if (!Pattern.compile("[A-Z]").matcher(resetPasswordDto.getNewPassword()).find()){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Password Must Contain at Least an Uppercase")
                    .data(null)
                    .build();
        }
        if (!Pattern.compile("[!@#$%^&*(),./|\"?<>]").matcher(resetPasswordDto.getNewPassword()).find()){
                return Response.builder()
                        .statusCode("400")
                        .statusMessage("Password Must Contain at Least a Special Character")
                        .data(null)
                        .build();
        }

        //from the email gotten, you get the user and set the password
        User userToUpdate = user.get();
        userToUpdate.setPassword(passwordEncoder.encode(resetPasswordDto.getNewPassword()));
        User saved = userRepo.save(userToUpdate);
        sendMails("PASSWORD UPDATE",saved.getEmail(),"Dear " + saved.getLastName() + " " + saved.getFirstName() + " " + saved.getOtherName() + " \n \n" +"Your Password Has Been Updated Successfully \n \n" + "If You Did Not Initiate This, Please Change Your Password.");
        return Response.builder()
                .statusCode("200")
                .statusMessage("Password Update Successfully")
                .data("Your Password Has Been Updated Successfully")
                .build();
    }

    @Override
    public Response<?> updateEmail(ForgotPasswordDto forgotPasswordDto) {
        //this gets the logged-in-email
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        //this finds the logged-in user
        Optional<User> user = userRepo.findByEmail(loggedEmail);

        // this gets the user and updates the user email
        if (user.isPresent()){
            User userToUpdate = user.get();
            userToUpdate.setEmail(forgotPasswordDto.getEmail());
            User saved = userRepo.save(userToUpdate);
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("User Email Updated Successfully")
                    .data(saved)
                    .build();
        }
        return Response.builder()
                .statusCode("200")
                .statusMessage("Logged In User Not Found")
                .data(null)
                .build();
    }

    @Override
    public Response<?> listOfDoctors(IdentityCardDto identityCardDto) {
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<User> user = userRepo.findAnyUser(0L,loggedEmail,identityCardDto.getIdentityCardNumber());
        if (user.isPresent()) {
            List<User> doctors = userRepo.doctorList(2L);
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("List Of Doctors")
                    .data(doctors)
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("Admin Not Found")
                .data(null)
                .build();
    }

    @Override
    public Response<?> appointmentConfirmation(AppointmentConfirmationDto appointmentConfirmationDto) {
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> admin = userRepo.findAnyUser(0L,loggedEmail,appointmentConfirmationDto.getAdminIdentityCardNumber());
        Optional<Appointment> appointment = appointmentRepo.findById(appointmentConfirmationDto.getAppointmentId());
        Optional<User> doctor = userRepo.getADoctor(2L,appointmentConfirmationDto.getDoctorIdentityCardNumber());

        if (appointment.get().getStatus().equals("Done")){
            return Response.builder()
                    .statusMessage("Appointment Already Confirmed")
                    .statusCode("400")
                    .data(null)
                    .build();
        }
        if (admin.isPresent() && doctor.isPresent()){
            Appointment appointmentToUpdate = appointment.get();
            appointmentToUpdate.setDoctor(doctor.get());
            appointmentToUpdate.setStatus("processing");
            Appointment saved = appointmentRepo.save(appointmentToUpdate);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");

            // Sends Email To The Patient
            sendMails("APPOINTMENT CONFIRMED",appointment.get().getPatient().getEmail(),"Dear "+appointment.get().getPatient().getLastName()+" "+appointment.get().getPatient().getFirstName()+" "+appointment.get().getPatient().getOtherName()
            +"\n" + "Your Appointment Has Been Confirmed For "+ appointment.get().getDescription() +"\n"
            +"Date Of Appointment: " + appointment.get().getStartDate().format(formatter) + " - " + appointment.get().getEndDate().format(formatter));

            // sends Email To The Doctor
            sendMails("APPOINTMENT CONFIRMATION",doctor.get().getEmail(),"Dear Doctor "+doctor.get().getLastName()+" "+ doctor.get().getFirstName()+" "+ doctor.get().getOtherName() + "\n"
            +"An Appointment Has been Booked \n \n "
            +"Patient Name: "+ appointment.get().getPatient().getLastName()+" "+appointment.get().getPatient().getFirstName()+" "+appointment.get().getPatient().getOtherName() + "\n \n"
            +"Date Of Appointment: " + appointment.get().getStartDate().format(formatter) + " - " + appointment.get().getEndDate().format(formatter));
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Appointment In Progress")
                    .data(saved)
                    .build();
        }
        return Response.builder()
                .statusCode("405")
                .statusMessage("Admin Or Doctor Could Not Be Found")
                .build();
    }

    @Override
    public Response<?> UserToAdmin(Long id) {
        Optional<User> user = userRepo.findById(id);
        if (user.isPresent()){
            User admin = user.get();
            admin.setRole(Role.USER_ADMIN);
            User saved = userRepo.save(admin);
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("User To Admin Successfully")
                    .data(saved)
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("User Not Found")
                .data(null)
                .build();
    }

    @Override
    public Response<?> ListOfConfirmedAppointments() {
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> admin = userRepo.findByEmail(loggedEmail);
        if (admin.isPresent()){
            List<Appointment> confirmedAppointments = appointmentRepo.viewAllAppointmentsStatus("processing");
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Confirmed Lists Of Appointments")
                    .data(confirmedAppointments)
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("Admin Not Found")
                .data(null)
                .build();

    }

    @Override
    public Response<?> ListOfPendingAppointments(IdentityCardDto identityCardDto) {
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> admin = userRepo.findAnyUser(0L,loggedEmail,identityCardDto.getIdentityCardNumber());
        if (admin.isPresent()){
            List<Appointment> pendingAppointments = appointmentRepo.viewAllAppointmentsStatus("pending");
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Pending Lists Of Appointments")
                    .data(pendingAppointments)
                    .build();
        }
        return Response.builder()
                .statusCode("400")
                .statusMessage("Admin Not Found")
                .data(null)
                .build();

    }

    private void sendMails(String subject , String recipient , String messageBody){
        EmailDTO details = EmailDTO.builder()
                .subject(subject)
                .recipient(recipient)
                .messageBody(messageBody)
                .build();
        emailService.sendEmailAlert(details);
    }
}
