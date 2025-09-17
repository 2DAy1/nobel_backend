package com.nobel.documentmanagement.controller;

import com.nobel.documentmanagement.exception.UserNotFoundException;
import com.nobel.documentmanagement.model.Department;
import com.nobel.documentmanagement.model.User;
import com.nobel.documentmanagement.repository.DepartmentRepository;
import com.nobel.documentmanagement.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        try {
            if (userRepository.existsByLogin(user.getLogin())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

            Optional<Department> department = departmentRepository.findById(user.getDepartment().getDepartmentCode());
            if (department.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            user.setDepartment(department.get());
            User savedUser = userRepository.save(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{login}")
    public ResponseEntity<User> getUserById(@PathVariable @NotBlank(message = "Логін користувача не може бути порожнім") String login) {
        User user = userRepository.findById(login)
                .orElseThrow(() -> UserNotFoundException.withLogin(login));
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{login}")
    public ResponseEntity<User> updateUser(
            @PathVariable String login,
            @RequestBody Map<String, Object> updates) {
        try {
            Optional<User> userOpt = userRepository.findById(login);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User user = userOpt.get();

            if (updates.containsKey("firstName")) {
                user.setFirstName((String) updates.get("firstName"));
            }
            if (updates.containsKey("lastName")) {
                user.setLastName((String) updates.get("lastName"));
            }
            if (updates.containsKey("secondName")) {
                user.setSecondName((String) updates.get("secondName"));
            }
            if (updates.containsKey("departmentCode")) {
                String departmentCode = (String) updates.get("departmentCode");
                Optional<Department> department = departmentRepository.findById(departmentCode);
                if (department.isPresent()) {
                    user.setDepartment(department.get());
                }
            }

            User updatedUser = userRepository.save(user);
            return ResponseEntity.ok(updatedUser);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{login}")
    public ResponseEntity<Void> deleteUser(@PathVariable String login) {
        try {
            if (userRepository.existsById(login)) {
                userRepository.deleteById(login);
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/department/{departmentCode}")
    public ResponseEntity<List<User>> getUsersByDepartment(@PathVariable String departmentCode) {
        try {
            List<User> users = userRepository.findByDepartmentDepartmentCode(departmentCode);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/firstname")
    public ResponseEntity<List<User>> searchUsersByFirstName(@RequestParam String name) {
        try {
            List<User> users = userRepository.findByFirstNameContainingIgnoreCase(name);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/lastname")
    public ResponseEntity<List<User>> searchUsersByLastName(@RequestParam String name) {
        try {
            List<User> users = userRepository.findByLastNameContainingIgnoreCase(name);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
