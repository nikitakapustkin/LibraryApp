package org.nikitakapustkin.library.model;

public record Book(int id, String title, String author, int year) {

    public Book {
        if (id < 0) {
            throw new IllegalArgumentException("id должен быть неотрицательным, получено: " + id);
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("название не может быть пустым");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("автор не может быть пустым");
        }
        if (year <= 0) {
            throw new IllegalArgumentException("год должен быть положительным, получено: " + year);
        }
        title = title.trim();
        author = author.trim();
    }

    @Override
    public String toString() {
        return "[id=" + id + "] \"" + title + "\" - " + author + ", " + year;
    }
}
