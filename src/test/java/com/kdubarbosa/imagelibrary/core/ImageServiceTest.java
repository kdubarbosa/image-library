package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.InvalidImageException;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import com.kdubarbosa.imagelibrary.model.ZipResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImageService - Testes Unitários")
class ImageServiceTest {

    @Mock
    private ImageProcessor imageProcessor;

    @Mock
    private WsqConverter wsqConverter;

    @Mock
    private ZipService zipService;

    @InjectMocks
    private ImageService imageService;

    private byte[] validImageBytes;
    private InputFile validInputFile;

    @BeforeEach
    void setUp() throws IOException {
        // Cria uma imagem válida de teste (100x100 pixels)
        BufferedImage testImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(testImage, "JPEG", baos);
        validImageBytes = baos.toByteArray();

        validInputFile = InputFile.builder()
                .name("test.jpg")
                .content(validImageBytes)
                .build();
    }

    @Nested
    @DisplayName("Testes de Conversão de Formato")
    class ConvertFormatTests {

        @Test
        @DisplayName("Deve converter JPEG para PNG com sucesso")
        void shouldConvertJpegToPng() {
            ProcessedImage result = imageService.convertFormat(validInputFile, "PNG");

            assertThat(result).isNotNull();
            assertThat(result.getContent()).isNotEmpty();
            assertThat(result.getFormat()).isEqualTo("PNG");
            assertThat(result.getSize()).isGreaterThan(0);
        }

        @Test
        @DisplayName("Deve lançar exceção para conteúdo nulo")
        void shouldThrowExceptionForNullContent() {
            InputFile invalidFile = InputFile.builder()
                    .name("test.jpg")
                    .content(null)
                    .build();

            assertThatThrownBy(() -> imageService.convertFormat(invalidFile, "PNG"))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("Conteúdo"); // Alterado para "Conteúdo" (com C maiúsculo)
        }

        @Test
        @DisplayName("Deve lançar exceção para formato inválido")
        void shouldThrowExceptionForInvalidFormat() {
            assertThatThrownBy(() -> imageService.convertFormat(validInputFile, "XYZ"))
                    .isInstanceOf(com.kdubarbosa.imagelibrary.exception.InvalidFormatException.class);
        }

        @Test
        @DisplayName("Deve lançar exceção para imagem corrompida")
        void shouldThrowExceptionForCorruptedImage() {
            InputFile corruptedFile = InputFile.builder()
                    .name("corrupted.jpg")
                    .content(new byte[]{1, 2, 3, 4, 5})
                    .build();

            assertThatThrownBy(() -> imageService.convertFormat(corruptedFile, "PNG"))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("ler a imagem");
        }
    }

    @Nested
    @DisplayName("Testes de Redução de Tamanho")
    class ReduceSizeTests {

        @Test
        @DisplayName("Deve reduzir imagem sem perdas")
        void shouldReduceSizeLossless() {
            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[100])
                    .format("JPEG")
                    .size(100)
                    .build();

            when(imageProcessor.reduceLossless(any())).thenReturn(expected);

            ProcessedImage result = imageService.reduceSizeLossless(validInputFile);

            assertThat(result).isEqualTo(expected);
            verify(imageProcessor).reduceLossless(validInputFile);
        }

        @Test
        @DisplayName("Deve reduzir ao tamanho mínimo com perdas")
        void shouldReduceToMinimumSize() {
            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[50])
                    .format("JPEG")
                    .size(50)
                    .build();

            when(imageProcessor.reduceToMinimum(any())).thenReturn(expected);

            ProcessedImage result = imageService.reduceToMinimumSize(validInputFile);

            assertThat(result).isEqualTo(expected);
            verify(imageProcessor).reduceToMinimum(validInputFile);
        }

        @Test
        @DisplayName("Deve reduzir por percentual")
        void shouldReduceByPercentage() {
            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[75])
                    .format("JPEG")
                    .size(75)
                    .build();

            when(imageProcessor.reduce(any(), eq(50))).thenReturn(expected);

            ProcessedImage result = imageService.reduceSize(validInputFile, 50);

            assertThat(result).isEqualTo(expected);
            verify(imageProcessor).reduce(validInputFile, 50);
        }

        @Test
        @DisplayName("Deve lançar exceção para percentual inválido")
        void shouldThrowExceptionForInvalidPercentage() {
            assertThatThrownBy(() -> imageService.reduceSize(validInputFile, 5))
                    .isInstanceOf(IllegalArgumentException.class);

            assertThatThrownBy(() -> imageService.reduceSize(validInputFile, 95))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("Deve reduzir por tamanho máximo em KB")
        void shouldReduceByMaxSize() {
            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[512000])
                    .format("JPEG")
                    .size(512000)
                    .build();

            when(imageProcessor.reduceBySize(any(), eq(500))).thenReturn(expected);

            ProcessedImage result = imageService.reduceByMaxSize(validInputFile, 500);

            assertThat(result).isEqualTo(expected);
            verify(imageProcessor).reduceBySize(validInputFile, 500);
        }

        @Test
        @DisplayName("Deve lançar exceção para tamanho máximo zero ou negativo")
        void shouldThrowExceptionForInvalidMaxSize() {
            assertThatThrownBy(() -> imageService.reduceByMaxSize(validInputFile, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("maior que zero");

            assertThatThrownBy(() -> imageService.reduceByMaxSize(validInputFile, -10))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Testes de Conversão para Escala de Cinza")
    class GrayscaleTests {

        @Test
        @DisplayName("Deve converter para escala de cinza")
        void shouldConvertToGrayscale() {
            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[100])
                    .format("JPEG")
                    .size(100)
                    .build();

            when(imageProcessor.convertToGrayscale(any())).thenReturn(expected);

            ProcessedImage result = imageService.convertToGrayscale(validInputFile);

            assertThat(result).isEqualTo(expected);
            verify(imageProcessor).convertToGrayscale(validInputFile);
        }
    }

    @Nested
    @DisplayName("Testes de Compactação e Descompactação")
    class CompressionTests {

        @Test
        @DisplayName("Deve compactar arquivos em ZIP")
        void shouldCompressFiles() {
            List<InputFile> files = Arrays.asList(validInputFile);
            List<ZipResult> expected = Arrays.asList(
                    ZipResult.builder()
                            .name("test.zip")
                            .content(new byte[100])
                            .build()
            );

            when(zipService.compress(anyList(), eq("test"), eq(10485760L))).thenReturn(expected);

            List<ZipResult> result = imageService.compressFiles(files, "test", 10485760L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).isEqualTo("test.zip");
            verify(zipService).compress(files, "test", 10485760L);
        }

        @Test
        @DisplayName("Deve lançar exceção para lista vazia")
        void shouldThrowExceptionForEmptyList() {
            assertThatThrownBy(() -> imageService.compressFiles(List.of(), "test", 1024L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("vazia");
        }

        @Test
        @DisplayName("Deve descompactar arquivos ZIP")
        void shouldDecompressFiles() {
            byte[] zipBytes = new byte[100];
            List<InputFile> expected = Arrays.asList(validInputFile);

            when(zipService.decompress(any())).thenReturn(expected);

            List<InputFile> result = imageService.decompressFiles(zipBytes);

            assertThat(result).hasSize(1);
            verify(zipService).decompress(zipBytes);
        }
    }

    @Nested
    @DisplayName("Testes de Conversão WSQ")
    class WsqConversionTests {

        @Test
        @DisplayName("Deve converter WSQ para JPEG")
        void shouldConvertWsqToJpeg() {
            InputFile wsqFile = InputFile.builder()
                    .name("fingerprint.wsq")
                    .content(new byte[100])
                    .build();

            ProcessedImage expected = ProcessedImage.builder()
                    .content(new byte[150])
                    .format("JPEG")
                    .size(150)
                    .build();

            when(wsqConverter.wsqToJpeg(any())).thenReturn(expected);

            ProcessedImage result = imageService.convertWsqToJpeg(wsqFile);

            assertThat(result.getFormat()).isEqualTo("JPEG");
            verify(wsqConverter).wsqToJpeg(wsqFile);
        }
    }

}
