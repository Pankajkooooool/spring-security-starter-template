package com.bookmanagement.repository;

import com.bookmanagement.entity.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    
    List<Borrowing> findByUserId(Long userId);
    
    List<Borrowing> findByBookId(Long bookId);
    
    List<Borrowing> findByStatus(Borrowing.BorrowingStatus status);
    
    Optional<Borrowing> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, Borrowing.BorrowingStatus status);
    
    @Query("SELECT b FROM Borrowing b WHERE b.dueDate < :currentDate AND b.status = :status")
    List<Borrowing> findOverdueBorrowings(@Param("currentDate") LocalDateTime currentDate, 
                                         @Param("status") Borrowing.BorrowingStatus status);
    
    @Query("SELECT COUNT(b) FROM Borrowing b WHERE b.user.id = :userId AND b.status = :status")
    long countActiveByUserId(@Param("userId") Long userId, @Param("status") Borrowing.BorrowingStatus status);
    
    List<Borrowing> findByUserIdAndStatus(Long userId, Borrowing.BorrowingStatus status);
}