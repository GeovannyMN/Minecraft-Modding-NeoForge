---
tipo: plano
status: plano
atualizado: 2026-12-11
etapa-atual: "balanceamento fechado; implementação da fase 7 ainda não começou"
---
# Plano do Guardião

## Objetivo

Fixar os números do Guardião (fase 7 de [[Mobs/escopo|escopo]]) antes de escrever o `GuardiaoMob`, partindo do que os três hostis prontos mostram em código — Tupã-Raiv (5 + 2 de descarga a cada 2 s), Curupira (4 com recuo) e Mapinguari (25 a cada 3 s, ajuste de 2026-12-11, ver [[Mobs/golpe-do-mapinguari|golpe do Mapinguari]]).

A §3 do escopo previa 200 de vida e 14 de dano com "attackCooldown longo". Contra os valores que estão em prática, isso deixaria o mini-boss batendo **mais fraco que o tanque** por segundo (~7 de dano/s contra 8,3/s do Mapinguari) e com uma luta de quase 70 s de espada parada, sem adds.

## Valores propostos

| Campo | §3 do escopo | Proposta |
|---|---|---|
| Vida | 200 | **140** |
| Dano | 14 | **20** |
| Cadência | "longa" (sem número) | **40 ticks** (2 s), igual ao Tupã-Raiv |
| Armadura / dureza | 20 / 8 | 20 / 8 (teto vanilla, §10) |
| Velocidade | 250‰ | **270‰** |
| Follow | 40 | 40 |
| Resistência a knockback | não definida | 1 |
| XP | 50 | 50 |
| Hitbox | base humanoide 1,8 | **1,8 × 2,5** |

Por quê:

- **140 de vida:** ~74 golpes de espada de vohassaryte sem encantamento (~46 s) e ~47 com Sharpness V (~29 s). É 1,75× a luta do Mapinguari (80 de vida, ~26 s). As 200 do plano passavam de 66 s.
- **20 de dano a cada 2 s:** 10 de dano por segundo no papel e ~2,6/s num jogador com o conjunto completo (25 de defesa, 4,5 de dureza) — o mesmo patamar do Mapinguari (2,7/s). O que escala é o tempo: a luta dura o dobro, então o dano total recebido dobra.
- **270‰:** o jogador corre a 280‰. O Guardião não alcança quem corre, mas para de perder para quem só anda. Com 250‰ ele nunca fecha a distância.
- **Hitbox 1,8 × 2,5:** precisa ler como maior que o Mapinguari (2,0). Pela regra da fase 6, o rig deve ter exatamente 40 unidades (chão em y=24, topo em y=-16) para o renderer não precisar de escala.

## Ciclo de efeitos

`nextHitEffect` devolve `hitEffects.get(cycle++ % 3)`, um efeito por acerto, como a §2.3 descreve: o ciclo é configuração, não uma IA nova.

| Ordem | Efeito | Duração |
|---|---|---|
| 1 | Descarga: +2 de dano e Lentidão I | 40 ticks (2 s) |
| 2 | Cegueira (do Curupira) | 60 ticks (3 s) |
| 3 | Letargia curta: Lentidão II | **80 ticks (4 s)** |

Com 2 s entre golpes o ciclo inteiro leva 6 s. A Lentidão II cai a cada 6 s e dura 4 s: o jogador fica lento, mas sempre tem 2 s de janela para sair de perto. Copiar os 120 ticks do Mapinguari travaria o jogador o tempo todo.

## Fora de escopo

- Invocação de adds: o mini-boss do escopo é só `SPEC` + ciclo de efeitos.
- Regra de tier acima de 20 de armadura (`LivingIncomingDamageEvent`): continua adiada para a fase 9 (§10).
- Spawn natural do Guardião: fase 9, como os outros hostis.
- Ataque à distância: o plano é melee com pausas.

## Etapas

- [ ] Criar `GuardiaoMob` com o `SPEC` desta nota (`AttributeProfile(140, 20, 20, 8, 40, 270, 0, 1)`), XP 50 e hitbox 1,8 × 2,5.
- [ ] `addCombatGoals` com `PacedMeleeAttackGoal(this, 1.0, ATTACK_INTERVAL_TICKS)` e `ATTACK_INTERVAL_TICKS = 40` como constante da classe.
- [ ] `nextHitEffect` com o ciclo de três efeitos; a descarga zera `invulnerableTime` antes do `hurt`, senão o dano extra cai no mesmo tick.
- [ ] Lista de efeitos `static final` no corpo da classe: `registerGoals` roda antes do construtor da subclasse.
- [ ] Rig próprio de 40 unidades com os nomes de parte do rig humanoide, textura e renderer (sem escala).
- [ ] Ligações ponta a ponta: `ModEntities`, ovo de spawn, aba criativa, loot (vohassaryte garantido), tag `hostile_mobs`, lang `en_us`/`pt_br`.
- [ ] Gametest com cadência de 40 ticks, ordem dos três efeitos nos três primeiros acertos, knockback e atributos do `SPEC`.
- [ ] `./gradlew runData`, `./gradlew test`, `./gradlew runGameTestServer` e `vault-check` antes de fechar a fase.

## Riscos

| Risco | Mitigação |
|---|---|
| Luta longa demais (sem adds, é duelo) | Corte a vida para 120 antes de mexer na armadura: armadura baixa quebra a fantasia do tier |
| Jogador fácil de resetar (corre, cura, volta) | Suba a velocidade para 280‰ antes de mexer no dano |
| Ciclo virar metralhadora de Lentidão II | Duração de 80 ticks e não 120; o teste confere a duração |
| Dano de 20 passar do que o jogador aguenta | Um golpe não mata; o problema é a frequência. Se doer, aumente a cadência para 50 ticks, não reduza o dano |
| Rig de 40 unidades com hitbox diferente | A altura do rig tem que ser a da hitbox, como no Mapinguari (32 unidades = 2,0) |

## Mecânicas envolvidas

- [[Mobs/escopo|escopo]] — §3 (tabela de stats), §4.1 (comportamento do ramo hostil) e fase 7.
- [[Mobs/hierarquia-e-mobspec|hierarquia-e-mobspec]] — `MobSpec`, `AttributeProfile` e o hook `nextHitEffect`.
- [[Mobs/mapinguari|mapinguari]] — as decisões de cadência e hitbox que esta fase reusa.
- [[Mobs/golpe-do-mapinguari|golpe do Mapinguari]] — por que o dano por golpe subiu para 25 e a cadência foi esticada.
- [[Mobs/tupa-raiv|tupa-raiv]] — a descarga que serve de molde para o efeito 1 do ciclo.
- [[Mobs/curupira|curupira]] — a cegueira que serve de molde para o efeito 2.
