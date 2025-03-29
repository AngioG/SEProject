package be.uantwerpen.fti.se.backend.exceptions;

public class InsufficientCoinsException extends Exception{
    public InsufficientCoinsException() {
        super("Not enough imagine coin balance");
    }
}
