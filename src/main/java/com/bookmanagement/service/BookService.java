package com.bookmanagement.service;

import com.bookmanagement.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {
    
    List<Book> getAllBooks();
    
    Optional<Book> getBookById(Long id);
    
    Book createBook(Book book);
    
    Book updateBook(Long id, Book bookDetails);
    
    void deleteBook(Long id);
    
    List<Book> searchBooks(String query);
    
    List<Book> getAvailableBooks();
    
    List<Book> getBooksByAuthor(Long authorId);
    
    Optional<Book> getBookByIsbn(String isbn);
}