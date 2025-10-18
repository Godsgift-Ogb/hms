package com.enovission.hms.dto;

import com.enovission.hms.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {
    private String lastName;
    private String firstName;
    private String otherName;
    private String email;
    private String password;
    private String Gender;
    private String dateOfBirth;
    private String address;
    private String phoneNumber;
    private String otherPhoneNumber;
    private String identityCardNumber;
}
