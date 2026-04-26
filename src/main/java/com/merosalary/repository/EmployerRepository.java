package com.merosalary.repository;

import com.merosalary.model.Employer;
import com.merosalary.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployerRepository extends JpaRepository<Employer, Long> {

    Optional<Employer>findByOwner(User owner);
    // Why findByOwner(User owner)? So when employer logs in, we can find their company by passing their User object.

}

