package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.InvalidImageException;
import com.kdubarbosa.imagelibrary.io.FileUtils;
import com.kdubarbosa.imagelibrary.io.FileValidator;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import com.kdubarbosa.imagelibrary.model.ZipResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Serviço principal para processamento de imagens.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImageService {

    private final ImageProcessor imageProcessor;
    private final WsqConverter wsqConverter;
    private final ZipService zipService;

    /**
     * Converte uma imagem para o formato especificado.
     *
     * @param inputFile Arquivo de entrada
     * @param targetFormat Formato de destino (PNG, JPEG, etc)
     * @return Imagem processada no novo formato
     * @throws InvalidImageException se houver erro na conversão
     */
    public ProcessedImage convertFormat(InputFile inputFile, String targetFormat) {
        log.info("Convertendo imagem {} para formato {}", inputFile.getName(), targetFormat);

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormat(targetFormat);

        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (image == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, targetFormat.toUpperCase(), outputStream);
            byte[] convertedContent = outputStream.toByteArray();

            return ProcessedImage.builder()
                    .content(convertedContent)
                    .format(targetFormat.toUpperCase())
                    .size(convertedContent.length)
                    .build();
        } catch (IOException e) {
            throw new InvalidImageException("Erro ao converter formato da imagem", e);
        }
    }

    /**
     * Reduz o tamanho da imagem sem perda de qualidade.
     * Usa compressão PNG lossless ou otimização JPEG sem degradação visual.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada com tamanho reduzido (sem perdas)
     */
    public ProcessedImage reduceSizeLossless(InputFile inputFile) {
        log.info("Reduzindo tamanho da imagem {} sem perdas", inputFile.getName());

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormatPngAndJpeg(FileUtils.getExtension(inputFile.getName()));

        return imageProcessor.reduceLossless(inputFile);
    }

    /**
     * Reduz a imagem ao menor tamanho possível, permitindo perda de qualidade.
     * Usa compressão agressiva e qualidade mínima aceitável.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada com tamanho mínimo (com perdas)
     */
    public ProcessedImage reduceToMinimumSize(InputFile inputFile) {
        log.info("Reduzindo imagem {} ao menor tamanho possível (com perdas)", inputFile.getName());

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormatPngAndJpeg(FileUtils.getExtension(inputFile.getName()));

        return imageProcessor.reduceToMinimum(inputFile);
    }

    /**
     * Reduz a imagem progressivamente até atingir o tamanho máximo definido (em KB).
     * Aplica compressão iterativa com perda de qualidade até alcançar o objetivo.
     *
     * @param inputFile Arquivo de entrada
     * @param maxSizeKb Tamanho máximo em kilobytes
     * @return Imagem processada dentro do limite de tamanho
     */
    public ProcessedImage reduceByMaxSize(InputFile inputFile, int maxSizeKb) {
        log.info("Reduzindo imagem {} para no máximo {} KB", inputFile.getName(), maxSizeKb);

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormatPngAndJpeg(FileUtils.getExtension(inputFile.getName()));

        if (maxSizeKb <= 0) {
            throw new IllegalArgumentException("Tamanho máximo deve ser maior que zero");
        }

        return imageProcessor.reduceBySize(inputFile, maxSizeKb);
    }

    /**
     * Converte a imagem para escala de cinza (grayscale).
     * Remove todas as informações de cor, mantendo apenas luminosidade.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada em escala de cinza
     */
    public ProcessedImage convertToGrayscale(InputFile inputFile) {
        log.info("Convertendo imagem {} para escala de cinza", inputFile.getName());

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormatPngAndJpeg(FileUtils.getExtension(inputFile.getName()));

        return imageProcessor.convertToGrayscale(inputFile);
    }


    /**
     * Compacta uma lista de arquivos em formato ZIP.
     * Divide em múltiplos arquivos se exceder o tamanho máximo.
     *
     * @param files Lista de arquivos a compactar
     * @param zipBaseName Nome base do arquivo ZIP (sem extensão)
     * @param maxSizeBytes Tamanho máximo em bytes por arquivo ZIP
     * @return Lista de arquivos ZIP gerados
     */
    public List<ZipResult> compressFiles(List<InputFile> files, String zipBaseName, long maxSizeBytes) {
        log.info("Compactando {} arquivo(s) em ZIP com tamanho máximo de {} bytes",
                files.size(), maxSizeBytes);

        if (files.isEmpty()) {
            throw new IllegalArgumentException("Lista de arquivos não pode ser vazia");
        }

        files.forEach(file -> FileValidator.validateContent(file.getContent()));

        return zipService.compress(files, zipBaseName, maxSizeBytes);
    }

    /**
     * Descompacta arquivos ZIP, restaurando o conteúdo original.
     *
     * @param zipContent Conteúdo do arquivo ZIP
     * @return Lista de arquivos descompactados
     */
    public List<InputFile> decompressFiles(byte[] zipContent) {
        log.info("Descompactando arquivo ZIP");

        FileValidator.validateContent(zipContent);

        return zipService.decompress(zipContent);
    }

    /**
     * Reduz o tamanho de uma imagem pelo percentual especificado.
     *
     * @param inputFile Arquivo de entrada
     * @param reductionPercentage Percentual de redução (10-90)
     * @return Imagem processada com tamanho reduzido
     */
    public ProcessedImage reduceSize(InputFile inputFile, int reductionPercentage) {
        log.info("Reduzindo tamanho da imagem {} em {}%", inputFile.getName(), reductionPercentage);

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateReductionPercentage(reductionPercentage);

        return imageProcessor.reduce(inputFile, reductionPercentage);
    }

    /**
     * Converte arquivo WSQ para JPEG.
     *
     * @param inputFile Arquivo WSQ de entrada
     * @return Imagem processada em formato JPEG
     */
    public ProcessedImage convertWsqToJpeg(InputFile inputFile) {
        log.info("Convertendo arquivo WSQ {} para JPEG", inputFile.getName());

        FileValidator.validateContent(inputFile.getContent());
        FileValidator.validateFormatWsq(FileUtils.getExtension(inputFile.getName()));

        return wsqConverter.wsqToJpeg(inputFile);
    }

}
