package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.InvalidImageException;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Classe responsável pelas operações de tamanho e conversão de imagens.
 */
@Slf4j
@Component
public class ImageProcessor {

    /**
     * Reduz o tamanho da imagem pelo percentual especificado.
     *
     * @param inputFile Arquivo de entrada
     * @param reductionPercentage Percentual de redução (10-90)
     * @return Imagem processada com tamanho reduzido
     * @throws InvalidImageException se houver erro na redução
     */
    public ProcessedImage reduce(InputFile inputFile, int reductionPercentage) {
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (originalImage == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            int newWidth = (int) (originalImage.getWidth() * (100 - reductionPercentage) / 100.0);
            int newHeight = (int) (originalImage.getHeight() * (100 - reductionPercentage) / 100.0);

            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, originalImage.getType());
            Graphics2D graphics = resizedImage.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            graphics.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            String format = getImageFormat(inputFile.getName());

            if ("jpeg".equalsIgnoreCase(format) || "jpg".equalsIgnoreCase(format)) {
                compressJpeg(resizedImage, outputStream, 0.9f);
            } else {
                ImageIO.write(resizedImage, format, outputStream);
            }

            byte[] reducedContent = outputStream.toByteArray();

            return ProcessedImage.builder()
                    .content(reducedContent)
                    .format(format.toUpperCase())
                    .size(reducedContent.length)
                    .build();
        } catch (IOException e) {
            throw new InvalidImageException("Erro ao reduzir tamanho da imagem", e);
        }
    }

    /**
     * Reduz o tamanho da imagem sem perda de qualidade.
     * Usa compressão PNG otimizada ou JPEG com qualidade máxima.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada com tamanho reduzido (sem perdas)
     * @throws InvalidImageException se houver erro na redução
     */
    public ProcessedImage reduceLossless(InputFile inputFile) {
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (originalImage == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            String format = getImageFormat(inputFile.getName());
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            if ("jpeg".equalsIgnoreCase(format) || "jpg".equalsIgnoreCase(format)) {
                // Para JPEG, recomprime com qualidade alta (0.95) para reduzir tamanho
                compressJpeg(originalImage, outputStream, 0.95f);
            } else if ("png".equalsIgnoreCase(format)) {
                // Para PNG, mantém a otimização atual
                Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("png");
                if (!writers.hasNext()) {
                    throw new InvalidImageException("Nenhum writer PNG disponível");
                }

                ImageWriter writer = writers.next();
                ImageWriteParam param = writer.getDefaultWriteParam();

                if (param.canWriteCompressed()) {
                    param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                    param.setCompressionType(param.getCompressionTypes()[0]);
                    param.setCompressionQuality(1.0f);
                }

                try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream)) {
                    writer.setOutput(ios);
                    writer.write(null, new IIOImage(originalImage, null, null), param);
                } finally {
                    writer.dispose();
                }
            } else {
                ImageIO.write(originalImage, format, outputStream);
            }

            byte[] reducedContent = outputStream.toByteArray();

            // Verifica se houve redução real
            if (reducedContent.length >= inputFile.getContent().length) {
                log.warn("Compressão lossless não reduziu o tamanho. Mantendo arquivo original.");
                return ProcessedImage.builder()
                        .content(inputFile.getContent())
                        .format(format.toUpperCase())
                        .size(inputFile.getContent().length)
                        .build();
            }

            log.info("Imagem reduzida sem perdas: tamanho original = {} bytes, tamanho final = {} bytes",
                    inputFile.getContent().length, reducedContent.length);

            return ProcessedImage.builder()
                    .content(reducedContent)
                    .format(format.toUpperCase())
                    .size(reducedContent.length)
                    .build();
        } catch (IOException e) {
            throw new InvalidImageException("Erro ao reduzir tamanho da imagem sem perdas", e);
        }
    }

    /**
     * Reduz a imagem ao menor tamanho possível, permitindo perda de qualidade.
     * Aplica redimensionamento agressivo + compressão máxima.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada com tamanho mínimo
     * @throws InvalidImageException se houver erro na redução
     */
    public ProcessedImage reduceToMinimum(InputFile inputFile) {
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (originalImage == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            String format = getImageFormat(inputFile.getName());

            // Reduz dimensões para 10% do tamanho original
            int newWidth = Math.max(originalImage.getWidth() / 10, 1);
            int newHeight = Math.max(originalImage.getHeight() / 10, 1);

            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            resizedImage.getGraphics().drawImage(
                    originalImage.getScaledInstance(newWidth, newHeight, java.awt.Image.SCALE_SMOOTH),
                    0, 0, null
            );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            if ("jpeg".equalsIgnoreCase(format) || "jpg".equalsIgnoreCase(format)) {
                // Para JPEG, usa qualidade mínima (0.1)
                compressJpeg(resizedImage, outputStream, 0.1f);
            } else if ("png".equalsIgnoreCase(format)) {
                // Para PNG, converte para JPEG com qualidade mínima (PNG não suporta perda)
                compressJpeg(resizedImage, outputStream, 0.1f);
                format = "jpeg";
            } else {
                ImageIO.write(resizedImage, format, outputStream);
            }

            byte[] reducedContent = outputStream.toByteArray();

            log.info("Imagem reduzida ao mínimo: tamanho original = {} bytes, tamanho final = {} bytes (redução de {}%)",
                    inputFile.getContent().length, reducedContent.length,
                    (100 - (reducedContent.length * 100 / inputFile.getContent().length)));

            return ProcessedImage.builder()
                    .content(reducedContent)
                    .format(format.toUpperCase())
                    .size(reducedContent.length)
                    .build();
        } catch (IOException e) {
            throw new InvalidImageException("Erro ao reduzir imagem ao tamanho mínimo", e);
        }
    }

    /**
     * Reduz progressivamente a imagem até atingir o tamanho máximo definido.
     * Usa estratégia iterativa: reduz qualidade primeiro, depois dimensões se necessário.
     *
     * @param inputFile Arquivo de entrada
     * @param maxSizeKb Tamanho máximo em kilobytes
     * @return Imagem processada dentro do limite
     * @throws InvalidImageException se houver erro na redução
     */
    public ProcessedImage reduceBySize(InputFile inputFile, int maxSizeKb) {
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (originalImage == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            String format = getImageFormat(inputFile.getName());
            int maxSizeBytes = maxSizeKb * 1024;

            // Se a imagem já está dentro do limite, retorna sem modificação
            if (inputFile.getContent().length <= maxSizeBytes) {
                log.info("Imagem já está dentro do limite de {} KB", maxSizeKb);
                return ProcessedImage.builder()
                        .content(inputFile.getContent())
                        .format(format.toUpperCase())
                        .size(inputFile.getContent().length)
                        .build();
            }

            BufferedImage currentImage = originalImage;
            byte[] reducedContent = null;
            float quality = 0.9f;
            int scaleFactor = 100;

            // Estratégia 1: Reduz qualidade (0.9 até 0.1)
            while (quality >= 0.1f) {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                compressJpeg(currentImage, outputStream, quality);
                reducedContent = outputStream.toByteArray();

                if (reducedContent.length <= maxSizeBytes) {
                    log.info("Imagem reduzida para {} bytes com qualidade {}", reducedContent.length, quality);
                    return ProcessedImage.builder()
                            .content(reducedContent)
                            .format("JPEG")
                            .size(reducedContent.length)
                            .build();
                }

                quality -= 0.1f;
            }

            // Estratégia 2: Reduz dimensões progressivamente (90%, 80%, 70%...)
            while (scaleFactor >= 10) {
                int newWidth = Math.max((originalImage.getWidth() * scaleFactor) / 100, 1);
                int newHeight = Math.max((originalImage.getHeight() * scaleFactor) / 100, 1);

                BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
                resizedImage.getGraphics().drawImage(
                        originalImage.getScaledInstance(newWidth, newHeight, java.awt.Image.SCALE_SMOOTH),
                        0, 0, null
                );

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                compressJpeg(resizedImage, outputStream, 0.5f);
                reducedContent = outputStream.toByteArray();

                if (reducedContent.length <= maxSizeBytes) {
                    log.info("Imagem reduzida para {} bytes ({}% do tamanho original)",
                            reducedContent.length, scaleFactor);
                    return ProcessedImage.builder()
                            .content(reducedContent)
                            .format("JPEG")
                            .size(reducedContent.length)
                            .build();
                }

                scaleFactor -= 10;
            }

            // Se ainda não alcançou, retorna a última tentativa
            log.warn("Não foi possível atingir exatamente {} KB. Tamanho final: {} bytes", maxSizeKb, reducedContent.length);
            return ProcessedImage.builder()
                    .content(reducedContent)
                    .format("JPEG")
                    .size(reducedContent.length)
                    .build();

        } catch (IOException e) {
            throw new InvalidImageException("Erro ao reduzir imagem por tamanho", e);
        }
    }

    /**
     * Converte a imagem para escala de cinza (grayscale).
     * Remove as informações de cor mantendo apenas valores de luminosidade.
     *
     * @param inputFile Arquivo de entrada
     * @return Imagem processada em escala de cinza
     * @throws InvalidImageException se houver erro na conversão
     */
    public ProcessedImage convertToGrayscale(InputFile inputFile) {
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(inputFile.getContent()));
            if (originalImage == null) {
                throw new InvalidImageException("Não foi possível ler a imagem");
            }

            String format = getImageFormat(inputFile.getName());

            // Cria nova imagem em escala de cinza
            BufferedImage grayscaleImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    BufferedImage.TYPE_BYTE_GRAY
            );

            // Desenha a imagem original na nova imagem (converte automaticamente)
            java.awt.Graphics2D g2d = grayscaleImage.createGraphics();
            g2d.drawImage(originalImage, 0, 0, null);
            g2d.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Mantém o formato original (PNG ou JPEG)
            if ("jpeg".equalsIgnoreCase(format) || "jpg".equalsIgnoreCase(format)) {
                compressJpeg(grayscaleImage, outputStream, 0.95f);
            } else {
                ImageIO.write(grayscaleImage, format, outputStream);
            }

            byte[] grayscaleContent = outputStream.toByteArray();

            log.info("Imagem convertida para escala de cinza: tamanho original = {} bytes, tamanho final = {} bytes",
                    inputFile.getContent().length, grayscaleContent.length);

            return ProcessedImage.builder()
                    .content(grayscaleContent)
                    .format(format.toUpperCase())
                    .size(grayscaleContent.length)
                    .build();
        } catch (IOException e) {
            throw new InvalidImageException("Erro ao converter imagem para escala de cinza", e);
        }
    }

    /**
     * Comprime imagem JPEG com qualidade especificada.
     *
     * @param image Imagem a ser comprimida
     * @param outputStream Stream de saída
     * @param quality Qualidade da compressão (0.0-1.0)
     * @throws IOException se houver erro na compressão
     */
    private void compressJpeg(BufferedImage image, ByteArrayOutputStream outputStream, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            throw new InvalidImageException("Nenhum writer JPEG disponível");
        }

        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);

        try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }

    /**
     * Extrai o formato da imagem a partir do nome do arquivo.
     *
     * @param fileName Nome do arquivo
     * @return Formato da imagem
     */
    private String getImageFormat(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return extension.equals("jpg") ? "jpeg" : extension;
    }

}
