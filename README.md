# Sistema de Reservas do Campus — Áreas Esportivas

Projeto de Programação Orientada a Objetos (Java 25 LTS), feito para a avaliação da 2ª unidade.

## Integrantes
- Alysson de Souza Silva
- João Victor Oliveira da Silva 

## Domínio escolhido
Áreas esportivas: `AreaEsportiva` (classe abstrata), `Quadra`, `CampoDeFutebol` e `SalaDeGinastica`.

## Funcionalidades
- Cadastro de áreas esportivas com código único, nome e capacidade.
- Reserva com solicitante, data, horário e finalidade.
- Validação de duração máxima e horário de funcionamento de cada tipo.
- Verificação de conflito de horários no mesmo espaço e dia.
- Cancelamento pelo número da reserva.
- Consulta da agenda de uma data.
- Consulta do total de horas por área e da quantidade de solicitantes diferentes.
- Salvamento e carregamento dos dados em dois arquivos CSV na pasta `dados`.

## Regras definidas pela dupla
| Tipo | Duração máxima | Funcionamento | Antecedência mínima (extra) |
|---|---:|---|---:|
| Quadra | 120 minutos | 07:00–22:00 | 0 dia |
| Campo de Futebol | 180 minutos | 06:00–20:00 | 2 dias |
| Sala de Ginástica | 120 minutos | 08:00–21:00 | 1 dia |

Os limites de duração e funcionamento são definidos nas subclasses e acessados pelo gerenciador por polimorfismo. A antecedência mínima é o requisito desejado do capítulo 14.

## Como compilar e executar
Na pasta principal do projeto:

```
javac -d out $(find src -name '*.java')
java -cp out br.edu.ifpe.reservas.app.App
```

É necessário Java 25 ou versão compatível com `record` e `Path.of`.

## Organização
- `modelo`: áreas, reservas, interface e record de resumo.
- `excecao`: exceções personalizadas.
- `servico`: regras de negócio e coleções.
- `persistencia`: leitura e escrita dos CSV.
- `app`: menu e interação com o usuário.

## Conceitos demonstrados
Encapsulamento, construtores, herança, sobrescrita, polimorfismo, classe abstrata, interface, método sobrecarregado, `record`, `ArrayList`, `HashSet`, dois `HashMap`, exceções verificadas, pacotes e imports. Também foram utilizados `java.time` e arquivos CSV em UTF-8 como conteúdo desejado dos capítulos 14 e 15.

## Apoio de ferramentas
ChatGPT foi utilizado como apoio para estruturar e revisar o código. Os integrantes devem revisar, adaptar e compreender todas as partes antes da entrega e da apresentação.
