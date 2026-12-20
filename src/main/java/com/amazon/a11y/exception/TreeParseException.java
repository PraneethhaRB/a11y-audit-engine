package com.amazon.a11y.exception;

public class TreeParseException extends RuntimeException{
    public TreeParseException(String message,Throwable cause)
    {
        super(message,cause);
    }
    public TreeParseException(String message)
    {
        super(message);
    }
}
