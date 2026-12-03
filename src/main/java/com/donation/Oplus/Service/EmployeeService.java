package com.donation.Oplus.Service;

import com.donation.Oplus.Model.Dtos.EmployeeDtos;
import org.apache.coyote.BadRequestException;

public interface EmployeeService {
    EmployeeDtos.EmployeeResponse createEmployee(EmployeeDtos.CreateEmployeeRequest request) throws BadRequestException;
    EmployeeDtos.EmployeeResponse updateEmployee(EmployeeDtos.UpdateEmployeeRequest request, String employeeId) ;
}

