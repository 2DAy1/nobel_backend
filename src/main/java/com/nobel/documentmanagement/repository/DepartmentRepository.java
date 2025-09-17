package com.nobel.documentmanagement.repository;

import com.nobel.documentmanagement.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, String> {

    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.users u LEFT JOIN FETCH u.documents")
    List<Department> findAllWithUsersAndDocuments();

    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.users WHERE d.departmentCode = :departmentCode")
    Optional<Department> findByDepartmentCodeWithUsers(@Param("departmentCode") String departmentCode);

    List<Department> findByDepartmentNameContainingIgnoreCase(String departmentName);

    boolean existsByDepartmentCode(String departmentCode);
}
