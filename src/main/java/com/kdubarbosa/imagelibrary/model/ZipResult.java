package com.kdubarbosa.imagelibrary.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Representa o resultado de uma operação de compactação.
 * Suporta múltiplos arquivos ZIP quando há divisão por tamanho.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZipResult {

    /**
     * Nome do arquivo ZIP
     */
    private String name;

    /**
     * Conteúdo do arquivo ZIP em bytes
     */
    private byte[] content;

    /**
     * Tamanho do arquivo em bytes
     */
    private long size;

}
