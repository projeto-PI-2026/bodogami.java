# KAN-134 — Migração para Spring Data JPA

A camada financeira foi convertida para Spring Data JPA. Não há uso direto de `JdbcTemplate`, `BeanPropertyRowMapper`, `KeyHolder` ou SQL manual nos fontes Java da aplicação.

## Alterações

- `ClienteFinanceiroRepository` agora é uma interface que estende `JpaRepository<Multa, Integer>`.
- As consultas de multas utilizam JPQL e métodos derivados.
- A seleção de multas para quitação utiliza bloqueio pessimista (`PESSIMISTIC_WRITE`) para evitar duas quitações simultâneas da mesma multa.
- `AssinaturaRepository` consulta os planos ativos por cliente.
- `AluguelRepository` fornece consultas e contagens por cliente.
- `PagamentoRepository` consulta pagamentos relacionados ao cliente por JPA.
- A criação de pagamentos usa `saveAndFlush`; a atualização das multas altera as entidades gerenciadas e usa `save`.
- A montagem dos DTOs de aluguéis, inadimplentes e histórico passou a ocorrer na camada de serviço a partir das entidades JPA.
- A identificação do funcionário continua vindo do `Authentication` preenchido pelo filtro JWT.

## Regras preservadas

- Qualquer multa com status `PENDENTE` caracteriza inadimplência.
- A quitação pode ser `PARCIAL` ou `TOTAL`.
- O valor parcial é distribuído na ordem de vencimento das multas.
- O funcionário deve existir e estar ativo.
- O número do comprovante é único; conflitos são tratados como HTTP 409.
- O histórico reúne aluguéis, multas, pagamentos e assinaturas.

## Observação sobre a validação

A conversão foi revisada estaticamente, inclusive a ausência de imports e chamadas a `JdbcTemplate` nos fontes Java. A execução do Maven não foi concluída neste ambiente porque o Maven Wrapper precisou baixar o Maven e o repositório externo não estava acessível. Portanto, execute `mvnw.cmd test` no Windows (ou `./mvnw test` no Linux/macOS) para confirmar a compilação e os testes no seu ambiente.
