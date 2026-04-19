package org.nikitakapustkin.library.cli;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.nikitakapustkin.library.repository.InMemoryBookRepository;
import org.nikitakapustkin.library.service.LibraryService;

import static org.junit.jupiter.api.Assertions.*;

class CommandHandlerTest {

    private CommandHandler handler;

    @BeforeEach
    void setUp() {
        LibraryService service = new LibraryService(new InMemoryBookRepository());
        handler = new CommandHandler(service);
    }

    @Test
    @DisplayName("ADD возвращает строку с префиксом «Добавлено:»")
    void add_returnsAddedPrefix() {
        String out = handler.handle(new CommandResult.AddCmd("Название", "Автор", 2000));
        assertTrue(out.startsWith("Добавлено:"), out);
    }

    @Test
    @DisplayName("ErrorCmd форматируется с префиксом «Ошибка:»")
    void errorCmd_isFormattedAsError() {
        String out = handler.handle(new CommandResult.ErrorCmd("плохой синтаксис"));
        assertEquals("Ошибка: плохой синтаксис", out);
    }

    @Test
    @DisplayName("EXIT устанавливает флаг выхода и возвращает прощание")
    void exitCmd_flipsShouldExit() {
        assertFalse(handler.shouldExit());
        String out = handler.handle(new CommandResult.ExitCmd());
        assertTrue(handler.shouldExit());
        assertEquals("До свидания.", out);
    }
}
