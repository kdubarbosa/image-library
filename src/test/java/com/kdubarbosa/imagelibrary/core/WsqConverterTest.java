package com.kdubarbosa.imagelibrary.core;

import com.kdubarbosa.imagelibrary.exception.WsqConversionException;
import com.kdubarbosa.imagelibrary.model.InputFile;
import com.kdubarbosa.imagelibrary.model.ProcessedImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WsqConverter Tests")
class WsqConverterTest {

    @InjectMocks
    private WsqConverter wsqConverter;

    @Nested
    @DisplayName("Testes de Validação")
    class ValidationTests {

        @Test
        @DisplayName("Deve lançar exceção para conteúdo WSQ inválido")
        void shouldThrowExceptionForInvalidWsqContent() {
            byte[] invalidContent = "invalid wsq content".getBytes();
            InputFile inputFile = InputFile.builder()
                    .name("invalid.wsq")
                    .content(invalidContent)
                    .build();

            assertThatThrownBy(() -> wsqConverter.wsqToJpeg(inputFile))
                    .isInstanceOf(WsqConversionException.class)
                    .hasMessageContaining("Erro ao converter WSQ para JPEG");
        }

        @Test
        @DisplayName("Deve lançar exceção para conteúdo vazio")
        void shouldThrowExceptionForEmptyContent() {
            InputFile inputFile = InputFile.builder()
                    .name("empty.wsq")
                    .content(new byte[0])
                    .build();

            assertThatThrownBy(() -> wsqConverter.wsqToJpeg(inputFile))
                    .isInstanceOf(WsqConversionException.class);
        }

        @Test
        @DisplayName("Deve lançar exceção para conteúdo nulo")
        void shouldThrowExceptionForNullContent() {
            InputFile inputFile = InputFile.builder()
                    .name("null.wsq")
                    .content(null)
                    .build();

            assertThatThrownBy(() -> wsqConverter.wsqToJpeg(inputFile))
                    .isInstanceOf(WsqConversionException.class);
        }

        @Test
        @DisplayName("Deve lançar exceção para arquivo sem extensão WSQ")
        void shouldThrowExceptionForNonWsqFile() {
            byte[] content = "some content".getBytes();
            InputFile inputFile = InputFile.builder()
                    .name("file.txt")
                    .content(content)
                    .build();

            assertThatThrownBy(() -> wsqConverter.wsqToJpeg(inputFile))
                    .isInstanceOf(WsqConversionException.class);
        }
    }

    @Nested
    @DisplayName("Testes com Arquivo Real - Opcional")
    class RealFileTests {

        @Test
        @DisplayName("Deve converter WSQ real para JPEG")
        void shouldConvertRealWsqToJpeg() throws IOException {
            // Este teste só funciona se houver um arquivo WSQ real em resources
            try (InputStream is = getClass().getResourceAsStream("/samples/fingerprint.wsq")) {
                if (is == null) {
                    // Pula o teste se não houver arquivo de amostra
                    System.out.println("Teste pulado: arquivo WSQ de amostra não encontrado");
                    return;
                }

                byte[] wsqContent = is.readAllBytes();
                InputFile inputFile = InputFile.builder()
                        .name("fingerprint.wsq")
                        .content(wsqContent)
                        .build();

                ProcessedImage result = wsqConverter.wsqToJpeg(inputFile);

                assertThat(result).isNotNull();
                assertThat(result.getContent()).isNotEmpty();
                assertThat(result.getFormat()).isEqualTo("JPEG");
                assertThat(result.getSize()).isGreaterThan(0);
            }
        }
    }
}
