package com.merosalary.dto;


import com.merosalary.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String fullName;
    private String email;
    private Role role;
    //private String address;
    //private String photUrl;
    private String phoneNumber;
    private String password;

}
