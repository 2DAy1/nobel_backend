package com.nobel.documentmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Назва документа не може бути порожньою")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotNull(message = "Тип документа обов'язковий")
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @NotBlank(message = "Тіло документа не може бути порожнім")
    @Column(name = "body", columnDefinition = "TEXT", nullable = false)
    private String body;

    @NotNull(message = "Дата створення обов'язкова")
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "signed_date")
    private LocalDateTime signedDate;

    @NotBlank(message = "Користувач документа обов'язковий")
    @Column(name = "document_user", nullable = false, length = 100)
    private String documentUser;
    public Document() {
    }

    public Document(String title, DocumentType documentType, String body, String documentUser) {
        this.title = title;
        this.documentType = documentType;
        this.body = body;
        this.documentUser = documentUser;
        this.createdDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getSignedDate() {
        return signedDate;
    }

    public void setSignedDate(LocalDateTime signedDate) {
        this.signedDate = signedDate;
    }

    public String getDocumentUser() {
        return documentUser;
    }

    public void setDocumentUser(String documentUser) {
        this.documentUser = documentUser;
    }

    public boolean isSigned() {
        return signedDate != null;
    }

    public void sign() {
        this.signedDate = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Document{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", documentType=" + documentType +
                ", documentUser='" + documentUser + '\'' +
                ", createdDate=" + createdDate +
                ", signedDate=" + signedDate +
                ", isSigned=" + isSigned() +
                '}';
    }
}
