package org.example.repository.impl;

import lombok.RequiredArgsConstructor;
import org.example.model.Book;
import org.example.repository.interfaces.BookRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BookRepositoryImpl implements BookRepository {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    private final RowMapper<Book> rowMapper = (rs, rowNum) -> {
        Book book = new Book();
        book.setId(rs.getLong("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublicationYear(rs.getInt("publication_year"));
        return book;
    };

    @Override
    public List<Book> findAll() {
        return jdbcTemplate.query("SELECT * FROM books", rowMapper);
    }

    @Override
    public Optional<Book> findById(Long id) {
        try {
            Book book = jdbcTemplate.queryForObject("SELECT * FROM books WHERE id = ?", rowMapper, id);
            return Optional.ofNullable(book);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("title", book.getTitle());
            parameters.put("author", book.getAuthor());
            parameters.put("publication_year", book.getPublicationYear());

            Number newId = insert.executeAndReturnKey(parameters);
            book.setId(newId.longValue());
        } else {
            jdbcTemplate.update(
                    "UPDATE books SET title = ?, author = ?, publication_year = ? WHERE id = ?",
                    book.getTitle(), book.getAuthor(), book.getPublicationYear(), book.getId()
            );
        }
        return book;
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM books WHERE id = ?", id);
    }
}