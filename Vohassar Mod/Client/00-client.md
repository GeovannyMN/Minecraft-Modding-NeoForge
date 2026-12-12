---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-11
---
# Client

## O que é

Tudo que só existe no lado cliente: HUD da Blink Wand, partículas, os rigs e renderers dos seis mobs, animações e predicados de modelo.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Client/hud-blink-wand\|hud-blink-wand]] | em-andamento | três pips acima da hotbar, um por carga |
| [[Client/particulas\|particulas]] | em-andamento | partícula `vohasar_particles`, usada pelo Chisel |
| [[Client/modelo-e-animacoes\|modelo-e-animacoes]] | em-andamento | rigs dos seis mobs, animações, camada emissiva e escala por hitbox |

## Estado

Providers de partícula e camada de HUD ficam em `Vohasar.ClientModEvents`; as camadas de modelo e os renderers dos seis mobs, em `VohasarClient`. Cada mob de terra tem rig próprio; `QuadrupedVohasarModel` e `HumanoidVohasarModel` ficam como base dos rigs quadrúpedes e humanoides, e nenhum deles foi visto em jogo.

## Decisões

- [[Client/texturas-dos-rigs|texturas-dos-rigs]] — 64×64 só para rigs que cabem em 4096 texels; arara, curupira, mapinguari e Tupã-Raiv ficam 128×128.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/VohasarClient.java` | entrada do cliente |
| `src/main/java/net/galak/vohasar/client/` | HUD, modelo e renderer |
| `src/main/java/net/galak/vohasar/particle/` | tipos de partícula |
