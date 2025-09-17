package com.nobel.documentmanagement.controller;

import com.nobel.documentmanagement.model.Department;
import com.nobel.documentmanagement.model.Document;
import com.nobel.documentmanagement.model.User;
import com.nobel.documentmanagement.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DepartmentReportController {

    @Autowired
    private DepartmentRepository departmentRepository;

    @GetMapping("/departments")
    public ResponseEntity<List<Map<String, Object>>> getDepartmentsWithUsersAndDocuments() {
        try {
            List<Department> departments = departmentRepository.findAllWithUsersAndDocuments();
            List<Map<String, Object>> result = new ArrayList<>();

            for (Department department : departments) {
                Map<String, Object> departmentData = new HashMap<>();
                departmentData.put("depName", department.getDepartmentName());
                
                List<Map<String, Object>> employees = new ArrayList<>();
                
                if (department.getUsers() != null) {
                    for (User user : department.getUsers()) {
                        Map<String, Object> employeeData = new HashMap<>();
                        employeeData.put("name", user.getFullName());
                        
                        List<Map<String, Object>> documents = new ArrayList<>();
                        if (user.getDocuments() != null) {
                            for (Document document : user.getDocuments()) {
                                Map<String, Object> documentData = new HashMap<>();
                                documentData.put("id", document.getId());
                                documentData.put("title", document.getTitle());
                                documentData.put("documentType", document.getDocumentType());
                                documentData.put("body", document.getBody());
                                documentData.put("createdDate", document.getCreatedDate());
                                documentData.put("signedDate", document.getSignedDate());
                                documentData.put("isSigned", document.isSigned());
                                documents.add(documentData);
                            }
                        }
                        
                        employeeData.put("documents", documents);
                        employees.add(employeeData);
                    }
                }
                
                departmentData.put("employees", employees);
                result.add(departmentData);
            }

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/departments/{departmentCode}")
    public ResponseEntity<Map<String, Object>> getDepartmentWithUsersAndDocuments(@PathVariable String departmentCode) {
        try {
            Department department = departmentRepository.findByDepartmentCodeWithUsers(departmentCode).orElse(null);
            
            if (department == null) {
                return ResponseEntity.notFound().build();
            }

            Map<String, Object> departmentData = new HashMap<>();
            departmentData.put("depName", department.getDepartmentName());
            
            List<Map<String, Object>> employees = new ArrayList<>();
            
            if (department.getUsers() != null) {
                for (User user : department.getUsers()) {
                    Map<String, Object> employeeData = new HashMap<>();
                    employeeData.put("name", user.getFullName());
                    employeeData.put("login", user.getLogin());
                    
                    List<Map<String, Object>> documents = new ArrayList<>();
                    if (user.getDocuments() != null) {
                        for (Document document : user.getDocuments()) {
                            Map<String, Object> documentData = new HashMap<>();
                            documentData.put("id", document.getId());
                            documentData.put("title", document.getTitle());
                            documentData.put("documentType", document.getDocumentType());
                            documentData.put("body", document.getBody());
                            documentData.put("createdDate", document.getCreatedDate());
                            documentData.put("signedDate", document.getSignedDate());
                            documentData.put("isSigned", document.isSigned());
                            documents.add(documentData);
                        }
                    }
                    
                    employeeData.put("documents", documents);
                    employees.add(employeeData);
                }
            }
            
            departmentData.put("employees", employees);

            return ResponseEntity.ok(departmentData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
