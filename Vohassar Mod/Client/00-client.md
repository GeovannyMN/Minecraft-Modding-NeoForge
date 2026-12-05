---
tipo: sistema
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-05
---
# Client

## O que é

Tudo que só existe no lado cliente: HUD da Blink Wand, partículas, modelo e renderer da capivara, animações e predicados de modelo.

## Mecânicas

| Nota | Status | Resumo |
|---|---|---|
| [[Client/hud-blink-wand\|hud-blink-wand]] | em-andamento | três pips acima da hotbar, um por carga |
| [[Client/particulas\|particulas]] | em-andamento | partícula `vohasar_particles`, usada pelo Chisel |
| [[Client/modelo-e-animacoes\|modelo-e-animacoes]] | em-andamento | modelo quadrúpede, renderer e `AnimationSet` |

## Estado

O cliente registra providers de partícula e a camada de GUI no `Vohasar.ClientModEvents`; o modelo da capivara usa o template vanilla de quadrúpede e o ovo de spawn usa `template_spawn_egg`.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/VohasarClient.java` | entrada do cliente |
| `src/main/java/net/galak/vohasar/client/` | HUD, modelo e renderer |
| `src/main/java/net/galak/vohasar/particle/` | tipos de partícula |
