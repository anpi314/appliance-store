package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRegistrationDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Employee;
import org.springframework.stereotype.Component;

@Component

public class EmployeeMapper {
    public EmployeeDTO toDTO(Employee employee) {
        if (employee == null) {
            return null;
        }
        return EmployeeDTO.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .build();
    }

    public Employee toEntity(EmployeeDTO dto) {
        if (dto == null) {
            return null;
        }
        Employee employee = new Employee();
        employee.setId(dto.getId());
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        return employee;
    }

    public Employee toEntity(EmployeeRegistrationDTO dto, String encodedPassword) {
        if (dto == null) {
            return null;
        }
        return new Employee(
                null,
                dto.getName(),
                dto.getEmail(),
                encodedPassword,
                dto.getDepartment()
        );
    }
}
