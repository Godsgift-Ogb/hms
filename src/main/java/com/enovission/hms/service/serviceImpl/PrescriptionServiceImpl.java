package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.dto.EmailDTO;
import com.enovission.hms.dto.PrescriptionDto;
import com.enovission.hms.entity.Appointment;
import com.enovission.hms.entity.Prescription;
import com.enovission.hms.entity.Role;
import com.enovission.hms.entity.User;
import com.enovission.hms.repo.AppointmentRepo;
import com.enovission.hms.repo.PrescriptionRepo;
import com.enovission.hms.repo.UserRepo;
import com.enovission.hms.service.EmailService;
import com.enovission.hms.service.PrescriptionService;
import com.enovission.hms.utils.Response;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepo prescriptionRepo;
    private final AppointmentRepo appointmentRepo;
    private final UserRepo userRepo;
    private final EmailService emailService;

    public PrescriptionServiceImpl(PrescriptionRepo prescriptionRepo, AppointmentRepo appointmentRepo, UserRepo userRepo, EmailService emailService) {
        this.prescriptionRepo = prescriptionRepo;
        this.appointmentRepo = appointmentRepo;
        this.userRepo = userRepo;
        this.emailService = emailService;
    }

    @Override
    public Response<?> givesPrescription(PrescriptionDto prescriptionDto) {
        //this gets the logged-in email
        String loggedEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        //the doctor finds the appointment using the appointment-id
        Optional<Appointment> appointment = appointmentRepo.findById(prescriptionDto.getAppointmentId());

        //this finds the logged in doctor
        Optional<User> doctor = userRepo.findAnyUser(2L,loggedEmail,prescriptionDto.getIdentityCardNumber());



        //if both are present prescription is created
        if (doctor.isPresent() && appointment.isPresent()){

            // this checks the database if the prescription id is null, then it books else otherwise
            Long prescriptionId = appointmentRepo.findByAppointmentId(prescriptionDto.getAppointmentId());
            if (prescriptionId != null){
                return Response.builder()
                        .statusCode("404")
                        .statusMessage("Prescription Already Exist")
                        .data(null)
                        .build();
            }
            Prescription prescription = Prescription.builder()
                    .medicationName(prescriptionDto.getMedicationName())
                    .dosage(prescriptionDto.getDosage())
                    .dosageForm(prescriptionDto.getDosageForm())
                    .reasonForPrescription(prescriptionDto.getReasonForPrescription())
                    .build();

            Prescription saved = prescriptionRepo.save(prescription);

            //this sets the appointment status to done
            Appointment alreadyExistAppointment = appointment.get();
            alreadyExistAppointment.setPrescription(saved);
            alreadyExistAppointment.setStatus("Done");
            Appointment savedalreadyExistAppointment = appointmentRepo.save(alreadyExistAppointment);

            // this sends an email to the patient
            sendMails("Appointment Update",appointment.get().getPatient().getEmail(),"Dear " + appointment.get().getPatient().getLastName()+" "+appointment.get().getPatient().getFirstName()+" "+appointment.get().getPatient().getOtherName() + "\n"
            +" Your Appointment Was Successful \n"
            +"This Is Your Prescription Details \n"
            +"MedicationName: " + saved.getMedicationName() + "\n"
            +"Dosage: " + saved.getDosage() + " DosageForm: " + saved.getDosageForm());

            return Response.builder()
                    .statusCode("200")
                    .statusMessage("Prescription Successfully")
                    .data(saved)
                    .build();
        }
        return Response.builder()
                .statusCode("403")
                .statusMessage("Doctor And Appointment Could Not Be Found Please Enter A Valid Doctor And Appointment")
                .build();

    }
    //this is a private method that sends an email
    private void sendMails(String subject , String recipient , String messageBody){
        EmailDTO details = EmailDTO.builder()
                .subject(subject)
                .recipient(recipient)
                .messageBody(messageBody)
                .build();
        emailService.sendEmailAlert(details);
    }
}
