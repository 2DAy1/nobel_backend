package com.nobel.documentmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents", schema = "be")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Назва документа не може бути порожньою")
    @Size(min = 3, max = 255, message = "Назва документа повинна бути від 3 до 255 символів")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotNull(message = "Тип документа обов'язковий")
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @NotBlank(message = "Тіло документа не може бути порожнім")
    @Size(min = 10, max = 5000, message = "Тіло документа повинно бути від 10 до 5000 символів")
    @Column(name = "body", columnDefinition = "TEXT", nullable = false)
    private String body;

    @NotNull(message = "Дата створення обов'язкова")
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "signed_date")
    private LocalDateTime signedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_login", nullable = false)
    private User user;
    public Document() {
    }

    public Document(String title, DocumentType documentType, String body, User user) {
        this.title = title;
        this.documentType = documentType;
        this.body = body;
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
                ", user=" + (user != null ? user.getLogin() : null) +
                ", createdDate=" + createdDate +
                ", signedDate=" + signedDate +
                ", isSigned=" + isSigned() +
                '}';
    }
}
