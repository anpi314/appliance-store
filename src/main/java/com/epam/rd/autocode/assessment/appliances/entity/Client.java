package com.epam.rd.autocode.assessment.appliances.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "client")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Client extends User {


    @Size(max = 30, message = "Card  should be between 3 and 30 characters")
    private String card;

    public Client(@NotEmpty(message = "Name should not be empty") Long id, @NotBlank @Size(min = 3, max = 30, message = "Name should be between 3 and 30 characters") String name, @NotBlank(message = "Email should not be empty") @Email(message = "Email should be valid") String email, @NotEmpty(message = "Password should not be empty") @Size(min = 6, message = "Password should be between 6 and 30 characters") String password, String card) {
        super(id, name, email, password);
        this.card = card;
    }


}
