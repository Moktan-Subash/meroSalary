package com.merosalary.model;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDateTime;

@Entity
@Table(name="employers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Employer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private String name;
    @Column(nullable = false,unique = true)
    private String panNumber;
    @Column(nullable = false)
    private String address;
    @Column(nullable = false)
    private Integer payday;

    private String bankAccount;
    private String phoneNumber;
    private String email;

    @OneToOne
    @JoinColumn(name="owner_id",nullable = false,unique = true)
    private User owner;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
