package com.nobel.documentmanagement.repository;

import com.nobel.documentmanagement.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByDocumentUser(String documentUser);

    @Query("SELECT d FROM Document d WHERE d.documentUser = :documentUser AND d.signedDate IS NOT NULL")
    List<Document> findSignedDocumentsByUser(@Param("documentUser") String documentUser);

    @Query("SELECT d FROM Document d WHERE d.documentUser = :documentUser AND d.signedDate IS NULL")
    List<Document> findUnsignedDocumentsByUser(@Param("documentUser") String documentUser);

    @Query("SELECT d FROM Document d WHERE d.createdDate BETWEEN :startDate AND :endDate ORDER BY d.createdDate DESC")
    List<Document> findDocumentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    List<Document> findByDocumentType(String documentType);

    List<Document> findByTitleContainingIgnoreCase(String title);

    long countByDocumentUser(String documentUser);

    @Query("SELECT COUNT(d) FROM Document d WHERE d.documentUser = :documentUser AND d.signedDate IS NOT NULL")
    long countSignedDocumentsByUser(@Param("documentUser") String documentUser);
}
