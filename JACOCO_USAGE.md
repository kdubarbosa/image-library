# Guia de Uso do JaCoCo - Cobertura de Testes

## 🎯 O que é JaCoCo?

JaCoCo (Java Code Coverage) é uma ferramenta para medir a cobertura de testes do seu código Java. Ele mostra quais linhas, branches e métodos foram executados durante os testes.

## 🚀 Comandos Principais

### 1. Executar testes e gerar relatório de cobertura

```bash
mvn clean test
```

Este comando:
- Limpa builds anteriores
- Executa todos os testes
- Gera automaticamente o relatório JaCoCo

### 2. Gerar apenas o relatório (sem executar testes novamente)

```bash
mvn jacoco:report
```

### 3. Verificar se a cobertura atende aos requisitos mínimos

```bash
mvn jacoco:check
```

Este comando falha se a cobertura for menor que 70% (configurado no pom.xml).

### 4. Executar build completo com verificação de cobertura

```bash
mvn clean verify
```

## 📊 Visualizando os Relatórios

Após executar `mvn clean test`, o relatório será gerado em:

```
target/site/jacoco/index.html
```

### Abrir o relatório no navegador:

**macOS:**
```bash
open target/site/jacoco/index.html
```

**Linux:**
```bash
xdg-open target/site/jacoco/index.html
```

**Windows:**
```bash
start target/site/jacoco/index.html
```

## 📈 Entendendo as Métricas

O relatório JaCoCo mostra várias métricas de cobertura:

### 🟢 **Instructions (Instruções)**
- Medida mais básica: instruções de bytecode executadas
- **Verde**: Instruções cobertas
- **Vermelho**: Instruções não cobertas
- **Amarelo**: Parcialmente cobertas

### 🔀 **Branches (Ramificações)**
- Caminhos de decisão (if, switch, loops)
- Mostra quantos caminhos foram testados

### 📦 **Classes, Métodos e Linhas**
- Classes: Quantas classes têm pelo menos um método testado
- Métodos: Quantos métodos foram executados
- Linhas: Quantas linhas de código foram executadas

### 🎯 **Cyclomatic Complexity**
- Medida da complexidade do código
- Quanto maior, mais difícil de testar

## 🎨 Cores no Relatório

- **Verde** 🟢: Bem coberto (>80%)
- **Amarelo** 🟡: Cobertura média (50-80%)
- **Vermelho** 🔴: Baixa cobertura (<50%)

## ⚙️ Configuração Atual

### Cobertura Mínima Exigida
- **70% de cobertura de linhas** por pacote

### Classes Excluídas da Análise
- `*Application.class` (classe principal do Spring Boot)
- `model/**` (POJOs/DTOs com Lombok)
- `exception/**` (classes de exceção)

## 📋 Exemplo de Workflow

```bash
# 1. Execute os testes e gere o relatório
mvn clean test

# 2. Abra o relatório no navegador
open target/site/jacoco/index.html

# 3. Navegue pelos pacotes para ver detalhes
# - Clique em um pacote para ver suas classes
# - Clique em uma classe para ver o código colorido
# - Verde = testado, Vermelho = não testado

# 4. Verifique se atende aos requisitos mínimos
mvn jacoco:check
```

## 🎯 Metas de Cobertura Recomendadas

- **Classes de Serviço**: 80-90%
- **Classes de Processamento**: 85-95%
- **Controllers**: 70-80%
- **Utilities**: 90-100%
- **Models/DTOs**: Podem ser excluídos (apenas getters/setters)

## 🔧 Personalizando a Configuração

Para alterar a cobertura mínima exigida, edite o `pom.xml`:

```xml
<limit>
    <counter>LINE</counter>
    <value>COVEREDRATIO</value>
    <minimum>0.70</minimum> <!-- Altere este valor -->
</limit>
```

### Opções de Counter:
- `LINE`: Cobertura de linhas
- `BRANCH`: Cobertura de ramificações
- `METHOD`: Cobertura de métodos
- `CLASS`: Cobertura de classes
- `INSTRUCTION`: Cobertura de instruções
- `COMPLEXITY`: Complexidade ciclomática

## 🐛 Troubleshooting

### Relatório não foi gerado?
```bash
# Limpe completamente o projeto
mvn clean
rm -rf target/

# Execute novamente
mvn test
```

### Cobertura zerada?
- Verifique se os testes estão executando: `mvn test -X` (modo debug)
- Verifique se há exclusões demais no `pom.xml`

### Build falha na verificação de cobertura?
- Execute `mvn jacoco:report` para ver os números atuais
- Ajuste o `<minimum>` no `pom.xml` ou adicione mais testes

## 📚 Recursos Adicionais

- [Documentação Oficial JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/)
- [JaCoCo Maven Plugin](https://www.jacoco.org/jacoco/trunk/doc/maven.html)

---

**Dica**: Execute `mvn clean test` regularmente durante o desenvolvimento para monitorar sua cobertura de testes! 🚀

