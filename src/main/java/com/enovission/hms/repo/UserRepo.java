package com.enovission.hms.repo;

import com.enovission.hms.entity.Role;
import com.enovission.hms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    //this finds any loggedIn user, either a doctor,patient and admin, in other to perform specific tasks
    @Query(value = "SELECT * FROM users WHERE role =:role AND email =:email AND identity_card_number =:identityCardNumber " , nativeQuery = true)
    Optional<User> findAnyUser(@Param("role")Long role,@Param("email")String email,@Param("identityCardNumber")String identityCardNumber);

    //this finds a list doctors
    @Query(value = "SELECT * FROM users WHERE role =:role" , nativeQuery = true)
    List<User> doctorList(@Param("role")Long role);

    // this finds a doctor
    @Query(value = "SELECT * FROM users WHERE role =:role AND identity_card_number =:identityCardNumber" , nativeQuery = true)
    Optional<User> getADoctor(@Param("role")Long role , @Param("identityCardNumber")String identityCardNumber);

}
