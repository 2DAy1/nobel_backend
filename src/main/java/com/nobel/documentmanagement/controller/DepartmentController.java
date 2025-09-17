package com.nobel.documentmanagement.controller;

import com.nobel.documentmanagement.exception.DepartmentNotFoundException;
import com.nobel.documentmanagement.model.Department;
import com.nobel.documentmanagement.repository.DepartmentRepository;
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
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
public class DepartmentController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @PostMapping
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody Department department) {
        try {
            if (departmentRepository.existsByDepartmentCode(department.getDepartmentCode())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            Department savedDepartment = departmentRepository.save(department);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedDepartment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        try {
            List<Department> departments = departmentRepository.findAll();
            return ResponseEntity.ok(departments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{departmentCode}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable @NotBlank(message = "Код відділу не може бути порожнім") String departmentCode) {
        Department department = departmentRepository.findById(departmentCode)
                .orElseThrow(() -> DepartmentNotFoundException.withCode(departmentCode));
        return ResponseEntity.ok(department);
    }

    @PutMapping("/{departmentCode}")
    public ResponseEntity<Department> updateDepartment(
            @PathVariable String departmentCode,
            @RequestBody Map<String, Object> updates) {
        try {
            Optional<Department> departmentOpt = departmentRepository.findById(departmentCode);
            
            if (departmentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Department department = departmentOpt.get();

            if (updates.containsKey("departmentName")) {
                department.setDepartmentName((String) updates.get("departmentName"));
            }

            Department updatedDepartment = departmentRepository.save(department);
            return ResponseEntity.ok(updatedDepartment);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{departmentCode}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable String departmentCode) {
        try {
            if (departmentRepository.existsById(departmentCode)) {
                departmentRepository.deleteById(departmentCode);
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartments(@RequestParam String name) {
        try {
            List<Department> departments = departmentRepository.findByDepartmentNameContainingIgnoreCase(name);
            return ResponseEntity.ok(departments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
