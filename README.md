# Jldep

Jldep é uma ferramenta de linha de comando simples para criar, compilar e executar pequenos projetos Java com dependências JAR locais.
Essa ferramenta foi construída visando a facilidade do uso para construção de aplicações simples com dependências JAR locais.

## Requisitos

- JDK 25 instalado.
- Os comandos `java` e `javac` disponíveis no `PATH`.

## Comandos

### Criar um projeto

```shell
jldep init meu-projeto
```

Se o nome for omitido, o projeto será criado como `my-app`. A estrutura inicial contém:

O arquivo `jldep.xml` guarda o nome e a versão do projeto, a classe principal, os diretórios utilizados e as dependências registradas.

### Adicionar uma dependência local

Execute o comando dentro do diretório do projeto:

```shell
jldep add <caminho/arquivo/jar>
```

Esse comando adiciona o JAR especificado na pasta `.deps`.

### Compilar e executar

Ainda dentro do diretório do projeto:

```shell
jldep run
```

O comando procura arquivos `.java` no diretório de fontes, compila-os para `build` e executa a classe principal definida no `jldep.xml`. Todos os arquivos JAR presentes em `.deps` são incluídos no classpath.

Também é possível escolher outra classe principal para uma execução:

```shell
jldep run --main com.exemplo.OutraClasse
```

flag --main ou -m.
