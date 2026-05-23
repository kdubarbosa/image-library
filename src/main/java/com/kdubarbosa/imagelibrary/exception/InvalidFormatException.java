package com.kdubarbosa.imagelibrary.exception;

/**
 * Exceção lançada quando o formato da imagem não é suportado.
 */
public class InvalidFormatException extends RuntimeException {

    public InvalidFormatException(String message) {
        super(message);
    }

    public InvalidFormatException(String message, Throwable cause) {
        super(message, cause);
    }

}
