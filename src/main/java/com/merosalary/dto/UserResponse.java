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
public class UserResponse {
    private String fullName;
    private  Long id;
    private String email;
    private String phoneNumber;
    private Role role;
    private String address;
    private String photoUrl;
    private boolean isActive;

}
