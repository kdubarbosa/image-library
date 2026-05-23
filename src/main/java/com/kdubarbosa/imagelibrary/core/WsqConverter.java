package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.WsqConversionException;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import lombok.extern.slf4j.Slf4j;
import org.jnbis.api.Jnbis;
import org.jnbis.api.model.Bitmap;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Classe responsável pela conversão de arquivos WSQ para JPEG.
 * Utiliza a biblioteca JNBIS (Java NIST Biometric Image Software) para decodificação de imagens WSQ.
 */
@Slf4j
@Component
public class WsqConverter {

    /**
     * Converte arquivo WSQ para JPEG.
     *
     * @param inputFile Arquivo WSQ de entrada
     * @return Imagem processada em formato JPEG
     * @throws WsqConversionException se houver erro na conversão
     */
    public ProcessedImage wsqToJpeg(InputFile inputFile) {
        log.debug("Iniciando conversão WSQ -> JPEG para arquivo: {}", inputFile.getName());

        try {
            BufferedImage image = decodeWsq(inputFile.getContent());

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "JPEG", outputStream);
            byte[] jpegContent = outputStream.toByteArray();

            log.info("Conversão WSQ -> JPEG concluída. Tamanho original: {} bytes, Tamanho JPEG: {} bytes",
                    inputFile.getContent().length, jpegContent.length);

            return ProcessedImage.builder()
                    .content(jpegContent)
                    .format("JPEG")
                    .size(jpegContent.length)
                    .build();

        } catch (IOException e) {
            log.error("Erro ao converter WSQ para JPEG: {}", e.getMessage(), e);
            throw new WsqConversionException("Erro ao converter WSQ para JPEG: " + e.getMessage(), e);
        }
    }

    /**
     * Decodifica conteúdo WSQ para BufferedImage utilizando JNBIS.
     *
     * @param wsqContent Conteúdo WSQ em bytes
     * @return Imagem decodificada
     * @throws IOException se houver erro na decodificação
     */
    private BufferedImage decodeWsq(byte[] wsqContent) throws IOException {
        try {
            log.debug("Decodificando arquivo WSQ com {} bytes", wsqContent.length);

            // Decodifica WSQ usando JNBIS
            Bitmap bitmap = Jnbis.wsq().decode(wsqContent).asBitmap();

            // Extrai dimensões e pixels do bitmap
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            byte[] pixels = bitmap.getPixels();

            log.debug("WSQ decodificado: {}x{} pixels", width, height);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

            // Preenche a imagem com os pixels decodificados
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pixelValue = pixels[y * width + x] & 0xFF;
                    int rgb = (pixelValue << 16) | (pixelValue << 8) | pixelValue;
                    image.setRGB(x, y, rgb);
                }
            }

            return image;

        } catch (Exception e) {
            log.error("Erro ao decodificar WSQ: {}", e.getMessage(), e);
            throw new IOException("Falha ao decodificar arquivo WSQ: " + e.getMessage(), e);
        }
    }

}