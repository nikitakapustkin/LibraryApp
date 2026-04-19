package org.nikitakapustkin.library.repository;

import org.nikitakapustkin.library.model.Book;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBookRepository implements BookRepository {

    private final Map<Integer, Book> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Book save(String title, String author, int year) {
        int id = nextId++;
        Book book = new Book(id, title, author, year);
        storage.put(id, book);
        return book;
    }

    @Override
    public Optional<Book> remove(int id) {
        return Optional.ofNullable(storage.remove(id));
    }

    @Override
    public List<Book> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public boolean existsByTitleAndAuthor(String title, String author) {
        for (Book b : storage.values()) {
            if (b.title().equalsIgnoreCase(title) && b.author().equalsIgnoreCase(author)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return storage.size();
    }
}
