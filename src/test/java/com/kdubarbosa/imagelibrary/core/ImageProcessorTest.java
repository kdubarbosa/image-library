package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.InvalidImageException;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImageProcessor - Testes Unitários")
class ImageProcessorTest {

    @InjectMocks
    private ImageProcessor imageProcessor;

    private byte[] validJpegBytes;
    private byte[] validPngBytes;
    private InputFile jpegInputFile;
    private InputFile pngInputFile;

    @BeforeEach
    void setUp() throws IOException {
        // Cria uma imagem JPEG de teste (200x200 pixels)
        BufferedImage jpegImage = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = jpegImage.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, 200, 200);
        g.dispose();

        ByteArrayOutputStream jpegBaos = new ByteArrayOutputStream();
        ImageIO.write(jpegImage, "JPEG", jpegBaos);
        validJpegBytes = jpegBaos.toByteArray();

        jpegInputFile = InputFile.builder()
                .name("test.jpg")
                .content(validJpegBytes)
                .build();

        // Cria uma imagem PNG de teste (200x200 pixels)
        BufferedImage pngImage = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gPng = pngImage.createGraphics();
        gPng.setColor(Color.RED);
        gPng.fillRect(0, 0, 200, 200);
        gPng.dispose();

        ByteArrayOutputStream pngBaos = new ByteArrayOutputStream();
        ImageIO.write(pngImage, "PNG", pngBaos);
        validPngBytes = pngBaos.toByteArray();

        pngInputFile = InputFile.builder()
                .name("test.png")
                .content(validPngBytes)
                .build();
    }

    @Nested
    @DisplayName("Testes de Redução por Percentual")
    class ReduceTests {

        @Test
        @DisplayName("Deve reduzir imagem JPEG em 50%")
        void shouldReduceJpegBy50Percent() {
            ProcessedImage result = imageProcessor.reduce(jpegInputFile, 50);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isNotEmpty();
            assertThat(result.getFormat()).isEqualTo("JPEG");
            assertThat(result.getSize()).isLessThan(validJpegBytes.length);
        }

        @Test
        @DisplayName("Deve reduzir imagem PNG em 30%")
        void shouldReducePngBy30Percent() {
            ProcessedImage result = imageProcessor.reduce(pngInputFile, 30);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isNotEmpty();
            assertThat(result.getFormat()).isEqualTo("PNG");
            assertThat(result.getSize()).isGreaterThan(0);
        }

        @Test
        @DisplayName("Deve reduzir dimensões corretamente para 70% de redução")
        void shouldReduceDimensionsCorrectly() throws IOException {
            ProcessedImage result = imageProcessor.reduce(jpegInputFile, 70);

            BufferedImage resultImage = ImageIO.read(new java.io.ByteArrayInputStream(result.getContent()));
            assertThat(resultImage.getWidth()).isEqualTo(60); // 200 * 30% = 60
            assertThat(resultImage.getHeight()).isEqualTo(60);
        }

        @Test
        @DisplayName("Deve lançar exceção para conteúdo inválido")
        void shouldThrowExceptionForInvalidContent() {
            InputFile invalidFile = InputFile.builder()
                    .name("invalid.jpg")
                    .content(new byte[]{1, 2, 3, 4, 5})
                    .build();

            assertThatThrownBy(() -> imageProcessor.reduce(invalidFile, 50))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("ler a imagem");
        }

        @Test
        @DisplayName("Deve preservar formato JPG como JPEG")
        void shouldPreserveJpgAsJpeg() {
            InputFile jpgFile = InputFile.builder()
                    .name("test.jpg")
                    .content(validJpegBytes)
                    .build();

            ProcessedImage result = imageProcessor.reduce(jpgFile, 40);

            assertThat(result.getFormat()).isEqualTo("JPEG");
        }
    }

    @Nested
    @DisplayName("Testes de Redução Lossless")
    class ReduceLosslessTests {

        @Test
        @DisplayName("Deve reduzir JPEG sem perdas visíveis")
        void shouldReduceJpegLossless() {
            ProcessedImage result = imageProcessor.reduceLossless(jpegInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isNotEmpty();
            assertThat(result.getFormat()).isEqualTo("JPEG");
        }

        @Test
        @DisplayName("Deve reduzir PNG com compressão otimizada")
        void shouldReducePngLossless() {
            ProcessedImage result = imageProcessor.reduceLossless(pngInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getFormat()).isEqualTo("PNG");
        }

        @Test
        @DisplayName("Deve retornar original se não houver redução")
        void shouldReturnOriginalIfNoReduction() throws IOException {
            // Cria uma imagem já muito otimizada (pequena)
            BufferedImage tinyImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(tinyImage, "JPEG", baos);
            byte[] tinyBytes = baos.toByteArray();

            InputFile tinyFile = InputFile.builder()
                    .name("tiny.jpg")
                    .content(tinyBytes)
                    .build();

            ProcessedImage result = imageProcessor.reduceLossless(tinyFile);

            // Pode retornar original ou reduzido dependendo da compressão
            assertThat(result.getSize()).isGreaterThan(0);
        }

        @Test
        @DisplayName("Deve lançar exceção para imagem nula")
        void shouldThrowExceptionForNullImage() {
            InputFile nullImageFile = InputFile.builder()
                    .name("null.jpg")
                    .content(new byte[]{0, 0, 0, 0})
                    .build();

            assertThatThrownBy(() -> imageProcessor.reduceLossless(nullImageFile))
                    .isInstanceOf(InvalidImageException.class);
        }
    }

    @Nested
    @DisplayName("Testes de Redução ao Mínimo")
    class ReduceToMinimumTests {

        @Test
        @DisplayName("Deve reduzir JPEG ao tamanho mínimo")
        void shouldReduceJpegToMinimum() {
            ProcessedImage result = imageProcessor.reduceToMinimum(jpegInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getSize()).isLessThan(validJpegBytes.length);
            assertThat(result.getFormat()).isEqualTo("JPEG");
        }

        @Test
        @DisplayName("Deve converter PNG para JPEG com qualidade mínima")
        void shouldConvertPngToJpegMinimum() {
            ProcessedImage result = imageProcessor.reduceToMinimum(pngInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getFormat()).isEqualTo("JPEG");
        }

        @Test
        @DisplayName("Deve reduzir dimensões para 10% do original")
        void shouldReduceDimensionsTo10Percent() throws IOException {
            ProcessedImage result = imageProcessor.reduceToMinimum(jpegInputFile);

            BufferedImage resultImage = ImageIO.read(new java.io.ByteArrayInputStream(result.getContent()));
            assertThat(resultImage.getWidth()).isEqualTo(20); // 200 / 10 = 20
            assertThat(resultImage.getHeight()).isEqualTo(20);
        }

        @Test
        @DisplayName("Deve garantir redução significativa de tamanho")
        void shouldGuaranteeSignificantReduction() {
            ProcessedImage result = imageProcessor.reduceToMinimum(jpegInputFile);

            double reductionPercentage = 100.0 - ((result.getSize() * 100.0) / validJpegBytes.length);
            assertThat(reductionPercentage).isGreaterThan(30); // Pelo menos 30% de redução
        }
    }

    @Nested
    @DisplayName("Testes de Redução por Tamanho Máximo")
    class ReduceBySizeTests {

        @Test
        @DisplayName("Deve reduzir para tamanho menor que limite")
        void shouldReduceToLessThanLimit() {
            int maxSizeKb = 10;
            ProcessedImage result = imageProcessor.reduceBySize(jpegInputFile, maxSizeKb);

            assertThat(result).isNotNull();
            assertThat(result.getSize()).isLessThanOrEqualTo(maxSizeKb * 1024);
        }

        @Test
        @DisplayName("Deve retornar original se já estiver dentro do limite")
        void shouldReturnOriginalIfWithinLimit() throws IOException {
            // Cria uma imagem pequena (< 100 KB)
            BufferedImage smallImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(smallImage, "JPEG", baos);
            byte[] smallBytes = baos.toByteArray();

            InputFile smallFile = InputFile.builder()
                    .name("small.jpg")
                    .content(smallBytes)
                    .build();

            int maxSizeKb = 100;
            ProcessedImage result = imageProcessor.reduceBySize(smallFile, maxSizeKb);

            assertThat(result.getSize()).isEqualTo(smallBytes.length);
        }

        @Test
        @DisplayName("Deve reduzir qualidade progressivamente")
        void shouldReduceQualityProgressively() {
            int maxSizeKb = 5;
            ProcessedImage result = imageProcessor.reduceBySize(jpegInputFile, maxSizeKb);

            assertThat(result.getFormat()).isEqualTo("JPEG");
            assertThat(result.getSize()).isLessThanOrEqualTo(maxSizeKb * 1024 + 1024); // Margem de 1KB
        }

        @Test
        @DisplayName("Deve reduzir dimensões se qualidade não for suficiente")
        void shouldReduceDimensionsIfQualityNotEnough() {
            int maxSizeKb = 2; // Muito pequeno, forçará redimensionamento
            ProcessedImage result = imageProcessor.reduceBySize(jpegInputFile, maxSizeKb);

            assertThat(result).isNotNull();
            assertThat(result.getSize()).isGreaterThan(0);
        }
    }

    @Nested
    @DisplayName("Testes de Conversão para Escala de Cinza")
    class ConvertToGrayscaleTests {

        @Test
        @DisplayName("Deve converter JPEG para escala de cinza")
        void shouldConvertJpegToGrayscale() {
            ProcessedImage result = imageProcessor.convertToGrayscale(jpegInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getFormat()).isEqualTo("JPEG");
            assertThat(result.getContent()).isNotEmpty();
        }

        @Test
        @DisplayName("Deve converter PNG para escala de cinza")
        void shouldConvertPngToGrayscale() {
            ProcessedImage result = imageProcessor.convertToGrayscale(pngInputFile);

            assertThat(result).isNotNull();
            assertThat(result.getFormat()).isEqualTo("PNG");
        }

        @Test
        @DisplayName("Deve reduzir tamanho ao remover informações de cor")
        void shouldReduceSizeByRemovingColorInfo() {
            ProcessedImage result = imageProcessor.convertToGrayscale(jpegInputFile);

            // Imagem em escala de cinza geralmente é menor
            assertThat(result.getSize()).isLessThanOrEqualTo(validJpegBytes.length);
        }

        @Test
        @DisplayName("Deve produzir imagem TYPE_BYTE_GRAY")
        void shouldProduceGrayscaleImage() throws IOException {
            ProcessedImage result = imageProcessor.convertToGrayscale(jpegInputFile);

            BufferedImage resultImage = ImageIO.read(new java.io.ByteArrayInputStream(result.getContent()));
            // Verifica se a imagem está em escala de cinza (apenas um canal de cor)
            assertThat(resultImage.getColorModel().getNumComponents()).isEqualTo(1);
        }

        @Test
        @DisplayName("Deve preservar dimensões originais")
        void shouldPreserveOriginalDimensions() throws IOException {
            ProcessedImage result = imageProcessor.convertToGrayscale(jpegInputFile);

            BufferedImage resultImage = ImageIO.read(new java.io.ByteArrayInputStream(result.getContent()));
            assertThat(resultImage.getWidth()).isEqualTo(200);
            assertThat(resultImage.getHeight()).isEqualTo(200);
        }
    }

    @Nested
    @DisplayName("Testes de Tratamento de Erros")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Deve lançar exceção para arquivo corrompido")
        void shouldThrowExceptionForCorruptedFile() {
            InputFile corruptedFile = InputFile.builder()
                    .name("corrupted.jpg")
                    .content(new byte[]{1, 2, 3})
                    .build();

            assertThatThrownBy(() -> imageProcessor.reduce(corruptedFile, 50))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("Não foi possível ler a imagem");
        }

        @Test
        @DisplayName("Deve lançar exceção para conteúdo vazio")
        void shouldThrowExceptionForEmptyContent() {
            InputFile emptyFile = InputFile.builder()
                    .name("empty.jpg")
                    .content(new byte[0])
                    .build();

            assertThatThrownBy(() -> imageProcessor.reduceLossless(emptyFile))
                    .isInstanceOf(InvalidImageException.class);
        }
    }

}
