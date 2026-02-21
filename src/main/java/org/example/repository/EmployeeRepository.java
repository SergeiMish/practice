package org.example.repository;

import org.example.model.Employee;
import org.example.projection.EmployeeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query("SELECT e.firstName AS firstName, e.lastName AS lastName, " +
            "e.position AS position, d.name AS departmentName " +
            "FROM Employee e JOIN e.department d")
    List<EmployeeProjection> findAllBy();

    List<Employee> findBySalaryGreaterThan(BigDecimal salary);

    @Query("SELECT e.firstName AS firstName, e.lastName AS lastName, " +
            "e.position AS position, d.name AS departmentName " +
            "FROM Employee e JOIN e.department d " +
            "WHERE d.id = :departmentId")
    List<EmployeeProjection> findByDepartmentId(@Param("departmentId") Long departmentId);
}
