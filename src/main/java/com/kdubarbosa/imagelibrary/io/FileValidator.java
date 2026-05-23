package com.kdubarbosa.imagelibrary.io;

import com.kdubarbosa.imagelibrary.exception.InvalidFormatException;
import com.kdubarbosa.imagelibrary.exception.InvalidImageException;

import java.util.Arrays;
import java.util.List;

import lombok.experimental.UtilityClass;

/**
 * Classe utilitária para validação de arquivos e formatos.
 */
@UtilityClass
public class FileValidator {

    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("png", "jpg", "jpeg", "wsq");
    private static final List<String> SUPPORTED_FORMATS_PNG_JPEG = Arrays.asList("png", "jpg", "jpeg");
    private static final String WSQ_FORMAT = "wsq";
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB

    /**
     * Valida se o formato do arquivo é suportado.
     *
     * @param format Formato do arquivo
     * @throws InvalidFormatException se o formato não for suportado
     */
    public void validateFormat(String format) {
        if (format == null || !SUPPORTED_FORMATS.contains(format.toLowerCase())) {
            throw new InvalidFormatException("Formato não suportado: " + format);
        }
    }

    /**
     * Valida se o formato do arquivo é suportado.
     *
     * @param format Formato do arquivo
     * @throws InvalidFormatException se o formato não for suportado
     */
    public void validateFormatPngAndJpeg(String format) {
        if (format == null || !SUPPORTED_FORMATS_PNG_JPEG.contains(format.toLowerCase())) {
            throw new InvalidFormatException("Formato não suportado: " + format);
        }
    }

    /**
     * Valida se o formato do arquivo é wsq.
     *
     * @param format Formato do arquivo
     * @throws InvalidFormatException se o formato não for suportado
     */
    public void validateFormatWsq(String format) {
        if (!WSQ_FORMAT.equalsIgnoreCase(format)) {
            throw new InvalidFormatException("Formato não suportado: " + format);
        }
    }

    /**
     * Valida se o arquivo tem conteúdo válido.
     *
     * @param content Conteúdo do arquivo em bytes
     * @throws InvalidImageException se o conteúdo for inválido
     */
    public void validateContent(byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidImageException("Conteúdo do arquivo inválido ou vazio");
        }
    }

    /**
     * Valida o tamanho do arquivo.
     *
     * @param size Tamanho em bytes
     * @throws InvalidImageException se o tamanho exceder o limite
     */
    public void validateSize(long size) {
        if (size > MAX_FILE_SIZE) {
            throw new InvalidImageException("Arquivo excede o tamanho máximo permitido");
        }
    }

    /**
     * Valida o percentual de redução.
     *
     * @param percentage Percentual de redução
     * @throws IllegalArgumentException se o percentual estiver fora do intervalo 10-90
     */
    public void validateReductionPercentage(int percentage) {
        if (percentage < 10 || percentage > 90) {
            throw new IllegalArgumentException("Percentual deve estar entre 10 e 90");
        }
    }

}
