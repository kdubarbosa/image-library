package com.kdubarbosa.imagelibrary.io;

import com.kdubarbosa.imagelibrary.exception.InvalidFormatException;
import com.kdubarbosa.imagelibrary.exception.InvalidImageException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("FileValidator Tests")
class FileValidatorTest {

    @Nested
    @DisplayName("Testes de Validação de Formato")
    class FormatValidationTests {

        @ParameterizedTest
        @ValueSource(strings = {"png", "jpg", "jpeg", "wsq", "PNG", "JPG", "JPEG", "WSQ"})
        @DisplayName("Deve aceitar formatos suportados")
        void shouldAcceptSupportedFormats(String format) {
            assertThatCode(() -> FileValidator.validateFormat(format))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(strings = {"gif", "bmp", "tiff", "pdf", "txt", "doc"})
        @DisplayName("Deve rejeitar formatos não suportados")
        void shouldRejectUnsupportedFormats(String format) {
            assertThatThrownBy(() -> FileValidator.validateFormat(format))
                    .isInstanceOf(InvalidFormatException.class)
                    .hasMessageContaining("Formato não suportado: " + format);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("Deve rejeitar formato nulo ou vazio")
        void shouldRejectNullOrEmptyFormat(String format) {
            assertThatThrownBy(() -> FileValidator.validateFormat(format))
                    .isInstanceOf(InvalidFormatException.class)
                    .hasMessageContaining("Formato não suportado");
        }

        @Test
        @DisplayName("Deve validar formato case-insensitive")
        void shouldValidateFormatCaseInsensitive() {
            assertThatCode(() -> {
                FileValidator.validateFormat("PNG");
                FileValidator.validateFormat("Jpg");
                FileValidator.validateFormat("JpEg");
                FileValidator.validateFormat("wsQ");
            }).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Testes de Validação de Formato PNG e JPEG")
    class PngJpegFormatValidationTests {

        @ParameterizedTest
        @ValueSource(strings = {"png", "jpg", "jpeg", "PNG", "JPG", "JPEG"})
        @DisplayName("Deve aceitar apenas formatos PNG e JPEG")
        void shouldAcceptOnlyPngAndJpegFormats(String format) {
            assertThatCode(() -> FileValidator.validateFormatPngAndJpeg(format))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(strings = {"wsq", "gif", "bmp", "tiff", "pdf"})
        @DisplayName("Deve rejeitar formatos diferentes de PNG e JPEG")
        void shouldRejectNonPngJpegFormats(String format) {
            assertThatThrownBy(() -> FileValidator.validateFormatPngAndJpeg(format))
                    .isInstanceOf(InvalidFormatException.class)
                    .hasMessageContaining("Formato não suportado: " + format);
        }

        @Test
        @DisplayName("Deve rejeitar WSQ mesmo sendo formato suportado em validateFormat")
        void shouldRejectWsqFormat() {
            assertThatThrownBy(() -> FileValidator.validateFormatPngAndJpeg("wsq"))
                    .isInstanceOf(InvalidFormatException.class)
                    .hasMessageContaining("Formato não suportado: wsq");
        }
    }

    @Nested
    @DisplayName("Testes de Validação de Conteúdo")
    class ContentValidationTests {

        @Test
        @DisplayName("Deve aceitar conteúdo válido")
        void shouldAcceptValidContent() {
            byte[] validContent = new byte[]{1, 2, 3, 4, 5};

            assertThatCode(() -> FileValidator.validateContent(validContent))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar conteúdo nulo")
        void shouldRejectNullContent() {
            assertThatThrownBy(() -> FileValidator.validateContent(null))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("Conteúdo do arquivo inválido ou vazio");
        }

        @Test
        @DisplayName("Deve rejeitar conteúdo vazio")
        void shouldRejectEmptyContent() {
            byte[] emptyContent = new byte[0];

            assertThatThrownBy(() -> FileValidator.validateContent(emptyContent))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("Conteúdo do arquivo inválido ou vazio");
        }

        @Test
        @DisplayName("Deve aceitar array de bytes com tamanho 1")
        void shouldAcceptSingleByteArray() {
            byte[] singleByte = new byte[]{1};

            assertThatCode(() -> FileValidator.validateContent(singleByte))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Testes de Validação de Tamanho")
    class SizeValidationTests {

        @Test
        @DisplayName("Deve aceitar tamanho zero")
        void shouldAcceptZeroSize() {
            assertThatCode(() -> FileValidator.validateSize(0))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar tamanho dentro do limite")
        void shouldAcceptSizeWithinLimit() {
            assertThatCode(() -> {
                FileValidator.validateSize(1024);
                FileValidator.validateSize(10 * 1024 * 1024); // 10MB
                FileValidator.validateSize(50 * 1024 * 1024); // 50MB (limite)
            }).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar tamanho acima do limite")
        void shouldRejectSizeAboveLimit() {
            long maxSize = 50 * 1024 * 1024; // 50MB
            long oversizedFile = maxSize + 1;

            assertThatThrownBy(() -> FileValidator.validateSize(oversizedFile))
                    .isInstanceOf(InvalidImageException.class)
                    .hasMessageContaining("Arquivo excede o tamanho máximo permitido");
        }

        @Test
        @DisplayName("Deve aceitar exatamente o tamanho máximo permitido")
        void shouldAcceptExactlyMaxSize() {
            long maxSize = 50 * 1024 * 1024; // 50MB

            assertThatCode(() -> FileValidator.validateSize(maxSize))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve rejeitar tamanhos muito acima do limite")
        void shouldRejectVeryLargeSizes() {
            assertThatThrownBy(() -> FileValidator.validateSize(100 * 1024 * 1024))
                    .isInstanceOf(InvalidImageException.class);

            assertThatThrownBy(() -> FileValidator.validateSize(500 * 1024 * 1024))
                    .isInstanceOf(InvalidImageException.class);
        }
    }

    @Nested
    @DisplayName("Testes de Validação de Percentual de Redução")
    class ReductionPercentageValidationTests {

        @ParameterizedTest
        @ValueSource(ints = {10, 25, 50, 75, 90})
        @DisplayName("Deve aceitar percentuais válidos entre 10 e 90")
        void shouldAcceptValidPercentages(int percentage) {
            assertThatCode(() -> FileValidator.validateReductionPercentage(percentage))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve aceitar limites mínimo e máximo")
        void shouldAcceptBoundaryValues() {
            assertThatCode(() -> {
                FileValidator.validateReductionPercentage(10);
                FileValidator.validateReductionPercentage(90);
            }).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 5, 9})
        @DisplayName("Deve rejeitar percentuais abaixo de 10")
        void shouldRejectPercentagesBelowMinimum(int percentage) {
            assertThatThrownBy(() -> FileValidator.validateReductionPercentage(percentage))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Percentual deve estar entre 10 e 90");
        }

        @ParameterizedTest
        @ValueSource(ints = {91, 95, 100})
        @DisplayName("Deve rejeitar percentuais acima de 90")
        void shouldRejectPercentagesAboveMaximum(int percentage) {
            assertThatThrownBy(() -> FileValidator.validateReductionPercentage(percentage))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Percentual deve estar entre 10 e 90");
        }

        @ParameterizedTest
        @ValueSource(ints = {-10, -1, 101, 200})
        @DisplayName("Deve rejeitar percentuais fora do intervalo válido")
        void shouldRejectPercentagesOutsideValidRange(int percentage) {
            assertThatThrownBy(() -> FileValidator.validateReductionPercentage(percentage))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Percentual deve estar entre 10 e 90");
        }
    }

    @Nested
    @DisplayName("Testes de Cenários Combinados")
    class CombinedScenariosTests {

        @Test
        @DisplayName("Deve validar múltiplas regras em sequência")
        void shouldValidateMultipleRulesInSequence() {
            String format = "jpg";
            byte[] content = new byte[1024];
            long size = 1024 * 1024; // 1MB
            int percentage = 50;

            assertThatCode(() -> {
                FileValidator.validateFormat(format);
                FileValidator.validateContent(content);
                FileValidator.validateSize(size);
                FileValidator.validateReductionPercentage(percentage);
            }).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Deve falhar se qualquer validação for inválida")
        void shouldFailIfAnyValidationIsInvalid() {
            // Formato válido mas conteúdo inválido
            assertThatThrownBy(() -> {
                FileValidator.validateFormat("jpg");
                FileValidator.validateContent(null);
            }).isInstanceOf(InvalidImageException.class);

            // Formato inválido
            assertThatThrownBy(() -> {
                FileValidator.validateFormat("gif");
            }).isInstanceOf(InvalidFormatException.class);
        }
    }

}
