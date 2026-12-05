---
tipo: mecanica
status: em-andamento
verificacao: manual
atualizado: 2026-12-05
---
# Modelo e animações

## Regra

A capivara usa `QuadrupedVohasarModel` (template quadrúpede vanilla adaptado) e `CapivaraRenderer`. As animações vivem em `AnimationSet`, em `client.model`, porque `AnimationDefinition` é `@OnlyIn(Dist.CLIENT)` — por isso animação **não** faz parte da interface `VohasarMob`, que carrega só dado de registro.

O ovo de spawn usa o modelo `template_spawn_egg`, então não tem modelo próprio.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/client/model/QuadrupedVohasarModel.java` | geometria e textura |
| `src/main/java/net/galak/vohasar/client/model/AnimationSet.java` | definições de animação |
| `src/main/java/net/galak/vohasar/client/render/CapivaraRenderer.java` | renderer registrado |
| `src/main/java/net/galak/vohasar/VohasarClient.java` | registro do renderer |
| `src/main/resources/assets/vohasarpro/textures/entity/` | textura da capivara |

## Como verificar

1. No jogo: `/summon vohasarpro:capivara` e conferir escala (0,9 × 0,9), textura e pose de descanso (`Pose.SITTING`).
2. Verificar que o ovo de spawn usa o modelo vanilla.

## Pendências

Três animações keyframed (`idle`, `walk`, `sit`); faltam `eat` e a reação à troca. Nenhum outro mob usa `AnimationSet` ainda.
