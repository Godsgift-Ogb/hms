package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.dto.AppointmentDto;
import com.enovission.hms.entity.Appointment;
import com.enovission.hms.entity.Role;
import com.enovission.hms.entity.User;
import com.enovission.hms.repo.AppointmentRepo;
import com.enovission.hms.repo.UserRepo;
import com.enovission.hms.service.AppointmentService;
import com.enovission.hms.utils.Response;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public  class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepo appointmentRepo;
    private final UserRepo userRepo;

    public AppointmentServiceImpl(AppointmentRepo appointmentRepo, UserRepo userRepo) {
        this.appointmentRepo = appointmentRepo;
        this.userRepo = userRepo;
    }

    @Override
    public Response<?> bookAppointment(AppointmentDto appointmentDto) {
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<User> patients = userRepo.findAnyUser(1L,loggedEmail, appointmentDto.getPatientIdentityCardNumber());

        // This checks if the appointment  exist by startDate, endDate and status = pending or status = in progress
        boolean appointment = appointmentRepo.countMatchingAppointments(appointmentDto.getStartDate(),appointmentDto.getEndDate(),"pending","processing")>0;

        //this checks if the startDate and endDate is greater than two hours
        Duration duration = Duration.between(appointmentDto.getStartDate(), appointmentDto.getEndDate());
        if (duration.toHours() > 2) {
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Appointment duration must be at least 2 hours.")
                    .data(null)
                    .build();
        }
        if (appointmentDto.getStartDate().isBefore(LocalDateTime.now()) || appointmentDto.getEndDate().isBefore(LocalDateTime.now())){
            return Response.builder()
                    .statusCode("405")
                    .statusMessage("Appointment Date Cannot Be Booked It's a Previous Date ")
                    .data(null)
                    .build();
        }


        // This checks if the appointment exist or if the localDate is sunday or if the startDate and endDate range already exist
        if (appointment || appointmentDto.getStartDate().getDayOfWeek() == DayOfWeek.SUNDAY ) {
            return Response.builder()
                    .statusCode("403")
                    .statusMessage("Appointment Date Not Available")
                    .data(null)
                    .build();
        }
        if (appointmentRepo.existsOverlappingAppointment(appointmentDto.getStartDate(), appointmentDto.getEndDate()) >0){
            return Response.builder()
                    .statusCode("400")
                    .statusMessage("Appointment Time Has Been Taken Please Select a Different Time")
                    .build();
        }

        //This checks if it's the loggedIn user booking an appointment
        if (patients.isPresent()) {
            Appointment newAppointment = Appointment.builder()
                    .startDate(appointmentDto.getStartDate())
                    .endDate(appointmentDto.getEndDate())
                    .description(appointmentDto.getDescription())
                    .patient(patients.get())
                    .status("pending")
                    .build();
            Appointment saved = appointmentRepo.save(newAppointment);
            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Appointment Booked Please Wait For Approval")
                    .data(saved)
                    .build();
        }
        return Response.builder()
                .statusCode("403")
                .statusMessage("User Not Found")
                .data(null)
                .build();

    }
}
