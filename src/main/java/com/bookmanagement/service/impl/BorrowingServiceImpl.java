package com.bookmanagement.service.impl;

import com.bookmanagement.entity.Book;
import com.bookmanagement.entity.Borrowing;
import com.bookmanagement.entity.User;
import com.bookmanagement.exception.BookNotAvailableException;
import com.bookmanagement.exception.BorrowingLimitExceededException;
import com.bookmanagement.exception.ResourceNotFoundException;
import com.bookmanagement.repository.BookRepository;
import com.bookmanagement.repository.BorrowingRepository;
import com.bookmanagement.repository.UserRepository;
import com.bookmanagement.service.BorrowingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class BorrowingServiceImpl implements BorrowingService {

    private static final int MAX_BOOKS_PER_USER = 5;
    private static final int DEFAULT_BORROWING_PERIOD_DAYS = 14;

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    public List<Borrowing> getAllBorrowings() {
        log.debug("Fetching all borrowings");
        return borrowingRepository.findAll();
    }

    @Override
    public Borrowing getBorrowingById(Long id) {
        log.debug("Fetching borrowing with id: {}", id);
        return borrowingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing not found with id: " + id));
    }

    @Override
    public List<Borrowing> getBorrowingsByUser(Long userId) {
        log.debug("Fetching borrowings for user id: {}", userId);
        validateUserExists(userId);
        return borrowingRepository.findByUserId(userId);
    }

    @Override
    public List<Borrowing> getBorrowingsByBook(Long bookId) {
        log.debug("Fetching borrowings for book id: {}", bookId);
        validateBookExists(bookId);
        return borrowingRepository.findByBookId(bookId);
    }

    @Override
    @Transactional
    public Borrowing borrowBook(Long userId, Long bookId) {
        log.info("Processing book borrowing request - User: {}, Book: {}", userId, bookId);
        
        User user = validateUserExists(userId);
        Book book = validateBookExists(bookId);
        
        validateBorrowingEligibility(user, book);
        
        Borrowing borrowing = createBorrowingRecord(user, book);
        updateBookAvailability(book, -1);
        
        log.info("Book borrowed successfully - Borrowing ID: {}", borrowing.getId());
        return borrowing;
    }

    @Override
    @Transactional
    public Borrowing returnBook(Long borrowingId) {
        log.info("Processing book return - Borrowing ID: {}", borrowingId);
        
        Borrowing borrowing = getBorrowingById(borrowingId);
        validateBorrowingCanBeReturned(borrowing);
        
        borrowing.setReturnedAt(LocalDateTime.now());
        borrowing.setStatus(Borrowing.BorrowingStatus.RETURNED);
        borrowing = borrowingRepository.save(borrowing);
        
        updateBookAvailability(borrowing.getBook(), 1);
        
        log.info("Book returned successfully - Borrowing ID: {}", borrowingId);
        return borrowing;
    }

    @Override
    @Transactional
    public Borrowing renewBorrowing(Long borrowingId, int additionalDays) {
        log.info("Processing borrowing renewal - Borrowing ID: {}, Additional days: {}", borrowingId, additionalDays);
        
        Borrowing borrowing = getBorrowingById(borrowingId);
        validateBorrowingCanBeRenewed(borrowing);
        
        borrowing.setDueDate(borrowing.getDueDate().plusDays(additionalDays));
        borrowing = borrowingRepository.save(borrowing);
        
        log.info("Borrowing renewed successfully - New due date: {}", borrowing.getDueDate());
        return borrowing;
    }

    @Override
    public List<Borrowing> getOverdueBorrowings() {
        log.debug("Fetching overdue borrowings");
        return borrowingRepository.findOverdueBorrowings(LocalDateTime.now(), Borrowing.BorrowingStatus.ACTIVE);
    }

    @Override
    @Transactional
    public int updateOverdueStatus() {
        log.info("Updating overdue borrowing statuses");
        List<Borrowing> overdueBorrowings = getOverdueBorrowings();
        
        for (Borrowing borrowing : overdueBorrowings) {
            borrowing.setStatus(Borrowing.BorrowingStatus.OVERDUE);
            borrowingRepository.save(borrowing);
        }
        
        log.info("Updated {} borrowings to overdue status", overdueBorrowings.size());
        return overdueBorrowings.size();
    }

    @Override
    @Transactional
    public void deleteBorrowing(Long id) {
        log.info("Deleting borrowing with id: {}", id);
        Borrowing borrowing = getBorrowingById(id);
        
        // If borrowing is active, return the book first
        if (borrowing.getStatus() == Borrowing.BorrowingStatus.ACTIVE) {
            updateBookAvailability(borrowing.getBook(), 1);
        }
        
        borrowingRepository.delete(borrowing);
        log.info("Borrowing deleted successfully - ID: {}", id);
    }

    // Private helper methods
    private User validateUserExists(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private Book validateBookExists(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }

    private void validateBorrowingEligibility(User user, Book book) {
        // Check if book is available
        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException("Book '" + book.getTitle() + "' is not available for borrowing");
        }

        // Check if user already has this book borrowed
        Optional<Borrowing> existingBorrowing = borrowingRepository
                .findByUserIdAndBookIdAndStatus(user.getId(), book.getId(), Borrowing.BorrowingStatus.ACTIVE);
        if (existingBorrowing.isPresent()) {
            throw new IllegalStateException("User has already borrowed this book");
        }

        // Check user's borrowing limit
        long activeBorrowings = borrowingRepository.countActiveByUserId(user.getId(), Borrowing.BorrowingStatus.ACTIVE);
        if (activeBorrowings >= MAX_BOOKS_PER_USER) {
            throw new BorrowingLimitExceededException(
                "User has reached maximum borrowing limit of " + MAX_BOOKS_PER_USER + " books");
        }
    }

    private void validateBorrowingCanBeReturned(Borrowing borrowing) {
        if (borrowing.getStatus() == Borrowing.BorrowingStatus.RETURNED) {
            throw new IllegalStateException("Book has already been returned");
        }
    }

    private void validateBorrowingCanBeRenewed(Borrowing borrowing) {
        if (borrowing.getStatus() != Borrowing.BorrowingStatus.ACTIVE) {
            throw new IllegalStateException("Only active borrowings can be renewed");
        }
    }

    private Borrowing createBorrowingRecord(User user, Book book) {
        Borrowing borrowing = Borrowing.builder()
                .user(user)
                .book(book)
                .borrowedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(DEFAULT_BORROWING_PERIOD_DAYS))
                .status(Borrowing.BorrowingStatus.ACTIVE)
                .build();
        
        return borrowingRepository.save(borrowing);
    }

    private void updateBookAvailability(Book book, int change) {
        int newAvailableCopies = book.getAvailableCopies() + change;
        book.setAvailableCopies(Math.max(0, Math.min(newAvailableCopies, book.getTotalCopies())));
        bookRepository.save(book);
    }
}