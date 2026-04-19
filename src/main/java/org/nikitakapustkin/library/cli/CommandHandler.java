package org.nikitakapustkin.library.cli;

import org.nikitakapustkin.library.service.BookNotFoundException;
import org.nikitakapustkin.library.service.DuplicateBookException;
import org.nikitakapustkin.library.service.LibraryService;
import org.nikitakapustkin.library.service.SortKey;

public final class CommandHandler {

    private final LibraryService service;
    private boolean exitRequested = false;

    public CommandHandler(LibraryService service) {
        this.service = service;
    }

    public boolean shouldExit() {
        return exitRequested;
    }

    public String handle(CommandResult command) {
        try {
            return switch (command) {
                case CommandResult.AddCmd cmd ->
                        OutputFormatter.formatAdded(service.addBook(cmd.title(), cmd.author(), cmd.year()));
                case CommandResult.RemoveCmd cmd -> OutputFormatter.formatRemoved(service.removeBook(cmd.id()));
                case CommandResult.ListCmd cmd -> {
                    SortKey key = cmd.keyOrNull();
                    yield OutputFormatter.formatList(key == null ? service.listAll() : service.listSorted(key));
                }
                case CommandResult.FindCmd cmd -> OutputFormatter.formatFind(service.find(cmd.query()), cmd.query());
                case CommandResult.StatsCmd cmd -> OutputFormatter.formatStats(service.stats());
                case CommandResult.ExitCmd cmd -> {
                    exitRequested = true;
                    yield OutputFormatter.goodbye();
                }
                case CommandResult.ErrorCmd cmd -> OutputFormatter.formatError(cmd.message());
            };
        } catch (DuplicateBookException | BookNotFoundException | IllegalArgumentException ex) {
            return OutputFormatter.formatError(ex.getMessage());
        } catch (RuntimeException ex) {
            return OutputFormatter.formatError("Неизвестная ошибка: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }
}
