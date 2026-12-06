---
tipo: mecanica
status: em-andamento
verificacao: automatizada
atualizado: 2026-12-06
---
# Hierarquia e MobSpec

## Regra

Mob passivo e mob hostil são **classes diferentes**, não uma flag: nada de `if (isHostile)` espalhado. Três raízes abstratas, porque `Animal` e `WaterAnimal` são raízes vanilla distintas e Java tem herança simples; o animal que vai ao ombro ganha uma sub-base, porque `ShoulderRidingEntity` é classe e não interface:

```
PathfinderMob
└── AbstractVohasarMonster (implements Enemy)
Animal
└── AbstractVohasarAnimal
    └── AbstractVohasarShoulderAnimal (implements OwnableEntity)
WaterAnimal
└── AbstractVohasarWaterAnimal
```

O contrato comum é a interface `VohasarMob`, que carrega **só** dado de registro:

```java
public interface VohasarMob {
    MobSpec spec();
}
```

`MobSpec(attributes, xp, width, height, category, eggPrimary, eggSecondary)` e `AttributeProfile` guardam os atributos em **inteiros**; a conversão para `double` acontece uma vez, em `toSupplier()`. Duas exceções documentadas: `MOVEMENT_SPEED` é fração de blocos por tick (‰ na origem, divisão explícita) e `KNOCKBACK_RESISTANCE`/`ATTACK_KNOCKBACK` só têm 0/1 como valores úteis. `toSupplier()` também registra `FLYING_SPEED` com a mesma velocidade: `Mob.createMobAttributes()` não inclui esse atributo (o vanilla o adiciona por mob voador) e `FlyingMoveControl` o lê no ar, então sem ele o primeiro voo lança `Can't find attribute minecraft:generic.flying_speed`.

Animação fica fora da interface: `AnimationDefinition` é `@OnlyIn(Dist.CLIENT)`, então o conjunto de animações vive em `client.model`.

## Onde está no código

| Arquivo | Papel |
|---|---|
| `src/main/java/net/galak/vohasar/entity/VohasarMob.java` | interface de contrato |
| `src/main/java/net/galak/vohasar/entity/MobSpec.java`, `AttributeProfile.java` | dados de registro e conversão |
| `src/main/java/net/galak/vohasar/entity/custom/AbstractVohasar*.java` | as três raízes abstratas e a sub-base do ombro |
| `src/main/java/net/galak/vohasar/entity/ModEntities.java` | único caminho spec → `EntityType`, mais atributos e spawn placement |
| `src/main/java/net/galak/vohasar/entity/BarteringMob.java` | contrato de escambo |

## Como verificar

1. `./gradlew runGameTestServer` — `EntityGameTests` valida atributos registrados por spec, inclusive `every_mob_declares_flying_speed`.
2. No jogo: `/summon vohasarpro:capivara`, `/summon vohasarpro:tupa_raiv` e `/summon vohasarpro:curupira`, conferindo vida, hitbox e categoria iguais ao `SPEC`.

## Pendências

Os ramos animal (capivara, arara) e hostil (Tupã-Raiv, Curupira) já têm mob concreto; `AbstractVohasarWaterAnimal` continua sem mob.
