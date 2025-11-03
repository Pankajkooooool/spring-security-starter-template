package com.bookmanagement.service;

import com.bookmanagement.entity.Author;
import com.bookmanagement.repository.AuthorRepository;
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
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorService authorService;

    private Author author;

    @BeforeEach
    void setUp() {
        author = Author.builder()
                .id(1L)
                .name("John Doe")
                .biography("Famous author")
                .build();
    }

    @Test
    void getAllAuthors_ShouldReturnAllAuthors() {
        // Given
        List<Author> authors = Arrays.asList(author, new Author("Jane Smith", "Another author"));
        when(authorRepository.findAll()).thenReturn(authors);

        // When
        List<Author> result = authorService.getAllAuthors();

        // Then
        assertEquals(2, result.size());
        verify(authorRepository).findAll();
    }

    @Test
    void getAuthorById_WhenAuthorExists_ShouldReturnAuthor() {
        // Given
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        // When
        Optional<Author> result = authorService.getAuthorById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getName());
        verify(authorRepository).findById(1L);
    }

    @Test
    void getAuthorById_WhenAuthorDoesNotExist_ShouldReturnEmpty() {
        // Given
        when(authorRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When
        Optional<Author> result = authorService.getAuthorById(1L);

        // Then
        assertFalse(result.isPresent());
        verify(authorRepository).findById(1L);
    }

    @Test
    void createAuthor_ShouldSaveAndReturnAuthor() {
        // Given
        when(authorRepository.save(any(Author.class))).thenReturn(author);

        // When
        Author result = authorService.createAuthor(author);

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(authorRepository).save(author);
    }

    @Test
    void updateAuthor_WhenAuthorExists_ShouldUpdateAndReturnAuthor() {
        // Given
        Author updatedAuthor = new Author("John Updated", "Updated biography");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(authorRepository.save(any(Author.class))).thenReturn(author);

        // When
        Author result = authorService.updateAuthor(1L, updatedAuthor);

        // Then
        assertNotNull(result);
        assertEquals("John Updated", author.getName());
        assertEquals("Updated biography", author.getBiography());
        verify(authorRepository).findById(1L);
        verify(authorRepository).save(author);
    }

    @Test
    void updateAuthor_WhenAuthorDoesNotExist_ShouldThrowException() {
        // Given
        when(authorRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> 
            authorService.updateAuthor(1L, new Author("Test", "Test")));
        verify(authorRepository).findById(1L);
        verify(authorRepository, never()).save(any());
    }

    @Test
    void deleteAuthor_WhenAuthorExists_ShouldDeleteAuthor() {
        // Given
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        // When
        authorService.deleteAuthor(1L);

        // Then
        verify(authorRepository).findById(1L);
        verify(authorRepository).delete(author);
    }

    @Test
    void deleteAuthor_WhenAuthorDoesNotExist_ShouldThrowException() {
        // Given
        when(authorRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> authorService.deleteAuthor(1L));
        verify(authorRepository).findById(1L);
        verify(authorRepository, never()).delete(any());
    }

    @Test
    void searchAuthorsByName_ShouldReturnMatchingAuthors() {
        // Given
        List<Author> authors = Arrays.asList(author);
        when(authorRepository.findByNameContainingIgnoreCase("John")).thenReturn(authors);

        // When
        List<Author> result = authorService.searchAuthorsByName("John");

        // Then
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(authorRepository).findByNameContainingIgnoreCase("John");
    }
}