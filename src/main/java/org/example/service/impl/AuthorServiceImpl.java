package org.example.service.impl;

import org.example.model.Author;
import org.example.repository.AuthorRepository;
import org.example.service.interfaces.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository repository;

    public AuthorServiceImpl(AuthorRepository repository) {
        this.repository = repository;
    }

    @Override
    public Author createAuthor(Author author) {
        return repository.save(author);
    }

    @Override
    public Optional<Author> getById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Author update(Long id, String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        return repository.findById(id)
                .map(author -> {
                    author.setName(name.trim());
                    return repository.save(author); // ← сохраняем и возвращаем
                })
                .orElseThrow(() -> new RuntimeException("Author not found with id " + id));
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Author not found with id " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public Page<Author> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
