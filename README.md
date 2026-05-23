# 📜 Regras de Negócio (RN)

## **RN01 – Biblioteca de Manipulação de Imagem**

- A biblioteca deve fornecer funcionalidades para manipulação de imagens, incluindo:
    - redução de tamanho;
    - conversão para escala de cinza;
    - compactação e descompactação de arquivos;
    - conversão do formato WSQ para JPEG.

- A biblioteca deve otimizar as imagens considerando:
    - percentual de redução definido pelo usuário;
    - tamanho máximo permitido para a imagem processada;
    - conversão opcional para escala de cinza;
    - compressão com ou sem perda de qualidade.

- A biblioteca pode ser consumida por diversos microsserviços, padronizando a forma de manipulação de imagens em todo o ecossistema.

- A biblioteca deve garantir que, ao realizar descompactações (ZIP), a qualidade dos arquivos originais seja preservada.

- A conversão de arquivos WSQ deverá utilizar uma biblioteca open-source confiável, garantindo integridade e compatibilidade com JPEG.

- A biblioteca deve ser desenvolvida exclusivamente em **Java 17 LTS**.

# 📦 Requisitos Funcionais (RF)

## **RF01 – Reduzir tamanho da imagem (10% a 90%)**

**Entrada**
- Imagem PNG ou JPEG
- Percentual de redução (10% a 90%)

**Processamento**
- Reduz proporcionalmente o tamanho da imagem (com possível perda de qualidade).

**Saída**
- Imagem reduzida
- Mensagem de sucesso/erro

---

## **RF02 – Reduzir tamanho da imagem sem perdas**

**Entrada**
- Imagem PNG ou JPEG

**Processamento**
- Reduz a imagem ao menor tamanho possível **sem perda de qualidade**.

**Saída**
- Imagem reduzida sem perdas
- Mensagem de sucesso/erro

---

## **RF03 – Reduzir ao menor tamanho possível (com perda)**

**Entrada**
- Imagem PNG ou JPEG

**Processamento**
- Reduz ao menor tamanho possível, permitindo perda de qualidade.

**Saída**
- Imagem reduzida
- Mensagem de sucesso/erro

---

## **RF04 – Reduzir imagem pelo tamanho definido (KB)**

**Entrada**
- Imagem PNG ou JPEG
- Tamanho máximo (KB)

**Processamento**
- Reduz progressivamente até atingir um tamanho igual ou abaixo do valor definido.

**Saída**
- Imagem reduzida dentro do limite
- Mensagem de sucesso/erro

---

## **RF05 – Transformar imagem em escala de cinza**

**Entrada**
- Imagem PNG ou JPEG

**Processamento**
- Converte imagem colorida em grayscale.

**Saída**
- Imagem em escala de cinza
- Mensagem de sucesso/erro

---

## **RF06 – Compactar Arquivo (ZIP)**

**Entrada**
- Lista de 1..n arquivos (nome + conteúdo)
- Nome do ZIP
- Tamanho máximo por arquivo compactado (bytes)

**Processamento**
- Compacta arquivos no menor tamanho possível.
- Se o ZIP ultrapassar o tamanho máximo → divide em múltiplos arquivos.
- Ao descompactar, a qualidade original deve ser preservada.

**Saída**
- Array de arquivos ZIP
- Mensagem de sucesso/erro

---

## **RF07 – Descompactar Arquivo**

**Entrada**
- Arquivo(s) ZIP

**Processamento**
- Descompacta restaurando as imagens originais.

**Saída**
- Array de arquivos (nome + conteúdo)
- Mensagem de sucesso/erro

---

## **RF08 – Converter WSQ → JPEG**

**Entrada**
- Arquivo WSQ

**Processamento**
- Converte o formato WSQ para JPEG usando biblioteca open-source.

**Saída**
- Imagem JPEG
- Mensagem de sucesso/erro

---

# 🧱 Estrutura do Projeto

A biblioteca foi organizada em camadas para facilitar manutenção, testes e reutilização. A estrutura é simples, mas separa claramente responsabilidades entre processamento de imagens, utilidades de I/O, modelos de dados e tratamento de erros.

## 📂 1. Pacote `core` — Processamento Principal

Este pacote contém o núcleo da biblioteca. Aqui estão as classes responsáveis por executar todas as regras de negócio, como redução, conversão, compactação e transformação de imagens.

- **ImageService**: Fachada principal da biblioteca. Expõe os métodos que os microsserviços irão utilizar (redução, escalar cinza, conversão, compactação etc.).
- **ImageProcessor**: Implementa a lógica de redução da imagem (percentual, sem perdas, ou por tamanho) e eonverte imagens para escala de cinza e lida com transformações de formato (PNG/JPEG).
- **ZipService**: Realiza a compactação e descompactação dos arquivos em ZIP, incluindo a divisão quando o tamanho máximo é excedido.
- **WsqConverter**: Realiza a conversão do formato WSQ para JPEG utilizando biblioteca open-source.

## 📂 2. Pacote `io` — Entrada, Saída e Validações

Contém classes utilitárias para leitura e escrita de arquivos, carregamento de imagens e validações importantes.

- **FileValidator**: Verifica formatos, tamanhos, nomes de arquivo e integridade.
- **FileUtils**: Funções auxiliares para manipulação de nomes, extensões e tamanhos.

## 📂 3. Pacote `exception` — Tratamento de Erros

Reúne exceções específicas da biblioteca, facilitando o tratamento de erros nos microsserviços que consumirem a lib.

- **InvalidImageException**: Lançada quando o arquivo não é uma imagem válida.
- **InvalidFormatException**: Usada quando o formato não é suportado.
- **CompressionException**: Problemas durante compactação ou descompactação.
- **WsqConversionException**: Problemas ao converter arquivos WSQ.

## 📂 4. Pacote `model` — Objetos de Entrada e Saída

Modelos de dados utilizados pela biblioteca para padronizar a comunicação entre métodos.

- **InputFile**: Representa um arquivo recebido pela biblioteca (nome + conteúdo).
- **ProcessedImage**: Representa uma imagem já processada (conteúdo + formato + tamanho).
- **ZipResult**: Representa o resultado da compactação (nome do ZIP + bytes). Suporta múltiplos arquivos ZIP quando há divisão por tamanho.

---

## 🧠 Visão Geral

A estrutura acima foi projetada para garantir:

- **Separação de responsabilidades**
- **Facilidade de manutenção e evolução**
- **Baixo acoplamento e alta coesão**
- **Reutilização de componentes**
- **Claridade na organização dos módulos**

---

# 🚀 Como Utilizar a Biblioteca

A biblioteca foi desenvolvida como um componente Spring Boot que pode ser facilmente integrado em qualquer microsserviço. Abaixo estão exemplos práticos de uso para cada funcionalidade.

## 📋 Pré-requisitos

- Java 17 LTS
- Spring Boot 3.x
- Maven

## 🔧 Instalação

Adicione a dependência no `pom.xml` do seu projeto:

```xml
<dependency>
    <groupId>com.kdubarbosa</groupId>
    <artifactId>image-library</artifactId>
    <version>1.0.0</version>
</dependency>
```
A biblioteca `ImageService` é injetada como um componente Spring. Abaixo, exemplos práticos de como consumir cada funcionalidade:

### 🔌 Injetando o Serviço

```java
@Service
@RequiredArgsConstructor
public class MeuServico {
    private final ImageService imageService;
}
```
RF01 – Reduzir tamanho da imagem (10% a 90%)

```java
InputFile inputFile = InputFile.builder()
        .name("foto.jpg")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.reduceSize(inputFile, 50);

System.out.println("Tamanho original: " + imagemBytes.length + " bytes");
System.out.println("Tamanho reduzido: " + resultado.getSize() + " bytes");
```
RF02 – Reduzir tamanho da imagem sem perdas

```java
InputFile inputFile = InputFile.builder()
        .name("documento.png")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.reduceSizeLossless(inputFile);
byte[] imagemOtimizada = resultado.getContent();
```
RF03 – Reduzir ao menor tamanho possível (com perda)

```java
InputFile inputFile = InputFile.builder()
        .name("thumbnail.jpg")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.reduceToMinimumSize(inputFile);
System.out.println("Tamanho mínimo: " + resultado.getSize() + " bytes");
```
RF04 – Reduzir imagem pelo tamanho definido (KB)

```java
InputFile inputFile = InputFile.builder()
        .name("perfil.jpg")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.reduceByMaxSize(inputFile, 500);
```

RF05 – Transformar imagem em escala de cinza

```java
InputFile inputFile = InputFile.builder()
        .name("colorida.png")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.convertToGrayscale(inputFile);
byte[] imagemCinza = resultado.getContent();
```

RF06 – Compactar Arquivo (ZIP)

```java
// Preparar arquivos
List<InputFile> arquivos = Arrays.asList(
    InputFile.builder().name("img1.jpg").content(img1).build(),
    InputFile.builder().name("img2.jpg").content(img2).build(),
    InputFile.builder().name("img3.jpg").content(img3).build()
);

// Compactar (retorna lista de ZIPs se dividir)
List<ZipResult> zips = imageService.compressFiles(arquivos, "fotos", 10 * 1024 * 1024);

// Geralmente retorna apenas 1 ZIP
ZipResult primeiroZip = zips.get(0);
byte[] zipBytes = primeiroZip.getContent();
String nomeZip = primeiroZip.getFileName(); // "fotos.zip" ou "fotos_1.zip"
```
RF07 – Descompactar Arquivo

```java
// Recebe bytes do ZIP e retorna lista de arquivos
List<InputFile> arquivos = imageService.decompressFiles(zipBytes);

// Acessar primeiro arquivo
InputFile primeiroArquivo = arquivos.get(0);
String nome = primeiroArquivo.getName();
byte[] conteudo = primeiroArquivo.getContent();
```
RF08 – Converter WSQ → JPEG

```java
InputFile inputFile = InputFile.builder()
        .name("impressao_digital.wsq")
        .content(wsqBytes)
        .build();

ProcessedImage resultado = imageService.convertWsqToJpeg(inputFile);
System.out.println("Formato: " + resultado.getFormat()); // JPEG

byte[] jpegBytes = resultado.getContent();
```
Conversão de Formato (PNG ↔ JPEG)

```java
InputFile inputFile = InputFile.builder()
        .name("imagem.png")
        .content(imagemBytes)
        .build();

ProcessedImage resultado = imageService.convertFormat(inputFile, "JPEG");
System.out.println("Formato convertido: " + resultado.getFormat());
```


