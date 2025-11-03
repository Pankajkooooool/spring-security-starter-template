package com.bookmanagement.service;

import com.bookmanagement.entity.Author;
import com.bookmanagement.entity.Book;
import com.bookmanagement.entity.Borrowing;
import com.bookmanagement.entity.User;
import com.bookmanagement.exception.BookNotAvailableException;
import com.bookmanagement.exception.BorrowingLimitExceededException;
import com.bookmanagement.exception.ResourceNotFoundException;
import com.bookmanagement.repository.BookRepository;
import com.bookmanagement.repository.BorrowingRepository;
import com.bookmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BorrowingRepository borrowingRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BorrowingService borrowingService;

    private User user;
    private Book book;
    private Author author;
    private Borrowing borrowing;

    @BeforeEach
    void setUp() {
        author = Author.builder()
                .id(1L)
                .name("John Doe")
                .biography("Famous author")
                .build();

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(User.Role.USER)
                .build();

        book = Book.builder()
                .id(1L)
                .title("Test Book")
                .isbn("123456789")
                .description("Test Description")
                .totalCopies(5)
                .availableCopies(3)
                .author(author)
                .build();

        borrowing = Borrowing.builder()
                .id(1L)
                .user(user)
                .book(book)
                .borrowedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(14))
                .status(Borrowing.BorrowingStatus.ACTIVE)
                .build();
    }

    @Test
    void getAllBorrowings_ShouldReturnAllBorrowings() {
        // Given
        List<Borrowing> borrowings = Arrays.asList(borrowing);
        when(borrowingRepository.findAll()).thenReturn(borrowings);

        // When
        List<Borrowing> result = borrowingService.getAllBorrowings();

        // Then
        assertEquals(1, result.size());
        verify(borrowingRepository).findAll();
    }

    @Test
    void getBorrowingById_WhenBorrowingExists_ShouldReturnBorrowing() {
        // Given
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));

        // When
        Borrowing result = borrowingService.getBorrowingById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(borrowingRepository).findById(1L);
    }

    @Test
    void getBorrowingById_WhenBorrowingDoesNotExist_ShouldThrowException() {
        // Given
        when(borrowingRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> 
            borrowingService.getBorrowingById(1L));
        verify(borrowingRepository).findById(1L);
    }

    @Test
    void borrowBook_WhenValidRequest_ShouldCreateBorrowing() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowingRepository.findByUserIdAndBookIdAndStatus(1L, 1L, Borrowing.BorrowingStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(borrowingRepository.countActiveByUserId(1L, Borrowing.BorrowingStatus.ACTIVE)).thenReturn(2L);
        when(borrowingRepository.save(any(Borrowing.class))).thenReturn(borrowing);

        // When
        Borrowing result = borrowingService.borrowBook(1L, 1L);

        // Then
        assertNotNull(result);
        assertEquals(2, book.getAvailableCopies()); // Should be decremented
        verify(userRepository).findById(1L);
        verify(bookRepository).findById(1L);
        verify(borrowingRepository).save(any(Borrowing.class));
        verify(bookRepository).save(book);
    }

    @Test
    void borrowBook_WhenBookNotAvailable_ShouldThrowException() {
        // Given
        book.setAvailableCopies(0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // When & Then
        assertThrows(BookNotAvailableException.class, () -> 
            borrowingService.borrowBook(1L, 1L));
        verify(borrowingRepository, never()).save(any());
    }

    @Test
    void borrowBook_WhenUserAlreadyBorrowedBook_ShouldThrowException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowingRepository.findByUserIdAndBookIdAndStatus(1L, 1L, Borrowing.BorrowingStatus.ACTIVE))
            .thenReturn(Optional.of(borrowing));

        // When & Then
        assertThrows(IllegalStateException.class, () -> 
            borrowingService.borrowBook(1L, 1L));
        verify(borrowingRepository, never()).save(any());
    }

    @Test
    void borrowBook_WhenUserExceedsLimit_ShouldThrowException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowingRepository.findByUserIdAndBookIdAndStatus(1L, 1L, Borrowing.BorrowingStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(borrowingRepository.countActiveByUserId(1L, Borrowing.BorrowingStatus.ACTIVE)).thenReturn(5L);

        // When & Then
        assertThrows(BorrowingLimitExceededException.class, () -> 
            borrowingService.borrowBook(1L, 1L));
        verify(borrowingRepository, never()).save(any());
    }

    @Test
    void returnBook_WhenValidRequest_ShouldReturnBook() {
        // Given
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));
        when(borrowingRepository.save(any(Borrowing.class))).thenReturn(borrowing);

        // When
        Borrowing result = borrowingService.returnBook(1L);

        // Then
        assertNotNull(result);
        assertEquals(Borrowing.BorrowingStatus.RETURNED, borrowing.getStatus());
        assertNotNull(borrowing.getReturnedAt());
        assertEquals(4, book.getAvailableCopies()); // Should be incremented
        verify(borrowingRepository).save(borrowing);
        verify(bookRepository).save(book);
    }

    @Test
    void returnBook_WhenAlreadyReturned_ShouldThrowException() {
        // Given
        borrowing.setStatus(Borrowing.BorrowingStatus.RETURNED);
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));

        // When & Then
        assertThrows(IllegalStateException.class, () -> 
            borrowingService.returnBook(1L));
        verify(borrowingRepository, never()).save(any());
    }

    @Test
    void renewBorrowing_WhenValidRequest_ShouldRenewBorrowing() {
        // Given
        LocalDateTime originalDueDate = borrowing.getDueDate();
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));
        when(borrowingRepository.save(any(Borrowing.class))).thenReturn(borrowing);

        // When
        Borrowing result = borrowingService.renewBorrowing(1L, 7);

        // Then
        assertNotNull(result);
        assertTrue(borrowing.getDueDate().isAfter(originalDueDate));
        verify(borrowingRepository).save(borrowing);
    }

    @Test
    void renewBorrowing_WhenNotActive_ShouldThrowException() {
        // Given
        borrowing.setStatus(Borrowing.BorrowingStatus.RETURNED);
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));

        // When & Then
        assertThrows(IllegalStateException.class, () -> 
            borrowingService.renewBorrowing(1L, 7));
        verify(borrowingRepository, never()).save(any());
    }

    @Test
    void getOverdueBorrowings_ShouldReturnOverdueBorrowings() {
        // Given
        List<Borrowing> overdueBorrowings = Arrays.asList(borrowing);
        when(borrowingRepository.findOverdueBorrowings(any(LocalDateTime.class), eq(Borrowing.BorrowingStatus.ACTIVE)))
            .thenReturn(overdueBorrowings);

        // When
        List<Borrowing> result = borrowingService.getOverdueBorrowings();

        // Then
        assertEquals(1, result.size());
        verify(borrowingRepository).findOverdueBorrowings(any(LocalDateTime.class), eq(Borrowing.BorrowingStatus.ACTIVE));
    }

    @Test
    void updateOverdueStatus_ShouldUpdateOverdueBorrowings() {
        // Given
        List<Borrowing> overdueBorrowings = Arrays.asList(borrowing);
        when(borrowingRepository.findOverdueBorrowings(any(LocalDateTime.class), eq(Borrowing.BorrowingStatus.ACTIVE)))
            .thenReturn(overdueBorrowings);
        when(borrowingRepository.save(any(Borrowing.class))).thenReturn(borrowing);

        // When
        int result = borrowingService.updateOverdueStatus();

        // Then
        assertEquals(1, result);
        assertEquals(Borrowing.BorrowingStatus.OVERDUE, borrowing.getStatus());
        verify(borrowingRepository).save(borrowing);
    }

    @Test
    void deleteBorrowing_WhenActiveBorrowing_ShouldReturnBookAndDelete() {
        // Given
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));

        // When
        borrowingService.deleteBorrowing(1L);

        // Then
        assertEquals(4, book.getAvailableCopies()); // Should be incremented
        verify(bookRepository).save(book);
        verify(borrowingRepository).delete(borrowing);
    }

    @Test
    void deleteBorrowing_WhenReturnedBorrowing_ShouldOnlyDelete() {
        // Given
        borrowing.setStatus(Borrowing.BorrowingStatus.RETURNED);
        when(borrowingRepository.findById(1L)).thenReturn(Optional.of(borrowing));

        // When
        borrowingService.deleteBorrowing(1L);

        // Then
        assertEquals(3, book.getAvailableCopies()); // Should not be changed
        verify(bookRepository, never()).save(book);
        verify(borrowingRepository).delete(borrowing);
    }
}