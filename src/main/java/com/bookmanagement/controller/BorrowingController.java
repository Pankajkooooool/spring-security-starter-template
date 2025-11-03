package com.bookmanagement.controller;

import com.bookmanagement.dto.ApiResponse;
import com.bookmanagement.entity.Borrowing;
import com.bookmanagement.entity.User;
import com.bookmanagement.service.BorrowingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Borrowing>>> getAllBorrowings() {
        List<Borrowing> borrowings = borrowingService.getAllBorrowings();
        ApiResponse<List<Borrowing>> response = ApiResponse.success("All borrowings retrieved successfully", borrowings);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Borrowing>> getBorrowingById(@PathVariable Long id) {
        Borrowing borrowing = borrowingService.getBorrowingById(id);
        
        // Check if user can access this borrowing
        if (!canAccessBorrowing(borrowing)) {
            ApiResponse<Borrowing> response = ApiResponse.error("Access denied", "You don't have permission to access this borrowing");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        ApiResponse<Borrowing> response = ApiResponse.success("Borrowing found", borrowing);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Borrowing>>> getBorrowingsByUser(@PathVariable Long userId) {
        // Check if user can access these borrowings
        if (!canAccessUserBorrowings(userId)) {
            ApiResponse<List<Borrowing>> response = ApiResponse.error("Access denied", "You don't have permission to access these borrowings");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        List<Borrowing> borrowings = borrowingService.getBorrowingsByUser(userId);
        ApiResponse<List<Borrowing>> response = ApiResponse.success("User borrowings retrieved successfully", borrowings);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-borrowings")
    public ResponseEntity<ApiResponse<List<Borrowing>>> getMyBorrowings() {
        User currentUser = getCurrentUser();
        List<Borrowing> borrowings = borrowingService.getBorrowingsByUser(currentUser.getId());
        ApiResponse<List<Borrowing>> response = ApiResponse.success("Your borrowings retrieved successfully", borrowings);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Borrowing>>> getBorrowingsByBook(@PathVariable Long bookId) {
        List<Borrowing> borrowings = borrowingService.getBorrowingsByBook(bookId);
        ApiResponse<List<Borrowing>> response = ApiResponse.success("Book borrowings retrieved successfully", borrowings);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Borrowing>>> getOverdueBorrowings() {
        List<Borrowing> borrowings = borrowingService.getOverdueBorrowings();
        ApiResponse<List<Borrowing>> response = ApiResponse.success("Overdue borrowings retrieved successfully", borrowings);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/borrow")
    public ResponseEntity<ApiResponse<Borrowing>> borrowBook(@RequestParam Long bookId) {
        User currentUser = getCurrentUser();
        Borrowing borrowing = borrowingService.borrowBook(currentUser.getId(), bookId);
        ApiResponse<Borrowing> response = ApiResponse.success("Book borrowed successfully", borrowing);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/borrow/{userId}/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Borrowing>> borrowBookForUser(@PathVariable Long userId, @PathVariable Long bookId) {
        Borrowing borrowing = borrowingService.borrowBook(userId, bookId);
        ApiResponse<Borrowing> response = ApiResponse.success("Book borrowed successfully for user", borrowing);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<ApiResponse<Borrowing>> returnBook(@PathVariable Long id) {
        Borrowing borrowing = borrowingService.getBorrowingById(id);
        
        // Check if user can return this book
        if (!canAccessBorrowing(borrowing)) {
            ApiResponse<Borrowing> response = ApiResponse.error("Access denied", "You don't have permission to return this book");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        Borrowing returnedBorrowing = borrowingService.returnBook(id);
        ApiResponse<Borrowing> response = ApiResponse.success("Book returned successfully", returnedBorrowing);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<ApiResponse<Borrowing>> renewBorrowing(@PathVariable Long id, @RequestParam(defaultValue = "14") int days) {
        Borrowing borrowing = borrowingService.getBorrowingById(id);
        
        // Check if user can renew this borrowing
        if (!canAccessBorrowing(borrowing)) {
            ApiResponse<Borrowing> response = ApiResponse.error("Access denied", "You don't have permission to renew this borrowing");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
        
        Borrowing renewedBorrowing = borrowingService.renewBorrowing(id, days);
        ApiResponse<Borrowing> response = ApiResponse.success("Borrowing renewed successfully", renewedBorrowing);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateOverdueStatus() {
        int updatedCount = borrowingService.updateOverdueStatus();
        String message = "Updated " + updatedCount + " borrowings to overdue status";
        ApiResponse<String> response = ApiResponse.success("Overdue status updated successfully", message);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteBorrowing(@PathVariable Long id) {
        borrowingService.deleteBorrowing(id);
        ApiResponse<String> response = ApiResponse.success("Borrowing deleted successfully", "Borrowing with id " + id + " has been deleted");
        return ResponseEntity.ok(response);
    }

    // Helper methods
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    private boolean canAccessBorrowing(Borrowing borrowing) {
        User currentUser = getCurrentUser();
        return currentUser.getRole() == User.Role.ADMIN || 
               borrowing.getUser().getId().equals(currentUser.getId());
    }

    private boolean canAccessUserBorrowings(Long userId) {
        User currentUser = getCurrentUser();
        return currentUser.getRole() == User.Role.ADMIN || 
               currentUser.getId().equals(userId);
    }
}