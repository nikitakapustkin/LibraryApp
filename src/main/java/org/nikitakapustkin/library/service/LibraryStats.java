package org.nikitakapustkin.library.service;

import org.nikitakapustkin.library.model.AuthorCount;
import org.nikitakapustkin.library.model.Book;

import java.util.List;
import java.util.Optional;

public record LibraryStats(
        int totalCount,
        Optional<Book> oldest,
        Optional<Book> newest,
        List<AuthorCount> topAuthors
) {
}
