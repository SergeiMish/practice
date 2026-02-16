package org.example.service.interfaces;

import org.example.model.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AuthorService {

    Author createAuthor(Author author);

    Optional<Author> getById(Long id);

    Author update(Long id, String name);

    void deleteById(Long id);

    Page<Author> getAll(Pageable pageable);
}
