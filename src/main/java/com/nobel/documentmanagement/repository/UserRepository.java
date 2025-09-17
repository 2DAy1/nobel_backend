package com.nobel.documentmanagement.repository;

import com.nobel.documentmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.documents WHERE u.login = :login")
    Optional<User> findByLoginWithDocuments(@Param("login") String login);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.documents WHERE u.department.departmentCode = :departmentCode")
    List<User> findByDepartmentCodeWithDocuments(@Param("departmentCode") String departmentCode);

    List<User> findByDepartmentDepartmentCode(String departmentCode);

    List<User> findByFirstNameContainingIgnoreCase(String firstName);

    List<User> findByLastNameContainingIgnoreCase(String lastName);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.documents d ORDER BY u.lastName, u.firstName")
    List<User> findAllWithDocuments();

    boolean existsByLogin(String login);
}
