package com.bookmanagement.service;

import com.bookmanagement.entity.Author;
import com.bookmanagement.entity.Book;
import com.bookmanagement.repository.AuthorRepository;
import com.bookmanagement.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private Author author;

    @BeforeEach
    void setUp() {
        author = Author.builder()
                .id(1L)
                .name("John Doe")
                .biography("Famous author")
                .build();
        
        book = Book.builder()
                .id(1L)
                .title("Test Book")
                .isbn("123456789")
                .description("Test Description")
                .totalCopies(5)
                .availableCopies(5)
                .author(author)
                .build();
    }

    @Test
    void getAllBooks_ShouldReturnAllBooks() {
        // Given
        List<Book> books = Arrays.asList(book, new Book("Another Book", "987654321", "Another Description", 3, author));
        when(bookRepository.findAll()).thenReturn(books);

        // When
        List<Book> result = bookService.getAllBooks();

        // Then
        assertEquals(2, result.size());
        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_WhenBookExists_ShouldReturnBook() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // When
        Optional<Book> result = bookService.getBookById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Test Book", result.get().getTitle());
        verify(bookRepository).findById(1L);
    }

    @Test
    void createBook_WhenValidBook_ShouldSaveAndReturnBook() {
        // Given
        when(bookRepository.existsByIsbn("123456789")).thenReturn(false);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        // When
        Book result = bookService.createBook(book);

        // Then
        assertNotNull(result);
        assertEquals("Test Book", result.getTitle());
        assertEquals(5, result.getAvailableCopies());
        verify(bookRepository).existsByIsbn("123456789");
        verify(authorRepository).findById(1L);
        verify(bookRepository).save(book);
    }

    @Test
    void createBook_WhenISBNExists_ShouldThrowException() {
        // Given
        when(bookRepository.existsByIsbn("123456789")).thenReturn(true);

        // When & Then
        assertThrows(RuntimeException.class, () -> bookService.createBook(book));
        verify(bookRepository).existsByIsbn("123456789");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void createBook_WhenAuthorNotFound_ShouldThrowException() {
        // Given
        when(bookRepository.existsByIsbn("123456789")).thenReturn(false);
        when(authorRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> bookService.createBook(book));
        verify(authorRepository).findById(1L);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_WhenBookExists_ShouldUpdateAndReturnBook() {
        // Given
        Book updatedBook = new Book("Updated Book", "123456789", "Updated Description", 10, author);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.existsByIsbn("123456789")).thenReturn(false);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        // When
        Book result = bookService.updateBook(1L, updatedBook);

        // Then
        assertNotNull(result);
        assertEquals("Updated Book", book.getTitle());
        assertEquals("Updated Description", book.getDescription());
        verify(bookRepository).findById(1L);
        verify(authorRepository).findById(1L);
        verify(bookRepository).save(book);
    }

    @Test
    void deleteBook_WhenBookExists_ShouldDeleteBook() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // When
        bookService.deleteBook(1L);

        // Then
        verify(bookRepository).findById(1L);
        verify(bookRepository).delete(book);
    }

    @Test
    void searchBooks_ShouldReturnMatchingBooks() {
        // Given
        List<Book> books = Arrays.asList(book);
        when(bookRepository.searchByTitleOrAuthor("Test")).thenReturn(books);

        // When
        List<Book> result = bookService.searchBooks("Test");

        // Then
        assertEquals(1, result.size());
        assertEquals("Test Book", result.get(0).getTitle());
        verify(bookRepository).searchByTitleOrAuthor("Test");
    }

    @Test
    void getAvailableBooks_ShouldReturnBooksWithAvailableCopies() {
        // Given
        List<Book> books = Arrays.asList(book);
        when(bookRepository.findByAvailableCopiesGreaterThan(0)).thenReturn(books);

        // When
        List<Book> result = bookService.getAvailableBooks();

        // Then
        assertEquals(1, result.size());
        verify(bookRepository).findByAvailableCopiesGreaterThan(0);
    }

    @Test
    void getBooksByAuthor_ShouldReturnBooksBySpecificAuthor() {
        // Given
        List<Book> books = Arrays.asList(book);
        when(bookRepository.findByAuthorId(1L)).thenReturn(books);

        // When
        List<Book> result = bookService.getBooksByAuthor(1L);

        // Then
        assertEquals(1, result.size());
        assertEquals("Test Book", result.get(0).getTitle());
        verify(bookRepository).findByAuthorId(1L);
    }

    @Test
    void getBookByIsbn_WhenBookExists_ShouldReturnBook() {
        // Given
        when(bookRepository.findByIsbn("123456789")).thenReturn(Optional.of(book));

        // When
        Optional<Book> result = bookService.getBookByIsbn("123456789");

        // Then
        assertTrue(result.isPresent());
        assertEquals("Test Book", result.get().getTitle());
        verify(bookRepository).findByIsbn("123456789");
    }
}