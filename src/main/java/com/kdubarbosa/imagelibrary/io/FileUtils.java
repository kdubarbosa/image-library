package com.kdubarbosa.imagelibrary.io;

import lombok.experimental.UtilityClass;

/**
 * Classe utilitária para manipulação de nomes, extensões e tamanhos de arquivos.
 */
@UtilityClass
public class FileUtils {

    /**
     * Extrai a extensão do nome do arquivo.
     *
     * @param fileName Nome do arquivo
     * @return Extensão do arquivo sem o ponto
     */
    public String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * Remove a extensão do nome do arquivo.
     *
     * @param fileName Nome do arquivo
     * @return Nome sem extensão
     */
    public String removeExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return fileName;
        }
        return fileName.substring(0, fileName.lastIndexOf("."));
    }

    /**
     * Converte bytes para KB.
     *
     * @param bytes Tamanho em bytes
     * @return Tamanho em KB
     */
    public long bytesToKB(long bytes) {
        return bytes / 1024;
    }

    /**
     * Converte KB para bytes.
     *
     * @param kb Tamanho em KB
     * @return Tamanho em bytes
     */
    public long kbToBytes(long kb) {
        return kb * 1024;
    }

}