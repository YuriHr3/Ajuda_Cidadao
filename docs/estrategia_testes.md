# Estratégia de testes e técnicas de caixa-preta

## Pirâmide aplicada

- **Unitários:** modelos, validação, registro, repository e ViewModel com Fakes.
- **Integração:** DAO Room in-memory, executado no emulador via runner ADB.
- **E2E equivalente:** roteiro automatizado por ADB no emulador, com screenshots de login, cadastro, lista, detalhe e reinício.

## Particionamento de equivalência e limites

| Regra | Classes de equivalência | Casos executados |
|---|---|---|
| Título | Válido não vazio; inválido vazio; inválido apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Descrição | Válida não vazia; inválida vazia; inválida apenas espaços | Unitários e tela de cadastro desabilitada sem preenchimento |
| Localização | Nula/vazia; texto válido | Unitários e cadastro real |
| Busca | Título correspondente; título inexistente | Implementação e cenário Gherkin; sem teste UI automatizado específico |

Os limites executados são comprimento zero e cadeia composta apenas por espaços. Não existem limites máximos de texto no produto; portanto, não se declara análise de máximo sem uma regra de negócio correspondente.

## Casos de caixa-preta

| ID | Objetivo | Entrada/ação | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CP-01 | Registrar demanda válida | Título e descrição preenchidos | Demanda é listada como `RECEBIDA` | Observado no emulador | Aprovado |
| CP-02 | Bloquear cadastro sem obrigatórios | Título e descrição vazios | Botão de registro desabilitado | Observado no emulador | Aprovado |
| CP-03 | Rejeitar texto em branco | Título ou descrição apenas com espaços | Não persistir demanda | Coberto por testes unitários | Aprovado |
| CP-04 | Consultar demanda persistida | Abrir lista após registro | Card contém a demanda registrada | Observado no emulador | Aprovado |
| CP-05 | Ver detalhes | Selecionar card da demanda | Exibir campos da demanda | Observado no emulador | Aprovado |
| CP-06 | Preservar dados após reinício | Encerrar e reabrir o app | Lista pode ser acessada sem crash e mantém dados locais | Observado no emulador | Aprovado |
| CP-07 | Enumeração inválida | Categoria/status fora dos enums | Não aplicável pela UI, que só oferece valores do enum | Não há entrada pública para executar | Não aplicável |

Os resultados observados em CP-01, CP-02, CP-04, CP-05 e CP-06 possuem capturas em `docs/evidencias/`; CP-03 é exercido pelos testes de `ValidarDemandaUseCase`.

## Cobertura

A configuração AGP gerou a tarefa `createDebugUnitTestCoverageReport`, mas sua execução exigiu baixar `org.jacoco.agent:0.8.14` do Maven Central. A rede estava indisponível e o artefato não estava em cache. A alteração transitória foi removida para não degradar o build offline. A meta de 70% permanece não medida, não concluída.
