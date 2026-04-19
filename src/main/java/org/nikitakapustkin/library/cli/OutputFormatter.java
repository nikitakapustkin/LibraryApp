package org.nikitakapustkin.library.cli;

import org.nikitakapustkin.library.model.Book;
import org.nikitakapustkin.library.service.LibraryStats;

import java.util.List;

public final class OutputFormatter {

    private OutputFormatter() {
    }

    public static String formatAdded(Book b) {
        return "Добавлено: " + b;
    }

    public static String formatRemoved(Book b) {
        return "Удалено: " + b;
    }

    public static String formatError(String msg) {
        return "Ошибка: " + msg;
    }

    public static String goodbye() {
        return "До свидания.";
    }

    public static String formatList(List<Book> books) {
        if (books.isEmpty()) {
            return "Книг нет.";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(books.get(i).toString());
        }
        return builder.toString();
    }

    public static String formatFind(List<Book> hits, String query) {
        if (hits.isEmpty()) {
            return "Совпадений по запросу \"" + query + "\" нет.";
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Найдено ").append(hits.size()).append(":");
        for (Book b : hits) {
            builder.append('\n').append(b);
        }
        return builder.toString();
    }

    public static String formatStats(LibraryStats s) {
        StringBuilder builder = new StringBuilder();
        builder.append("Всего: ").append(s.totalCount()).append('\n');
        builder.append("Самая старая: ").append(s.oldest().map(Object::toString).orElse("—")).append('\n');
        builder.append("Самая новая: ").append(s.newest().map(Object::toString).orElse("—")).append('\n');
        if (s.topAuthors().isEmpty()) {
            builder.append("Топ авторов: (нет)");
        } else {
            builder.append("Топ авторов:");
            int rank = 1;
            for (var e : s.topAuthors()) {
                builder.append('\n').append("  ").append(rank++).append(". ")
                        .append(e.author()).append(" (").append(e.count()).append(")");
            }
        }
        return builder.toString();
    }
}
