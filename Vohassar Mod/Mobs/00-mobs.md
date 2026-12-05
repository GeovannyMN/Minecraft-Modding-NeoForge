---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Mobs

## O que é

A hierarquia de entidades do mod e os mobs que a usam. Hoje existe **1 dos 8** planejados: a capivara. O plano completo dos oito vive em [[Mobs/escopo|escopo]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Mobs/hierarquia-e-mobspec\|hierarquia-e-mobspec]] | em-andamento | três raízes abstratas, `MobSpec`, atributos em inteiros |
| [[Mobs/capivara\|capivara]] | em-andamento | descansa sozinha, reproduz com raízes, troca minério bruto |
| [[Mobs/escopo\|escopo]] | plano | os 8 mobs planejados, fases 0–9, riscos |

## Estado

A capivara existe ponta a ponta: registro, ovo de spawn, atributos, IA, modelo/renderer, loot e gametests. Os outros sete mobs do plano não têm código.

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — nota central + notas curtas.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/` | `ModEntities`, `MobSpec`, `AttributeProfile`, `VohasarMob`, `BarteringMob` |
| `src/main/java/net/galak/vohasar/entity/custom/` | bases abstratas e `CapivaraMob` |
| `src/main/java/net/galak/vohasar/entity/ai/` | goals próprios (`RestWhenAloneGoal`) |
| `src/main/java/net/galak/vohasar/client/render/` | `CapivaraRenderer` |
| `src/main/java/net/galak/vohasar/gametest/EntityGameTests.java` | testes de entidade |
