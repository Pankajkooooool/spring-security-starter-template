package com.bookmanagement.config;

import com.bookmanagement.entity.Author;
import com.bookmanagement.entity.Book;
import com.bookmanagement.entity.User;
import com.bookmanagement.repository.AuthorRepository;
import com.bookmanagement.repository.BookRepository;
import com.bookmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@bookmanagement.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        // Create regular user
        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .email("user@bookmanagement.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(User.Role.USER)
                    .build();
            userRepository.save(user);
        }

        // Create sample authors
        if (authorRepository.count() == 0) {
            Author author1 = Author.builder()
                    .name("Robert C. Martin")
                    .biography("Software engineer and author")
                    .build();
            Author author2 = Author.builder()
                    .name("Joshua Bloch")
                    .biography("Java platform architect")
                    .build();
            Author author3 = Author.builder()
                    .name("Martin Fowler")
                    .biography("Software developer and author")
                    .build();
            
            authorRepository.save(author1);
            authorRepository.save(author2);
            authorRepository.save(author3);

            // Create sample books
            Book book1 = Book.builder()
                    .title("Clean Code")
                    .isbn("978-0132350884")
                    .description("A handbook of agile software craftsmanship")
                    .totalCopies(5)
                    .availableCopies(5)
                    .author(author1)
                    .build();
            Book book2 = Book.builder()
                    .title("Effective Java")
                    .isbn("978-0134685991")
                    .description("Best practices for the Java platform")
                    .totalCopies(3)
                    .availableCopies(3)
                    .author(author2)
                    .build();
            Book book3 = Book.builder()
                    .title("Refactoring")
                    .isbn("978-0201485677")
                    .description("Improving the design of existing code")
                    .totalCopies(4)
                    .availableCopies(4)
                    .author(author3)
                    .build();
            Book book4 = Book.builder()
                    .title("Clean Architecture")
                    .isbn("978-0134494166")
                    .description("A craftsman's guide to software structure and design")
                    .totalCopies(2)
                    .availableCopies(2)
                    .author(author1)
                    .build();

            bookRepository.save(book1);
            bookRepository.save(book2);
            bookRepository.save(book3);
            bookRepository.save(book4);
        }
    }
}