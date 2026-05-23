package com.kdubarbosa.imagelibrary.exception;

/**
 * Exceção lançada quando o arquivo não é uma imagem válida.
 */
public class InvalidImageException extends RuntimeException {

    public InvalidImageException(String message) {
        super(message);
    }

    public InvalidImageException(String message, Throwable cause) {
        super(message, cause);
    }

}
