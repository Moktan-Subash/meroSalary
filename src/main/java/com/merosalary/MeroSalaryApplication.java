package com.merosalary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;



@SpringBootApplication
public class MeroSalaryApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeroSalaryApplication.class, args);
    }

}
