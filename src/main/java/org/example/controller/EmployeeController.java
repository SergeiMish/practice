package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.model.Employee;
import org.example.projection.EmployeeProjection;
import org.example.service.interfaces.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/projections")
    public List<EmployeeProjection> getAllProjections() {
        return employeeService.getAllEmployeeProjections();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @PostMapping
    public Employee createEmployee(@RequestBody Employee employee) {
        return employeeService.saveEmployee(employee);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id,
                                                   @RequestBody Employee employeeDetails) {
        Employee updated = employeeService.updateEmployee(id, employeeDetails);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/salary")
    public List<Employee> getEmployeesBySalaryGreaterThan(@RequestParam BigDecimal min) {
        return employeeService.getEmployeesBySalaryGreaterThan(min);
    }

    @GetMapping("/department/{deptId}")
    public List<EmployeeProjection> getEmployeesByDepartmentId(@PathVariable Long deptId) {
        return employeeService.getEmployeesByDepartmentId(deptId);
    }
}

