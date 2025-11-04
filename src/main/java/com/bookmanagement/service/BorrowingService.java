package com.bookmanagement.service;

import com.bookmanagement.entity.Borrowing;

import java.util.List;

public interface BorrowingService {
    
    List<Borrowing> getAllBorrowings();
    
    Borrowing getBorrowingById(Long id);
    
    List<Borrowing> getBorrowingsByUser(Long userId);
    
    List<Borrowing> getBorrowingsByBook(Long bookId);
    
    Borrowing borrowBook(Long userId, Long bookId);
    
    Borrowing returnBook(Long borrowingId);
    
    Borrowing renewBorrowing(Long borrowingId, int additionalDays);
    
    List<Borrowing> getOverdueBorrowings();
    
    int updateOverdueStatus();
    
    void deleteBorrowing(Long id);
}