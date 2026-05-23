package com.kdubarbosa.imagelibrary.io;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("FileUtils Tests")
class FileUtilsTest {

    @Nested
    @DisplayName("Testes de Extração de Extensão")
    class ExtensionTests {

        @ParameterizedTest
        @CsvSource({
                "arquivo.txt, txt",
                "imagem.jpg, jpg",
                "documento.PDF, pdf",
                "foto.JPEG, jpeg",
                "arquivo.wsq, wsq",
                "data.zip, zip"
        })
        @DisplayName("Deve extrair extensão corretamente")
        void shouldExtractExtensionCorrectly(String fileName, String expectedExtension) {
            String extension = FileUtils.getExtension(fileName);
            assertThat(extension).isEqualTo(expectedExtension);
        }

        @ParameterizedTest
        @CsvSource({
                "arquivo.backup.txt, txt",
                "meu.arquivo.compactado.zip, zip",
                "data.2024.01.15.log, log"
        })
        @DisplayName("Deve extrair extensão de arquivos com múltiplos pontos")
        void shouldExtractExtensionFromMultipleDots(String fileName, String expectedExtension) {
            String extension = FileUtils.getExtension(fileName);
            assertThat(extension).isEqualTo(expectedExtension);
        }

        @ParameterizedTest
        @ValueSource(strings = {"arquivo_sem_extensao", "noextension", "file"})
        @DisplayName("Deve retornar string vazia para arquivo sem extensão")
        void shouldReturnEmptyForNoExtension(String fileName) {
            String extension = FileUtils.getExtension(fileName);
            assertThat(extension).isEmpty();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("Deve retornar string vazia para entrada nula ou vazia")
        void shouldReturnEmptyForNullOrEmpty(String fileName) {
            String extension = FileUtils.getExtension(fileName);
            assertThat(extension).isEmpty();
        }

        @Test
        @DisplayName("Deve converter extensão para minúsculas")
        void shouldConvertExtensionToLowerCase() {
            assertThat(FileUtils.getExtension("FILE.TXT")).isEqualTo("txt");
            assertThat(FileUtils.getExtension("Image.JPG")).isEqualTo("jpg");
            assertThat(FileUtils.getExtension("Doc.Pdf")).isEqualTo("pdf");
        }
    }

    @Nested
    @DisplayName("Testes de Remoção de Extensão")
    class RemoveExtensionTests {

        @ParameterizedTest
        @CsvSource({
                "arquivo.txt, arquivo",
                "imagem.jpg, imagem",
                "documento.PDF, documento",
                "data.zip, data"
        })
        @DisplayName("Deve remover extensão corretamente")
        void shouldRemoveExtensionCorrectly(String fileName, String expected) {
            String result = FileUtils.removeExtension(fileName);
            assertThat(result).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "arquivo.backup.txt, arquivo.backup",
                "meu.arquivo.zip, meu.arquivo",
                "data.2024.log, data.2024"
        })
        @DisplayName("Deve remover apenas última extensão de arquivos com múltiplos pontos")
        void shouldRemoveOnlyLastExtension(String fileName, String expected) {
            String result = FileUtils.removeExtension(fileName);
            assertThat(result).isEqualTo(expected);
        }

        @ParameterizedTest
        @ValueSource(strings = {"arquivo_sem_extensao", "noextension", "file"})
        @DisplayName("Deve retornar nome original quando não há extensão")
        void shouldReturnOriginalWhenNoExtension(String fileName) {
            String result = FileUtils.removeExtension(fileName);
            assertThat(result).isEqualTo(fileName);
        }

        @Test
        @DisplayName("Deve retornar null quando entrada é null")
        void shouldReturnNullForNullInput() {
            String result = FileUtils.removeExtension(null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("Deve retornar string vazia quando entrada é vazia")
        void shouldReturnEmptyForEmptyInput() {
            String result = FileUtils.removeExtension("");
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Testes de Conversão de Bytes para KB")
    class BytesToKBTests {

        @ParameterizedTest
        @CsvSource({
                "1024, 1",
                "2048, 2",
                "10240, 10",
                "1048576, 1024",
                "5242880, 5120"
        })
        @DisplayName("Deve converter bytes para KB corretamente")
        void shouldConvertBytesToKBCorrectly(long bytes, long expectedKB) {
            long result = FileUtils.bytesToKB(bytes);
            assertThat(result).isEqualTo(expectedKB);
        }

        @Test
        @DisplayName("Deve retornar 0 para 0 bytes")
        void shouldReturnZeroForZeroBytes() {
            long result = FileUtils.bytesToKB(0);
            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Deve retornar 0 para valores menores que 1024")
        void shouldReturnZeroForValuesLessThan1024() {
            assertThat(FileUtils.bytesToKB(512)).isZero();
            assertThat(FileUtils.bytesToKB(1023)).isZero();
        }

        @Test
        @DisplayName("Deve truncar valores decimais na conversão")
        void shouldTruncateDecimalValues() {
            long result = FileUtils.bytesToKB(1536); // 1.5 KB
            assertThat(result).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Testes de Conversão de KB para Bytes")
    class KBToBytesTests {

        @ParameterizedTest
        @CsvSource({
                "1, 1024",
                "2, 2048",
                "10, 10240",
                "1024, 1048576",
                "5120, 5242880"
        })
        @DisplayName("Deve converter KB para bytes corretamente")
        void shouldConvertKBToBytesCorrectly(long kb, long expectedBytes) {
            long result = FileUtils.kbToBytes(kb);
            assertThat(result).isEqualTo(expectedBytes);
        }

        @Test
        @DisplayName("Deve retornar 0 para 0 KB")
        void shouldReturnZeroForZeroKB() {
            long result = FileUtils.kbToBytes(0);
            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Deve calcular valores grandes corretamente")
        void shouldCalculateLargeValues() {
            long result = FileUtils.kbToBytes(10240); // 10 MB
            assertThat(result).isEqualTo(10485760);
        }
    }

    @Nested
    @DisplayName("Testes de Conversão Reversa")
    class ReverseConversionTests {

        @Test
        @DisplayName("Conversão bytes->KB->bytes deve ser consistente")
        void shouldBeConsistentInReverseConversion() {
            long originalBytes = 10240;
            long kb = FileUtils.bytesToKB(originalBytes);
            long backToBytes = FileUtils.kbToBytes(kb);

            assertThat(backToBytes).isEqualTo(originalBytes);
        }

        @Test
        @DisplayName("Conversão KB->bytes->KB deve ser consistente")
        void shouldBeConsistentInForwardConversion() {
            long originalKB = 100;
            long bytes = FileUtils.kbToBytes(originalKB);
            long backToKB = FileUtils.bytesToKB(bytes);

            assertThat(backToKB).isEqualTo(originalKB);
        }
    }
}
