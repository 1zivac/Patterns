package com.ordermanagement.patterns.behavioral.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

// PATTERN 15: Command - invoker with history and undo
public class OrderCommandInvoker {

    private final Deque<OrderCommand> history = new ArrayDeque<>();

    public void executeCommand(OrderCommand command) {
        command.execute();
        history.push(command);
        System.out.println("Executed: " + command.getCommandName());
    }

    public void undoLast() {
        if (history.isEmpty()) {
            System.out.println("Nothing to undo");
            return;
        }
        OrderCommand last = history.pop();
        last.undo();
        System.out.println("Undone: " + last.getCommandName());
    }

    public List<String> getHistory() {
        return history.stream()
                .map(OrderCommand::getCommandName)
                .collect(Collectors.toList());
    }
}
