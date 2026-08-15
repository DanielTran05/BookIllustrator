package dev.phu.gradion.book_illustrator.user.exception;

public class InvalidSessionException extends RuntimeException {

    public InvalidSessionException() {
        super("Invalid or expired session");
    }
}