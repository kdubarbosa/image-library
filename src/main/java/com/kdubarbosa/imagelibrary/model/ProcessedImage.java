package com.kdubarbosa.imagelibrary.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa uma imagem processada pela biblioteca.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedImage {

    /**
     * Conteúdo da imagem em bytes
     */
    private byte[] content;

    /**
     * Formato da imagem (PNG, JPEG, etc)
     */
    private String format;

    /**
     * Tamanho da imagem em bytes
     */
    private long size;

}
