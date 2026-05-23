package com.kdubarbosa.imagelibrary.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa um arquivo de entrada recebido pela biblioteca.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InputFile {

    /**
     * Nome do arquivo incluindo extensão
     */
    private String name;

    /**
     * Conteúdo do arquivo em bytes
     */
    private byte[] content;

}
