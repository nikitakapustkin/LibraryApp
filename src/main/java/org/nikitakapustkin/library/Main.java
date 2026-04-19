package org.nikitakapustkin.library;

import org.nikitakapustkin.library.cli.CommandHandler;
import org.nikitakapustkin.library.cli.CommandParser;
import org.nikitakapustkin.library.cli.CommandResult;
import org.nikitakapustkin.library.repository.InMemoryBookRepository;
import org.nikitakapustkin.library.service.LibraryService;

import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        LibraryService service = new LibraryService(new InMemoryBookRepository());
        CommandParser parser = new CommandParser();
        CommandHandler handler = new CommandHandler(service);

        System.out.println("Библиотека. Команды: "
                + "ADD <название>;<автор>;<год> | REMOVE <id> | "
                + "LIST [title|author|year] | FIND <запрос> | STATS | EXIT");

        try (Scanner in = new Scanner(System.in)) {
            System.out.print("> ");
            while (!handler.shouldExit() && in.hasNextLine()) {
                String line = in.nextLine();
                CommandResult cmd = parser.parse(line);
                String out = handler.handle(cmd);
                System.out.println(out);
                if (!handler.shouldExit()) {
                    System.out.print("> ");
                }
            }
        }
    }
}
