package org.nikitakapustkin.library.repository;

import org.nikitakapustkin.library.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    Book save(String title, String author, int year);

    Optional<Book> remove(int id);

    List<Book> findAll();

    boolean existsByTitleAndAuthor(String title, String author);

    int size();
}
