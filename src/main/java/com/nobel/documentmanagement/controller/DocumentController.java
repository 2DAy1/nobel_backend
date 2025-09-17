package com.nobel.documentmanagement.controller;

import com.nobel.documentmanagement.exception.DocumentNotFoundException;
import com.nobel.documentmanagement.model.Document;
import com.nobel.documentmanagement.model.DocumentType;
import com.nobel.documentmanagement.model.User;
import com.nobel.documentmanagement.repository.DocumentRepository;
import com.nobel.documentmanagement.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<Document> createDocument(@Valid @RequestBody Document document) {
        try {
            document.setCreatedDate(LocalDateTime.now());
            Document savedDocument = documentRepository.save(document);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedDocument);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Document> updateDocument(
            @PathVariable @Positive(message = "ID документа повинен бути позитивним числом") Long id, 
            @RequestBody @Valid Map<String, Object> updates) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> DocumentNotFoundException.withId(id));

            if (updates.containsKey("title")) {
                document.setTitle((String) updates.get("title"));
            }
            if (updates.containsKey("documentType")) {
                document.setDocumentType(DocumentType.valueOf((String) updates.get("documentType")));
            }
            if (updates.containsKey("body")) {
                document.setBody((String) updates.get("body"));
            }
        if (updates.containsKey("userLogin")) {
            String userLogin = (String) updates.get("userLogin");
            User user = userRepository.findById(userLogin)
                    .orElseThrow(() -> new RuntimeException("User with login " + userLogin + " not found"));
            document.setUser(user);
        }
        if (updates.containsKey("sign")) {
            Boolean shouldSign = (Boolean) updates.get("sign");
            if (shouldSign && !document.isSigned()) {
                document.sign();
            }
        }

        Document updatedDocument = documentRepository.save(document);
        return ResponseEntity.ok(updatedDocument);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable @Positive(message = "ID документа повинен бути позитивним числом") Long id) {
        if (!documentRepository.existsById(id)) {
            throw DocumentNotFoundException.withId(id);
        }
        documentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<Document>> getDocumentsByUser(@PathVariable @NotBlank(message = "Логін користувача не може бути порожнім") String username) {
        List<Document> documents = documentRepository.findByUserLogin(username);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/user/{username}/signed/{signed}")
    public ResponseEntity<List<Document>> getDocumentsByUserAndSignedStatus(
            @PathVariable @NotBlank(message = "Логін користувача не може бути порожнім") String username, 
            @PathVariable @NotNull(message = "Статус підпису обов'язковий") Boolean signed) {
        List<Document> documents;
        if (signed) {
            documents = documentRepository.findSignedDocumentsByUser(username);
        } else {
            documents = documentRepository.findUnsignedDocumentsByUser(username);
        }
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Document>> getDocumentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            List<Document> documents = documentRepository.findDocumentsByDateRange(startDate, endDate);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable @Positive(message = "ID документа повинен бути позитивним числом") Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> DocumentNotFoundException.withId(id));
        return ResponseEntity.ok(document);
    }

    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        try {
            List<Document> documents = documentRepository.findAll();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/types")
    public ResponseEntity<DocumentType[]> getDocumentTypes() {
        return ResponseEntity.ok(DocumentType.values());
    }
}
