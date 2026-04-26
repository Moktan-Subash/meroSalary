package com.merosalary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployerRequest {

    private String name;
    private String panNumber;
    private String address;
    private Integer payday;
    private String bankAccount;
    private String phoneNumber;
    private String email;
    

}
