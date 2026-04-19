package org.nikitakapustkin.library.service;

import org.nikitakapustkin.library.model.AuthorCount;
import org.nikitakapustkin.library.model.Book;
import org.nikitakapustkin.library.repository.BookRepository;

import java.util.*;

public final class LibraryService {

    private static final int TOP_AUTHORS_LIMIT = 3;

    private final BookRepository bookRepository;

    public LibraryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book addBook(String title, String author, int year) {
        if (bookRepository.existsByTitleAndAuthor(title, author)) {
            throw new DuplicateBookException(title, author);
        }
        return bookRepository.save(title, author, year);
    }

    public Book removeBook(int id) {
        return bookRepository.remove(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    public List<Book> listAll() {
        return bookRepository.findAll();
    }

    public List<Book> listSorted(SortKey key) {
        List<Book> copy = new ArrayList<>(bookRepository.findAll());
        Comparator<Book> comparator = switch (key) {
            case TITLE -> Comparator.comparing(Book::title, String.CASE_INSENSITIVE_ORDER);
            case AUTHOR -> Comparator.comparing(Book::author, String.CASE_INSENSITIVE_ORDER);
            case YEAR -> Comparator.comparingInt(Book::year);
        };
        copy.sort(comparator);
        return copy;
    }

    public List<Book> find(String query) {
        String lowerQuery = query.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (book.title().toLowerCase().contains(lowerQuery) || book.author().toLowerCase().contains(lowerQuery)) {
                result.add(book);
            }
        }
        return result;
    }

    public LibraryStats stats() {
        List<Book> books = bookRepository.findAll();
        int total = books.size();
        Optional<Book> oldest = books.stream().min(Comparator.comparingInt(Book::year));
        Optional<Book> newest = books.stream().max(Comparator.comparingInt(Book::year));

        Map<String, Integer> counts = new HashMap<>();
        for (Book book : books) {
            counts.put(book.author(), counts.getOrDefault(book.author(), 0) + 1);
        }
        List<AuthorCount> top = new ArrayList<>();
        for (var entry : counts.entrySet()) {
            top.add(new AuthorCount(entry.getKey(), entry.getValue()));
        }

        top.sort(Comparator.comparingInt(AuthorCount::count).reversed()
                .thenComparing(AuthorCount::author, String.CASE_INSENSITIVE_ORDER));
        int limit = Math.min(top.size(), TOP_AUTHORS_LIMIT);
        return new LibraryStats(total, oldest, newest, top.subList(0, limit));
    }
}
