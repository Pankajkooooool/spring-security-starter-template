package com.bookmanagement.controller;

import com.bookmanagement.dto.ApiResponse;
import com.bookmanagement.entity.Author;
import com.bookmanagement.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/authors")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Author>>> getAllAuthors() {
        List<Author> authors = authorService.getAllAuthors();
        ApiResponse<List<Author>> response = ApiResponse.success("Authors retrieved successfully", authors);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Author>> getAuthorById(@PathVariable Long id) {
        Optional<Author> author = authorService.getAuthorById(id);
        if (author.isPresent()) {
            ApiResponse<Author> response = ApiResponse.success("Author found", author.get());
            return ResponseEntity.ok(response);
        } else {
            ApiResponse<Author> response = ApiResponse.error("Author not found with id: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Author>>> searchAuthors(@RequestParam String name) {
        List<Author> authors = authorService.searchAuthorsByName(name);
        ApiResponse<List<Author>> response = ApiResponse.success("Search completed successfully", authors);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Author>> createAuthor(@Valid @RequestBody Author author) {
        Author createdAuthor = authorService.createAuthor(author);
        ApiResponse<Author> response = ApiResponse.success("Author created successfully", createdAuthor);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Author>> updateAuthor(@PathVariable Long id, @Valid @RequestBody Author author) {
        Author updatedAuthor = authorService.updateAuthor(id, author);
        ApiResponse<Author> response = ApiResponse.success("Author updated successfully", updatedAuthor);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        ApiResponse<String> response = ApiResponse.success("Author deleted successfully", "Author with id " + id + " has been deleted");
        return ResponseEntity.ok(response);
    }
}