package com.kdubarbosa.imagelibrary.exception;

/**
 * Exceção lançada quando ocorrem problemas durante compactação ou descompactação.
 */
public class CompressionException extends RuntimeException {

    public CompressionException(String message) {
        super(message);
    }

    public CompressionException(String message, Throwable cause) {
        super(message, cause);
    }

}
