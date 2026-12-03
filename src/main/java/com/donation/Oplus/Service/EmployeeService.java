package com.donation.Oplus.Service;

import com.donation.Oplus.Model.Dtos.EmployeeDtos;
import org.apache.coyote.BadRequestException;

public interface EmployeeService {
    EmployeeDtos.EmployeeResponse createHospitalEmployee(EmployeeDtos.CreateEmployeeRequest request) throws BadRequestException;

}

