package com.scraper.dataoxtesttask.exception;

public class HtmlParsingException extends RuntimeException {
    public HtmlParsingException(String message) { super(message); }
    public HtmlParsingException(String message, Throwable cause) { super(message, cause); }
}