package org.nikitakapustkin.library.service;

public class DuplicateBookException extends RuntimeException {

    public DuplicateBookException(String title, String author) {
        super("Книга \"" + title + "\" автора " + author + " уже существует");
    }
}
