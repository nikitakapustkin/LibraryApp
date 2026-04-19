package org.nikitakapustkin.library.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.nikitakapustkin.library.service.SortKey;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    @DisplayName("ADD с корректными данными возвращает AddCmd")
    void add_validLine_returnsAddCmd() {
        CommandResult r = parser.parse("ADD Название;Автор;2000");
        assertInstanceOf(CommandResult.AddCmd.class, r);
        CommandResult.AddCmd a = (CommandResult.AddCmd) r;
        assertEquals("Название", a.title());
        assertEquals("Автор", a.author());
        assertEquals(2000, a.year());
    }

    @Test
    @DisplayName("ADD с неверным числом полей возвращает ошибку")
    void add_wrongFieldCount_error() {
        CommandResult r = parser.parse("ADD Название;Автор");
        assertInstanceOf(CommandResult.ErrorCmd.class, r);
        assertTrue(((CommandResult.ErrorCmd) r).message().contains("3 поля"));
    }

    @Test
    @DisplayName("ADD с нечисловым годом возвращает ошибку")
    void add_nonIntegerYear_error() {
        CommandResult r = parser.parse("ADD X;Y;abc");
        assertInstanceOf(CommandResult.ErrorCmd.class, r);
        assertTrue(((CommandResult.ErrorCmd) r).message().contains("целым числом"));
    }

    @Test
    @DisplayName("REMOVE с числовым id возвращает RemoveCmd, с нечисловым - ошибку")
    void remove_validId_and_invalidId() {
        assertInstanceOf(CommandResult.RemoveCmd.class, parser.parse("REMOVE 42"));
        assertInstanceOf(CommandResult.ErrorCmd.class, parser.parse("REMOVE abc"));
    }

    @Test
    @DisplayName("LIST возвращает корректный ключ сортировки или ошибку")
    void list_variants() {
        assertNull(((CommandResult.ListCmd) parser.parse("LIST")).keyOrNull());
        assertEquals(SortKey.TITLE, ((CommandResult.ListCmd) parser.parse("LIST title")).keyOrNull());
        assertEquals(SortKey.AUTHOR, ((CommandResult.ListCmd) parser.parse("LIST author")).keyOrNull());
        assertEquals(SortKey.YEAR, ((CommandResult.ListCmd) parser.parse("LIST year")).keyOrNull());
        assertInstanceOf(CommandResult.ErrorCmd.class, parser.parse("LIST foo"));
    }

    @Test
    @DisplayName("FIND без аргумента возвращает ошибку, с аргументом - FindCmd")
    void find_requiresQuery() {
        assertInstanceOf(CommandResult.ErrorCmd.class, parser.parse("FIND"));
        CommandResult r = parser.parse("FIND java");
        assertInstanceOf(CommandResult.FindCmd.class, r);
        assertEquals("java", ((CommandResult.FindCmd) r).query());
    }

    @Test
    @DisplayName("пустая команда возвращают ошибку")
    void blankCommand_produceErrors() {
        assertInstanceOf(CommandResult.ErrorCmd.class, parser.parse(""));
        assertInstanceOf(CommandResult.ErrorCmd.class, parser.parse("   "));
        CommandResult r = parser.parse("FOO");
        assertInstanceOf(CommandResult.ErrorCmd.class, r);
        assertTrue(((CommandResult.ErrorCmd) r).message().contains("Неизвестная"));
    }
}
