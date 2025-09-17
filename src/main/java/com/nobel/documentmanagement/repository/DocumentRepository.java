package com.nobel.documentmanagement.repository;

import com.nobel.documentmanagement.model.Document;
import com.nobel.documentmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByUser(User user);

    List<Document> findByUserLogin(String userLogin);

    @Query("SELECT d FROM Document d WHERE d.user.login = :userLogin AND d.signedDate IS NOT NULL")
    List<Document> findSignedDocumentsByUser(@Param("userLogin") String userLogin);

    @Query("SELECT d FROM Document d WHERE d.user.login = :userLogin AND d.signedDate IS NULL")
    List<Document> findUnsignedDocumentsByUser(@Param("userLogin") String userLogin);

    @Query("SELECT d FROM Document d WHERE d.createdDate BETWEEN :startDate AND :endDate ORDER BY d.createdDate DESC")
    List<Document> findDocumentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    List<Document> findByDocumentType(String documentType);

    List<Document> findByTitleContainingIgnoreCase(String title);

    long countByUserLogin(String userLogin);

    @Query("SELECT COUNT(d) FROM Document d WHERE d.user.login = :userLogin AND d.signedDate IS NOT NULL")
    long countSignedDocumentsByUser(@Param("userLogin") String userLogin);

    @Query("SELECT d FROM Document d LEFT JOIN FETCH d.user u LEFT JOIN FETCH u.department ORDER BY u.lastName, u.firstName, d.createdDate DESC")
    List<Document> findAllWithUsersAndDepartments();
}
