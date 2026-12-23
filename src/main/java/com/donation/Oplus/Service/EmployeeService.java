package com.donation.Oplus.Service;

import com.donation.Oplus.Model.Dtos.EmployeeDtos;

import java.util.List;

public interface EmployeeService {
    EmployeeDtos.EmployeeResponse createEmployee(EmployeeDtos.CreateEmployeeRequest request);
    EmployeeDtos.EmployeeResponse updateEmployee(EmployeeDtos.UpdateEmployeeRequest request, String employeeId);
    List<EmployeeDtos.EmployeeResponse> getAllEmployees();
}

