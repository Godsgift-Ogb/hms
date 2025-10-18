package com.enovission.hms.repo;

import com.enovission.hms.entity.Appointment;
import com.enovission.hms.entity.Prescription;
import com.enovission.hms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface AppointmentRepo extends JpaRepository<Appointment,Long> {
      // this native query helps to check if an appointment exists
    @Query(value = "SELECT COUNT(*) FROM appointments " +
            "WHERE start_date = :startDate " +
            "AND end_date = :endDate " +
            "AND (status = :status OR status = :altStatus)",
            nativeQuery = true)
    long countMatchingAppointments(@Param("startDate") LocalDateTime startDate,
                                                 @Param("endDate") LocalDateTime endDate,
                                                 @Param("status") String status,
                                                 @Param("altStatus") String altStatus);

    //checks if the time range already exists
    @Query(value = "SELECT COUNT(*)  FROM appointments " +
            "WHERE start_date < :endDate AND end_date > :startDate",
            nativeQuery = true)
    Long existsOverlappingAppointment(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    // This Gives All The List Of Appointments Of a User
    @Query(value = "SELECT * fROM appointments WHERE patient_id =:id",nativeQuery = true)
    List<Appointment> viewAllAppointment(@Param("id") Long id);

    //this gives the lists of confirmed appointments
    @Query(value = "SELECT * fROM appointments WHERE status =:status",nativeQuery = true)
    List<Appointment> viewAllAppointmentsStatus(@Param("status") String status);

    @Query(value = "SELECT prescription_id FROM appointments WHERE id =:appointmentId",nativeQuery = true)
    Long findByAppointmentId(@Param("appointmentId") Long id);
}
