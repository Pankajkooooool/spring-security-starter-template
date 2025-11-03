package com.bookmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrowings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"user", "book"})
@ToString(exclude = {"user", "book"})
public class Borrowing {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    @JsonIgnoreProperties({"borrowings", "password"})
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    @NotNull(message = "Book is required")
    @JsonIgnoreProperties({"borrowings", "author"})
    private Book book;
    
    @Column(nullable = false)
    private LocalDateTime borrowedAt;
    
    private LocalDateTime dueDate;
    
    private LocalDateTime returnedAt;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private BorrowingStatus status = BorrowingStatus.ACTIVE;
    
    // Custom constructor for common use case
    public Borrowing(User user, Book book) {
        this.user = user;
        this.book = book;
        this.borrowedAt = LocalDateTime.now();
        this.dueDate = LocalDateTime.now().plusDays(14); // 2 weeks default
        this.status = BorrowingStatus.ACTIVE;
    }
    
    public enum BorrowingStatus {
        ACTIVE, RETURNED, OVERDUE
    }
}