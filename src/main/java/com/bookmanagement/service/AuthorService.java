package com.bookmanagement.service;

import com.bookmanagement.entity.Author;

import java.util.List;
import java.util.Optional;

public interface AuthorService {
    
    List<Author> getAllAuthors();
    
    Optional<Author> getAuthorById(Long id);
    
    Author createAuthor(Author author);
    
    Author updateAuthor(Long id, Author authorDetails);
    
    void deleteAuthor(Long id);
    
    List<Author> searchAuthorsByName(String name);
}