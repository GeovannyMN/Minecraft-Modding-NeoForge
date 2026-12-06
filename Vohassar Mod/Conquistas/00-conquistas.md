---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Conquistas

## O que é

A aba "Vohasar" na tela de conquistas, com raiz própria e duas conquistas implementadas de uma capacidade planejada de 10. O procedimento para adicionar uma nova está em [[Conquistas/como-adicionar-conquista|como-adicionar-conquista]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Conquistas/aba-vohasar\|aba-vohasar]] | em-andamento | raiz, declaração, capacidade 10 e testes |
| [[Conquistas/sabor-brasileiro\|sabor-brasileiro]] | em-andamento | comer as 7 comidas do mod |
| [[Conquistas/voahassando-alto\|voahassando-alto]] | em-andamento | usar a Blink Wand a Y ≥ 100 |
| [[Conquistas/como-adicionar-conquista\|como-adicionar-conquista]] | pronto | referência operacional migrada de `docs/conquistas.md` |

## Estado

Duas conquistas declaradas: `sabor_brasileiro` (challenge) e `voahassando_alto` (task, concedida por código). Ambas ficam na raiz de `advancement/`, não em `conquistas/`, porque renomear mudaria o id e os jogadores perderiam o progresso.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/resources/data/vohasarpro/advancement/` | arquivos das conquistas |
| `src/main/java/net/galak/vohasar/advancement/AchievementTab.java` | raiz, capacidade e lista declarada |
| `src/main/java/net/galak/vohasar/advancement/AdvancementAwards.java` | porta única para conquista concedida por código |
| `src/main/java/net/galak/vohasar/gametest/AchievementTabGameTests.java` | testes da aba |
| `src/test/java/net/galak/vohasar/regression/AchievementTabAssetsTest.java` | teste de assets |
