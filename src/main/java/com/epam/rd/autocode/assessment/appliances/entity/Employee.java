package com.epam.rd.autocode.assessment.appliances.entity;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Employee extends User{
    @NotBlank(message = "Department should not be empty")
    @Size(max = 40, message = "Department  should be between 3 and 40 characters")
    private String department;

    public Employee(@NotEmpty(message = "Name should not be empty") Long id, @NotBlank @Size(min = 3, max = 30, message = "Name should be between 3 and 30 characters") String name, @NotBlank(message = "Email should not be empty") @Email(message = "Email should be valid") String email, @NotEmpty(message = "Password should not be empty") @Size(min = 6, message = "Password should be between 6 and 30 characters") String password, String department) {
        super(id, name, email, password);
        this.department = department;
    }


}
