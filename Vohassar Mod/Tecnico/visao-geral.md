---
tipo: referencia
status: pronto
atualizado: 2026-12-05
---
# Visão geral

## Para que serve

O que o mod é **hoje**, para orientar quem chega sem contexto. Muda quando o escopo muda — não a cada tarefa. Estado de execução fica no painel `00-inicio`, não aqui.

## O mod

Vohasar (`vohasarpro`, versão 0.0.1, autor Galak) é um mod NeoForge 1.21.1 de temática brasileira/amazônica: comidas e culturas nativas, um metal próprio (vohasarite) com tier acima de netherite, encantamentos inspirados em Tupã, uma aba de conquistas própria e uma capivara como primeiro mob.

O que existe e funciona:

- **Comidas:** 7 comidas, todas com fonte no survival — guaraná, açaí, batata-doce e mandioca em baús de vila; as duas raízes plantáveis; as duas assadas; chocolate quente craftável.
- **Metal:** minério nas três dimensões, bloco, conjunto decorativo completo, ferramentas e armadura de vohassaryte.
- **Itens mágicos:** Blink Wand (dash com 3 cargas, HUD e conquista de altura) e Chisel (transforma 5 blocos).
- **Encantamentos:** Tupã's Wrath (raio no ataque) e Swift Step (Speed por peça de armadura).
- **Conquistas:** aba "Vohasar" com 2 conquistas implementadas de uma capacidade planejada de 10.
- **Mobs:** 1 de 8 — capivara, com pastoreio, descanso, reprodução e escambo.
- **Mundo:** palmeira de vohasar (muda, tronco, folhas, tábuas) e o conjunto de blocos decorativos.

## Fora do escopo atual

- GeckoLib, sons próprios e pelagens próprias (decisão do plano de mobs).
- Chefe de dimensão e dimensão nova.
- Loot exclusivo de progressão.

## Onde está no código

| Caminho | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/Vohasar.java` | entrada do mod, registro de tudo |
| `src/main/java/net/galak/vohasar/VohasarClient.java` | lado cliente |
| `gradle.properties` | id, versão, NeoForge 21.1.211, mappings Parchment |
