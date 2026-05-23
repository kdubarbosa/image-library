package com.kdubarbosa.imagelibrary.exception;

/**
 * Exceção lançada quando ocorrem problemas ao converter arquivos WSQ.
 */
public class WsqConversionException extends RuntimeException {

    public WsqConversionException(String message) {
        super(message);
    }

    public WsqConversionException(String message, Throwable cause) {
        super(message, cause);
    }

}
