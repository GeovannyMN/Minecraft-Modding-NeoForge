---
tipo: mecanica
status: em-andamento
verificacao: manual
atualizado: 2026-12-05
---
# HUD da Blink Wand

## Regra

Com a varinha na mão principal **ou** na secundária, três pips (9×3 px, 3 px de espaço) aparecem acima da hotbar, centralizados. Cada pip mostra o progresso da própria carga: cheio e claro = dash disponível; parcial = recarregando.

O HUD lê os tempos absolutos de recarga do data component no stack, então não há pacote nem estado espelhado no cliente — o mesmo dado que o servidor usa para decidir a carga.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/client/BlinkWandHud.java` | desenho dos pips |
| `src/main/java/net/galak/vohasar/Vohasar.java` (`ClientModEvents`) | registro em `RegisterGuiLayersEvent`, acima da barra de XP |
| `src/main/java/net/galak/vohasar/item/custom/BlinkWandItem.java` | `rechargeTimes`, `rechargeTicks`, `MAX_CHARGES` |

## Como verificar

1. No jogo: usar uma carga e observar o pip enchendo; gastar as três e ver os três enchendo em paralelo.
2. Guardar a varinha e confirmar que o HUD desaparece; colocar na offhand e confirmar que ele volta.

## Pendências

Sem gametest (HUD é cliente); verificação só manual.
