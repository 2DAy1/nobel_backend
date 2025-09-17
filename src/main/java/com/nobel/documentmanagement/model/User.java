package com.nobel.documentmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Entity
@Table(name = "users", schema = "be")
public class User {

    @Id
    @NotBlank(message = "Логін не може бути порожнім")
    @Size(min = 3, max = 100, message = "Логін повинен бути від 3 до 100 символів")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Логін може містити тільки літери, цифри, крапки, підкреслення та дефіси")
    @Column(name = "login", length = 100)
    private String login;

    @NotBlank(message = "Ім'я не може бути порожнім")
    @Size(min = 2, max = 100, message = "Ім'я повинно бути від 2 до 100 символів")
    @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-']+$", message = "Ім'я може містити тільки літери, пробіли, дефіси та апострофи")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @NotBlank(message = "Прізвище не може бути порожнім")
    @Size(min = 2, max = 100, message = "Прізвище повинно бути від 2 до 100 символів")
    @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-']+$", message = "Прізвище може містити тільки літери, пробіли, дефіси та апострофи")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Size(max = 100, message = "По батькові не може перевищувати 100 символів")
    @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-']*$", message = "По батькові може містити тільки літери, пробіли, дефіси та апострофи")
    @Column(name = "second_name", length = 100)
    private String secondName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_code", nullable = false)
    private Department department;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents;

    public User() {
    }

    public User(String login, String firstName, String lastName, String secondName, Department department) {
        this.login = login;
        this.firstName = firstName;
        this.lastName = lastName;
        this.secondName = secondName;
        this.department = department;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    public String getFullName() {
        StringBuilder fullName = new StringBuilder(firstName);
        if (secondName != null && !secondName.isEmpty()) {
            fullName.append(" ").append(secondName);
        }
        fullName.append(" ").append(lastName);
        return fullName.toString();
    }

    @Override
    public String toString() {
        return "User{" +
                "login='" + login + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", secondName='" + secondName + '\'' +
                ", department=" + (department != null ? department.getDepartmentCode() : null) +
                '}';
    }
}
