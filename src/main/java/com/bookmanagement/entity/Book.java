package com.bookmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"author", "borrowings"})
@ToString(exclude = {"author", "borrowings"})
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;
    
    @NotBlank(message = "ISBN is required")
    @Column(unique = true)
    private String isbn;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @Positive(message = "Total copies must be positive")
    @Builder.Default
    private Integer totalCopies = 1;
    
    @Positive(message = "Available copies must be positive or zero")
    @Builder.Default
    private Integer availableCopies = 1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @NotNull(message = "Author is required")
    @JsonIgnoreProperties("books")
    private Author author;
    
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"book", "user"})
    private Set<Borrowing> borrowings;
    
    // Custom constructor for common use case
    public Book(String title, String isbn, String description, Integer totalCopies, Author author) {
        this.title = title;
        this.isbn = isbn;
        this.description = description;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.author = author;
    }
}