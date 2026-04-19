package org.nikitakapustkin.library.cli;

import org.nikitakapustkin.library.service.SortKey;

public final class CommandParser {

    private static final int ADD_FIELD_COUNT = 3;

    public CommandResult parse(String rawLine) {
        String line = rawLine == null ? "" : rawLine.trim();
        if (line.isEmpty()) {
            return new CommandResult.ErrorCmd("Пустая команда. Доступные: ADD, REMOVE, LIST, FIND, STATS, EXIT.");
        }

        int spaceIndex = line.indexOf(' ');
        String keyword;
        String rest;
        if (spaceIndex < 0) {
            keyword = line.toUpperCase();
            rest = "";
        } else {
            keyword = line.substring(0, spaceIndex).toUpperCase();
            rest = line.substring(spaceIndex + 1).trim();
        }

        return switch (keyword) {
            case "ADD" -> parseAdd(rest);
            case "REMOVE" -> parseRemove(rest);
            case "LIST" -> parseList(rest);
            case "FIND" -> parseFind(rest);
            case "STATS" -> parseStats(rest);
            case "EXIT" -> parseExit(rest);
            default -> new CommandResult.ErrorCmd("Неизвестная команда: " + keyword);
        };
    }

    private CommandResult parseStats(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.StatsCmd();
        }
        return new CommandResult.ErrorCmd("STATS не принимает аргументы.");
    }

    private CommandResult parseExit(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.ExitCmd();
        }
        return new CommandResult.ErrorCmd("EXIT не принимает аргументы.");
    }

    private CommandResult parseAdd(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.ErrorCmd("Использование: ADD <название>;<автор>;<год>");
        }
        String[] parts = rest.split(";", -1);
        if (parts.length != ADD_FIELD_COUNT) {
            return new CommandResult.ErrorCmd("ADD ожидает 3 поля, разделённых ';'. Получено " + parts.length + ".");
        }
        String title = parts[0].trim();
        String author = parts[1].trim();
        String yearString = parts[2].trim();
        if (title.isEmpty()) {
            return new CommandResult.ErrorCmd("ADD: название не может быть пустым.");
        }
        if (author.isEmpty()) {
            return new CommandResult.ErrorCmd("ADD: автор не может быть пустым.");
        }
        if (yearString.isEmpty()) {
            return new CommandResult.ErrorCmd("ADD: год не может быть пустым.");
        }
        int year;
        try {
            year = Integer.parseInt(yearString);
        } catch (NumberFormatException e) {
            return new CommandResult.ErrorCmd("ADD: год должен быть целым числом, получено: " + yearString);
        }
        if (year <= 0) {
            return new CommandResult.ErrorCmd("ADD: год должен быть положительным, получено: " + year);
        }
        return new CommandResult.AddCmd(title, author, year);
    }

    private CommandResult parseRemove(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.ErrorCmd("Использование: REMOVE <id>");
        }
        try {
            return new CommandResult.RemoveCmd(Integer.parseInt(rest));
        } catch (NumberFormatException e) {
            return new CommandResult.ErrorCmd("REMOVE: id должен быть целым числом, получено: " + rest);
        }
    }

    private CommandResult parseList(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.ListCmd(null);
        }
        SortKey key = SortKey.parseOrNull(rest);
        if (key == null) {
            return new CommandResult.ErrorCmd("LIST: неизвестный ключ сортировки '" + rest + "'. Допустимые: title, author, year.");
        }
        return new CommandResult.ListCmd(key);
    }

    private CommandResult parseFind(String rest) {
        if (rest.isEmpty()) {
            return new CommandResult.ErrorCmd("Использование: FIND <запрос>");
        }
        return new CommandResult.FindCmd(rest);
    }
}
