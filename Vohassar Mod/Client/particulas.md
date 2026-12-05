---
tipo: mecanica
status: em-andamento
verificacao: manual
atualizado: 2026-12-05
---
# Partículas

## Regra

Um único tipo, `vohasarpro:vohasar_particles` (`SimpleParticleType` com `overrideLimiter = true`). O provider é registrado no cliente em `VohasarParticles.Provider` e o Chisel solta 5 partículas acima do bloco ao converter.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/particle/ModParticles.java` | registro do tipo |
| `src/main/java/net/galak/vohasar/particle/VohasarParticles.java` | provider do cliente |
| `src/main/java/net/galak/vohasar/Vohasar.java` (`ClientModEvents`) | `RegisterParticleProvidersEvent` |
| `src/main/java/net/galak/vohasar/item/custom/ChiselItem.java` | emissão no uso |
| `src/main/resources/assets/vohasarpro/particles/` | textura e definição |

## Como verificar

1. No jogo: usar o Chisel em um bloco suportado e confirmar as partículas subindo.
2. `/particle vohasarpro:vohasar_particles` e conferir que o tipo existe.

## Pendências

Sem gametest (renderização é cliente); verificação só manual.
