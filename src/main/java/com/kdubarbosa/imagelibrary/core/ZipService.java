package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.CompressionException;
import com.kdubarbosa.imagelibrary.io.FileValidator;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ZipResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Serviço para compactação e descompactação de arquivos ZIP.
 */
@Slf4j
@Component
public class ZipService {

    /**
     * Compacta múltiplos arquivos em um ou mais arquivos ZIP.
     * Divide em múltiplos ZIPs se exceder o tamanho máximo.
     *
     * @param files Lista de arquivos de entrada
     * @param zipName Nome do arquivo ZIP de saída
     * @param maxSizeInBytes Tamanho máximo de cada arquivo ZIP
     * @return Lista de arquivos ZIP gerados
     * @throws CompressionException se houver erro na compactação
     */
    public List<ZipResult> compress(List<InputFile> files, String zipName, long maxSizeInBytes) {
        log.info("Compactando {} arquivos em ZIP com tamanho máximo de {} bytes", files.size(), maxSizeInBytes);

        if (files == null || files.isEmpty()) {
            throw new CompressionException("Lista de arquivos vazia");
        }

        if (maxSizeInBytes <= 0) {
            throw new CompressionException("Tamanho máximo deve ser maior que zero");
        }

        List<ZipResult> results = new ArrayList<>();
        List<InputFile> currentBatch = new ArrayList<>();
        int partNumber = 1;

        try {
            for (InputFile file : files) {
                FileValidator.validateContent(file.getContent());

                currentBatch.add(file);

                // Tenta criar o ZIP com o batch atual
                byte[] zipContent = createZip(currentBatch);

                // Se exceder o tamanho máximo, remove o último arquivo e cria o ZIP
                if (zipContent.length > maxSizeInBytes) {
                    if (currentBatch.size() == 1) {
                        // Se um único arquivo excede o limite, cria mesmo assim
                        log.warn("Arquivo {} excede o limite de {} bytes. Criando ZIP mesmo assim.",
                                file.getName(), maxSizeInBytes);
                        results.add(createZipResult(zipName, partNumber++, zipContent));
                        currentBatch.clear();
                    } else {
                        // Remove o último arquivo e cria o ZIP com os anteriores
                        currentBatch.remove(currentBatch.size() - 1);
                        zipContent = createZip(currentBatch);
                        results.add(createZipResult(zipName, partNumber++, zipContent));

                        // Inicia novo batch com o arquivo que foi removido
                        currentBatch.clear();
                        currentBatch.add(file);
                    }
                }
            }

            // Cria o último ZIP com os arquivos restantes
            if (!currentBatch.isEmpty()) {
                byte[] zipContent = createZip(currentBatch);
                results.add(createZipResult(zipName, partNumber, zipContent));
            }

            log.info("Compactação concluída: {} arquivo(s) dividido(s) em {} ZIP(s)",
                    files.size(), results.size());

            return results;

        } catch (IOException e) {
            throw new CompressionException("Erro ao compactar arquivos", e);
        }
    }

    /**
     * Cria um arquivo ZIP a partir de uma lista de arquivos.
     *
     * @param files Lista de arquivos
     * @return Conteúdo do arquivo ZIP em bytes
     * @throws IOException se houver erro na criação
     */
    private byte[] createZip(List<InputFile> files) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.setLevel(9); // Compressão máxima

            for (InputFile file : files) {
                ZipEntry entry = new ZipEntry(file.getName());
                zos.putNextEntry(entry);
                zos.write(file.getContent());
                zos.closeEntry();
            }

            zos.finish();
        }

        return baos.toByteArray();
    }

    /**
     * Cria um objeto ZipResult com o nome adequado.
     *
     * @param baseName Nome base do arquivo
     * @param partNumber Número da parte
     * @param content Conteúdo do ZIP
     * @return Objeto ZipResult
     */
    private ZipResult createZipResult(String baseName, int partNumber, byte[] content) {
        String fileName = partNumber == 1
                ? baseName + ".zip"
                : baseName + "_part" + partNumber + ".zip";

        return ZipResult.builder()
                .name(fileName)
                .content(content)
                .size(content.length)
                .build();
    }

    /**
     * Descompacta um arquivo ZIP.
     *
     * @param zipContent Conteúdo do arquivo ZIP
     * @return Lista de arquivos descompactados
     * @throws CompressionException se houver erro na descompactação
     */
    public List<InputFile> decompress(byte[] zipContent) {
        log.info("Descompactando arquivo ZIP");

        List<InputFile> files = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipContent))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096]; // Buffer maior para melhor performance
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }

                    files.add(InputFile.builder()
                            .name(entry.getName())
                            .content(baos.toByteArray())
                            .build());

                    log.debug("Arquivo extraído: {} ({} bytes)", entry.getName(), baos.size());
                }
                zis.closeEntry();
            }

            log.info("Descompactação concluída: {} arquivo(s) extraído(s)", files.size());

        } catch (IOException e) {
            throw new CompressionException("Erro ao descompactar arquivo ZIP", e);
        }

        return files;
    }

}
