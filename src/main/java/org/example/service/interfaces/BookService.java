package org.example.service.interfaces;

import org.example.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface BookService {

    Book createBook(Book book);

    Optional<Book> getById(Long id);

    Book update(Long id, Book newBook);

    void deleteById(Long id);

    boolean existsById(Long id);

    Page<Book> getAllBooks(Pageable pageable);
}
