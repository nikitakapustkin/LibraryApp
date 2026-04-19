package org.nikitakapustkin.library.cli;

import org.nikitakapustkin.library.service.SortKey;

public sealed interface CommandResult
        permits CommandResult.AddCmd,
        CommandResult.RemoveCmd,
        CommandResult.ListCmd,
        CommandResult.FindCmd,
        CommandResult.StatsCmd,
        CommandResult.ExitCmd,
        CommandResult.ErrorCmd {

    record AddCmd(String title, String author, int year) implements CommandResult {
    }

    record RemoveCmd(int id) implements CommandResult {
    }

    record ListCmd(SortKey keyOrNull) implements CommandResult {
    }

    record FindCmd(String query) implements CommandResult {
    }

    record StatsCmd() implements CommandResult {
    }

    record ExitCmd() implements CommandResult {
    }

    record ErrorCmd(String message) implements CommandResult {
    }
}
