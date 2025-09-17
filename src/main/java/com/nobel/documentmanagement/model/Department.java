package com.nobel.documentmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Entity
@Table(name = "departments", schema = "be")
public class Department {

    @Id
    @NotBlank(message = "Код відділу не може бути порожнім")
    @Size(min = 2, max = 10, message = "Код відділу повинен бути від 2 до 10 символів")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Код відділу може містити тільки великі літери та цифри")
    @Column(name = "department_code", length = 10)
    private String departmentCode;

    @NotBlank(message = "Назва відділу не може бути порожньою")
    @Size(min = 3, max = 255, message = "Назва відділу повинна бути від 3 до 255 символів")
    @Column(name = "department_name", nullable = false, length = 255)
    private String departmentName;

    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<User> users;

    public Department() {
    }

    public Department(String departmentCode, String departmentName) {
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    @Override
    public String toString() {
        return "Department{" +
                "departmentCode='" + departmentCode + '\'' +
                ", departmentName='" + departmentName + '\'' +
                '}';
    }
}
