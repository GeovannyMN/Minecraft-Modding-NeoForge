---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-09
---
# Mobs

## O que é

A hierarquia de entidades do mod e os mobs que a usam. Hoje existem **5 dos 8** planejados: a capivara e a arara (ramo passivo), o Tupã-Raiv e o Curupira (ramo hostil) e o boto (ramo aquático). O plano completo dos oito vive em [[Mobs/escopo|escopo]].

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Mobs/hierarquia-e-mobspec\|hierarquia-e-mobspec]] | em-andamento | três raízes abstratas, `MobSpec`, atributos em inteiros |
| [[Mobs/capivara\|capivara]] | em-andamento | segue o líder do rebanho, descansa sozinha, reproduz com raízes, troca minério bruto |
| [[Mobs/tupa-raiv\|tupa-raiv]] | em-andamento | persegue de longe, golpe a cada 40 ticks, descarga com dano extra e Lentidão |
| [[Mobs/curupira\|curupira]] | em-andamento | bate e recua 4 blocos, Cegueira ao acertar, 90 de vida |
| [[Mobs/arara\|arara]] | em-andamento | voa, empoleira em tronco, domestica com guaraná e vai ao ombro |
| [[Mobs/boto\|boto]] | em-andamento | nada, ar limitado, sobe para respirar |
| [[Mobs/escopo#Etapas\|escopo]] | em-andamento | fases 0–5 concluídas; fase 6 (Mapinguari) é a próxima |
| [[Mobs/escopo\|escopo]] | plano | os 8 mobs planejados, fases 0–9, riscos |

## Estado

Capivara, Tupã-Raiv, Curupira, Arara e boto existem ponta a ponta: registro, ovo de spawn, atributos, IA, modelo/renderer, loot e gametests. Os outros três mobs do plano não têm código. Nenhum deles foi visto em jogo (`runClient` não rodado).

## Decisões

- [[Tecnico/decisoes-da-vault|Decisões da vault]] — nota central + notas curtas.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/` | `ModEntities`, `MobSpec`, `AttributeProfile`, `VohasarMob`, `BarteringMob` |
| `src/main/java/net/galak/vohasar/entity/custom/` | bases abstratas (incluindo `AbstractVohasarWaterAnimal` e `AbstractVohasarShoulderAnimal`), `CapivaraMob`, `TupaRaivMob`, `CurupiraMob`, `AraraMob` e `BotoMob` |
| `src/main/java/net/galak/vohasar/entity/ai/` | goals próprios (`RestWhenAloneGoal`, `FollowHerdLeaderGoal`, `HitAndRunMeleeGoal`, `PacedMeleeAttackGoal`, `PerchOnLogGoal`, `FollowTamedOwnerGoal`, `SurfaceForAirGoal`) |
| `src/main/java/net/galak/vohasar/client/model/` e `client/render/` | rigs `QuadrupedVohasarModel`/`HumanoidVohasarModel`/`TupaRaivModel`/`AraraModel`/`BotoModel`, animações e renderers, com `HumanoidVohasarRenderer` como base dos dois hostis |
| `src/main/java/net/galak/vohasar/gametest/EntityGameTests.java` | testes de entidade |
