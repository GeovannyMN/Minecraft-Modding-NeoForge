---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Técnico

## O que é

Tudo que sustenta o mod sem ser conteúdo de jogo: datagen, suíte de testes, build e CI, configuração, componentes de dados e as decisões estruturais do projeto. Nada aqui aparece para o jogador por si só, mas quebrar qualquer uma dessas peças quebra o resto.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Tecnico/datagen\|datagen]] | em-andamento | `./gradlew runData` gera `src/generated/resources`; nada de editar gerado à mão |
| [[Tecnico/config-e-componentes\|config-e-componentes]] | em-andamento | 4 opções em `Config` e os data components do Blink Wand |
| [[Tecnico/testes\|testes]] | pronto | 73 gametests em 7 classes + 3 testes de regressão |
| [[Tecnico/build-e-ci\|build-e-ci]] | pronto | `./gradlew build`, JDK 21, GitHub Actions |
| [[Tecnico/decisoes-da-vault\|decisoes-da-vault]] | pronto | por que a vault é a fonte da verdade e como o estado é registrado |

## Estado

O projeto compila com `./gradlew build` e a suíte roda em três alvos: `runData` (datagen), `test` (JUnit de regressão sobre assets gerados) e `runGameTestServer` (comportamento no jogo). O CI só roda `./gradlew build`, então gametest não quebra PR.

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — fonte da verdade, estado como propriedade e separação item/equipamento.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/datagen/` | 10 providers de datagen |
| `src/main/java/net/galak/vohasar/gametest/` | 7 classes de gametest |
| `src/test/java/net/galak/vohasar/regression/` | 3 testes JUnit de assets gerados |
| `src/main/java/net/galak/vohasar/Config.java` | opções do mod |
| `src/main/java/net/galak/vohasar/component/` | data components |
| `.github/workflows/build.yml` | CI |
