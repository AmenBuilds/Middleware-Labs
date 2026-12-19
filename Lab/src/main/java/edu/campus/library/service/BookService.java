package edu.campus.library.service;

import edu.campus.library.repository.BookRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
@Logged
public class BookService {
    private BookRepository repository;
    protected BookService() { } // required by the proxy (Chapter2, part 3.2)
    @Inject
    public BookService(BookRepository repository) { this.repository = repository;
    }
}

