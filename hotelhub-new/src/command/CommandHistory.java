package command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import notification.AuditLog;
import exception.UndoNotAllowedException;

public final class CommandHistory {

    private final Deque<Command> undoStack =
        new ArrayDeque<>();

    private final Deque<Command> redoStack =
        new ArrayDeque<>();

    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {

        this.auditLog = Objects.requireNonNull(auditLog);
    }

    public void execute(Command command) {

        Objects.requireNonNull(command);

        command.execute();

        undoStack.push(command);
        redoStack.clear();

        auditLog.record(
            "EXECUTE: " + command.getClass().getSimpleName()
        );
    }

    public void undo() {

        if (undoStack.isEmpty()) {
            throw new UndoNotAllowedException(
                "Nothing to undo"
            );
        }

        Command command = undoStack.peek();

        try {

            command.undo();

            undoStack.pop();
            redoStack.push(command);

            auditLog.record(
                "UNDO: "
                + command.getClass().getSimpleName()
            );

        } catch (RuntimeException e) {

            auditLog.record(
                "UNDO REFUSED: " + e.getMessage()
            );

            throw e;
        }
    }

    public void redo() {

        if (redoStack.isEmpty()) {
            throw new UndoNotAllowedException(
                "Nothing to redo"
            );
        }

        Command command = redoStack.peek();

        command.execute();

        redoStack.pop();
        undoStack.push(command);

        auditLog.record(
            "REDO: " + command.getClass().getSimpleName()
        );
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
