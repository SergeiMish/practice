package org.example.service.interfaces;

import org.example.model.Employee;
import org.example.projection.EmployeeProjection;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeService {

    Employee saveEmployee(Employee employee);
    Employee getEmployeeById(Long id);
    List<Employee> getAllEmployees();
    Employee updateEmployee(Long id, Employee employeeDetails);
    void deleteEmployee(Long id);

    List<EmployeeProjection> getAllEmployeeProjections();
    List<EmployeeProjection> getEmployeesByDepartmentId(Long departmentId);
    List<Employee> getEmployeesBySalaryGreaterThan(BigDecimal salary);
}
