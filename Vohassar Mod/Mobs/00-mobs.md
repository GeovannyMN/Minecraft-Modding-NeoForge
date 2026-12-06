---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-06
---
# Mobs

## O que é

A hierarquia de entidades do mod e os mobs que a usam. Hoje existem **2 dos 8** planejados: a capivara (ramo passivo) e o Tupã-Raiv (ramo hostil). O plano completo dos oito vive em [[Mobs/escopo|escopo]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Mobs/hierarquia-e-mobspec\|hierarquia-e-mobspec]] | em-andamento | três raízes abstratas, `MobSpec`, atributos em inteiros |
| [[Mobs/capivara\|capivara]] | em-andamento | descansa sozinha, reproduz com raízes, troca minério bruto |
| [[Mobs/escopo#Etapas\|escopo]] | em-andamento | Tupã-Raiv: perseguição, descarga elétrica, loot 0–2 vohasarite |
| [[Mobs/escopo\|escopo]] | plano | os 8 mobs planejados, fases 0–9, riscos |

## Estado

Capivara e Tupã-Raiv existem ponta a ponta: registro, ovo de spawn, atributos, IA, modelo/renderer, loot e gametests. Os outros seis mobs do plano não têm código. Nenhum dos dois foi visto em jogo (`runClient` não rodado).

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — nota central + notas curtas.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/` | `ModEntities`, `MobSpec`, `AttributeProfile`, `VohasarMob`, `BarteringMob` |
| `src/main/java/net/galak/vohasar/entity/custom/` | bases abstratas, `CapivaraMob` e `TupaRaivMob` |
| `src/main/java/net/galak/vohasar/entity/ai/` | goals próprios (`RestWhenAloneGoal`) |
| `src/main/java/net/galak/vohasar/client/model/` e `client/render/` | rigs `QuadrupedVohasarModel`/`HumanoidVohasarModel` e os renderers |
| `src/main/java/net/galak/vohasar/gametest/EntityGameTests.java` | testes de entidade |
