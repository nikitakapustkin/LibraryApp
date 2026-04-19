package org.nikitakapustkin.library.service;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(int id) {
        super("Книга с id=" + id + " не найдена");
    }
}
