package com.enovission.hms.repo;

import com.enovission.hms.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DoctorRepo extends JpaRepository<Doctor,Long> {

    boolean existsByIdCardNumber(String idCardNumber);
}
