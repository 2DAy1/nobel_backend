package com.nobel.documentmanagement.controller;

import com.nobel.documentmanagement.model.Document;
import com.nobel.documentmanagement.model.DocumentType;
import com.nobel.documentmanagement.model.User;
import com.nobel.documentmanagement.repository.DocumentRepository;
import com.nobel.documentmanagement.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
            @PathVariable Long id, 
            @RequestBody Map<String, Object> updates) {
        try {
            Optional<Document> documentOpt = documentRepository.findById(id);
            
            if (documentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Document document = documentOpt.get();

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
                Optional<User> user = userRepository.findById(userLogin);
                if (user.isPresent()) {
                    document.setUser(user.get());
                }
            }
            if (updates.containsKey("sign")) {
                Boolean shouldSign = (Boolean) updates.get("sign");
                if (shouldSign && !document.isSigned()) {
                    document.sign();
                }
            }

            Document updatedDocument = documentRepository.save(document);
            return ResponseEntity.ok(updatedDocument);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        try {
            if (documentRepository.existsById(id)) {
                documentRepository.deleteById(id);
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<Document>> getDocumentsByUser(@PathVariable String username) {
        try {
            List<Document> documents = documentRepository.findByUserLogin(username);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{username}/signed/{signed}")
    public ResponseEntity<List<Document>> getDocumentsByUserAndSignedStatus(
            @PathVariable String username, 
            @PathVariable Boolean signed) {
        try {
            List<Document> documents;
            if (signed) {
                documents = documentRepository.findSignedDocumentsByUser(username);
            } else {
                documents = documentRepository.findUnsignedDocumentsByUser(username);
            }
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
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
    public ResponseEntity<Document> getDocumentById(@PathVariable Long id) {
        try {
            Optional<Document> document = documentRepository.findById(id);
            return document.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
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
