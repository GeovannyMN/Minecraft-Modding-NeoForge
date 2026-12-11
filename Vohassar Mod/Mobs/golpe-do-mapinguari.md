---
tipo: decisao
status: em-andamento
atualizado: 2026-12-11
---
# Golpe do Mapinguari

## Decisão

O Mapinguari bate **25 de dano a cada 60 ticks** (3 s), com `PacedMeleeAttackGoal` a velocidade 1,0. O plano (§3) previa 10 de dano com a cadência vanilla de 20 ticks; o ajuste aconteceu em 2026-12-11, na revisão da fase 6.

A identidade do mob passou a ser: **grande, lento, deixa o alvo mais lento e dói muito por golpe**.

## Por quê

- **Dano alto por golpe.** Com 210‰ de velocidade, o Mapinguari nunca alcança o jogador. O dano de 10 quase não se sentia quando um golpe acertava. Com 25, errar um golpe dele custa caro.
- **Cadência longa.** 25 de dano no ritmo vanilla (20 ticks) vira uma fonte de dano contínua. 60 ticks dão 3 s de abertura entre golpes, e é essa janela que transforma o bicho em luta de esquiva, não de troca.
- **Os três efeitos se somam sem números escondidos.** A velocidade de 210‰ explica a aproximação lenta, a Lentidão II por 120 ticks explica o alvo travado e o 25 do `SPEC` explica o dano. Nenhum dos três precisa de código especial.
- **O `PacedMeleeAttackGoal` já existia** (fase 2, Tupã-Raiv). A fase 6 só passou a usá-lo; nenhuma IA nova entrou.

## Alternativas rejeitadas

- **10 de dano com cadência vanilla:** o tanque não ameaçava; a luta virava só "andar em volta de um bicho devagar".
- **25 de dano com cadência vanilla:** três vezes mais dano por segundo que o Tupã-Raiv (5 de dano a cada 40 ticks) num bicho que não pode ser empurrado.
- **Dano extra dentro do `nextHitEffect`:** deixaria o golpe com 10 no `SPEC` e 15 escondidos na Lentidão, o que quebra a regra de que os números de balanceamento vêm do `SPEC`.
- **Um goal de ataque mais lento (velocidade 0,6):** deixaria o bicho quase parado ao atacar, não mais lento entre golpes.

## Consequências

- `MapinguariMob.ATTACK_INTERVAL_TICKS = 60` e o dano 25 no `SPEC` são os dois números a mexer para rebalancear; `mapinguari_hit_causes_lethargy` falha se algum deles mudar.
- O Mapinguari passa a ser o mob com o maior dano por golpe do ramo hostil (25, contra 14 do Guardião planejado) — se o Guardião subir, a nota da §3 muda junto.
- A luta depende de esquiva: um golpe a cada 3 s pede que o jogador saia do alcance depois de bater. Sem `runClient`, isso ainda não foi testado em jogo.
