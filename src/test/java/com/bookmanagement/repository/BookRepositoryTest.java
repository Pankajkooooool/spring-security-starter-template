package com.bookmanagement.repository;

import com.bookmanagement.entity.Author;
import com.bookmanagement.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookRepository bookRepository;

    private Author author;
    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        // Create and persist author using builder
        author = Author.builder()
                .name("John Doe")
                .biography("Famous author")
                .build();
        author = entityManager.persistAndFlush(author);

        // Create and persist books using builder
        book1 = Book.builder()
                .title("Java Programming")
                .isbn("123456789")
                .description("Learn Java")
                .totalCopies(5)
                .availableCopies(3)
                .author(author)
                .build();
        book1 = entityManager.persistAndFlush(book1);

        book2 = Book.builder()
                .title("Spring Boot Guide")
                .isbn("987654321")
                .description("Learn Spring Boot")
                .totalCopies(3)
                .availableCopies(0)
                .author(author)
                .build();
        book2 = entityManager.persistAndFlush(book2);
    }

    @Test
    void findByIsbn_WhenBookExists_ShouldReturnBook() {
        // When
        Optional<Book> result = bookRepository.findByIsbn("123456789");

        // Then
        assertTrue(result.isPresent());
        assertEquals("Java Programming", result.get().getTitle());
    }

    @Test
    void findByIsbn_WhenBookDoesNotExist_ShouldReturnEmpty() {
        // When
        Optional<Book> result = bookRepository.findByIsbn("nonexistent");

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void findByTitleContainingIgnoreCase_ShouldReturnMatchingBooks() {
        // When
        List<Book> result = bookRepository.findByTitleContainingIgnoreCase("java");

        // Then
        assertEquals(1, result.size());
        assertEquals("Java Programming", result.get(0).getTitle());
    }

    @Test
    void findByAuthorId_ShouldReturnBooksFromAuthor() {
        // When
        List<Book> result = bookRepository.findByAuthorId(author.getId());

        // Then
        assertEquals(2, result.size());
    }

    @Test
    void findByAvailableCopiesGreaterThan_ShouldReturnAvailableBooks() {
        // When
        List<Book> result = bookRepository.findByAvailableCopiesGreaterThan(0);

        // Then
        assertEquals(1, result.size());
        assertEquals("Java Programming", result.get(0).getTitle());
    }

    @Test
    void searchByTitleOrAuthor_ShouldReturnMatchingBooks() {
        // When
        List<Book> result = bookRepository.searchByTitleOrAuthor("John");

        // Then
        assertEquals(2, result.size()); // Both books by John Doe
    }

    @Test
    void existsByIsbn_WhenBookExists_ShouldReturnTrue() {
        // When
        boolean result = bookRepository.existsByIsbn("123456789");

        // Then
        assertTrue(result);
    }

    @Test
    void existsByIsbn_WhenBookDoesNotExist_ShouldReturnFalse() {
        // When
        boolean result = bookRepository.existsByIsbn("nonexistent");

        // Then
        assertFalse(result);
    }

    @Test
    void findByTitleContainingIgnoreCase_WhenNoMatch_ShouldReturnEmptyList() {
        // When
        List<Book> result = bookRepository.findByTitleContainingIgnoreCase("nonexistent");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void searchByTitleOrAuthor_WhenSearchingByTitle_ShouldReturnMatchingBooks() {
        // When
        List<Book> result = bookRepository.searchByTitleOrAuthor("Spring");

        // Then
        assertEquals(1, result.size());
        assertEquals("Spring Boot Guide", result.get(0).getTitle());
    }
}