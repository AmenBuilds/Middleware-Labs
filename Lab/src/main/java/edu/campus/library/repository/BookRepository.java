package edu.campus.library.repository;

import edu.campus.library.domain.Book;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public interface BookRepository {
    List<Book> findAll();
    Optional<Book> find(long id);
    Book save(Book book);
    boolean delete(long id);
}
