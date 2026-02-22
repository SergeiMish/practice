package org.example.service.interfaces;

import org.example.model.Department;
import org.example.projection.EmployeeProjection;

import java.util.List;

public interface DepartmentService {

    Department saveDepartment(Department department);
    Department getDepartmentById(Long id);
    List<Department> getAllDepartments();
    Department updateDepartment(Long id, Department departmentDetails);
    void deleteDepartment(Long id);

    List<EmployeeProjection> getEmployeesByDepartment(Long departmentId);
}
