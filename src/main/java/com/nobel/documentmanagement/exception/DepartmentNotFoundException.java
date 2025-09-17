package com.nobel.documentmanagement.exception;

public class DepartmentNotFoundException extends RuntimeException {
    
    public DepartmentNotFoundException(String message) {
        super(message);
    }
    
    public DepartmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static DepartmentNotFoundException withCode(String departmentCode) {
        return new DepartmentNotFoundException("Department with code " + departmentCode + " not found");
    }
}
