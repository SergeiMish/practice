package org.example.service.impl;

import org.example.model.Book;
import org.example.repository.BookRepository;
import org.example.service.interfaces.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository repository;

    public BookServiceImpl(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public Book createBook(Book book) {
        return repository.save(book);
    }

    @Override
    public Optional<Book> getById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Book update(Long id, Book newBook) {
        if (newBook == null) {
            throw new IllegalArgumentException("New book data cannot be null");
        }

        return repository.findById(id)
                .map(existingBook -> {
                    existingBook.setAuthor(newBook.getAuthor());
                    existingBook.setTitle(newBook.getTitle());
                    return repository.save(existingBook);
                })
                .orElseThrow(() -> new RuntimeException("Book not found with id " + id));
    }


    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Book not found with id " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public Page<Book> getAllBooks(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
}

