package com.merosalary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployerResponse {
    private Long id;
    private String name;
    private String address;
    private String panNumber;
    private String bankAccount;
    private Integer payday;
    private String email;
    private String ownerEmail;
    private String ownerFullName;
    private String phoneNumber;


}
