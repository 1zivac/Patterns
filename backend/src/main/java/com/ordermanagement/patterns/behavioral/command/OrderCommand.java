package com.ordermanagement.patterns.behavioral.command;

// PATTERN 15: Command - base command interface with undo support
public interface OrderCommand {
    void execute();
    void undo();
    String getCommandName();
}
