package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.dto.DoctorDTO;
import com.enovission.hms.dto.UserDTO;
import com.enovission.hms.entity.Doctor;
import com.enovission.hms.entity.Role;
import com.enovission.hms.entity.User;
import com.enovission.hms.repo.DoctorRepo;
import com.enovission.hms.repo.UserRepo;
import com.enovission.hms.service.DoctorService;
import com.enovission.hms.service.UserService;
import com.enovission.hms.utils.HospitalUtils;
import com.enovission.hms.utils.Response;
import jdk.jshell.execution.Util;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepo doctorRepo;
    private final UserRepo userRepo;
    private final UserServiceImpl userServiceImpl;

    public DoctorServiceImpl(DoctorRepo doctorRepo, UserRepo userRepo, UserServiceImpl userServiceImpl) {
        this.doctorRepo = doctorRepo;
        this.userRepo = userRepo;
        this.userServiceImpl = userServiceImpl;
    }

    @Override
    public Response doctorRegistration(DoctorDTO doctorDTO) {
       Optional<User> userDoctor =  userRepo.findById(doctorDTO.getUserId());
        if (doctorRepo.existsByIdCardNumber(doctorDTO.getIdCardNumber())) {
            return Response.builder()
                    .statusCode("404")
                    .statusMessage("ID ALREADY EXISTS")
                    .build();
        }
        Doctor doctor = Doctor.builder()
                .idCardNumber(HospitalUtils.generateIdentityCardNumber())
                .university(doctorDTO.getUniversity())
                .graduationYear(doctorDTO.getGraduationYear())
                .certificates(doctorDTO.getCertificates())
                .specialisation(doctorDTO.getSpecialisation())
                .experience(doctorDTO.getExperience())
                .doctor(userDoctor.get())
                .build();
        Doctor doctorSaved = doctorRepo.save(doctor);
        User userToUpdate = userDoctor.get();
        userToUpdate.setRole(Role.USER_DOCTOR);
        userRepo.save(userToUpdate);
        return Response.builder()
                .statusCode("200")
                .statusMessage("DOCTOR CREATED")
                .data(doctorSaved)
                .build();

    }

}
