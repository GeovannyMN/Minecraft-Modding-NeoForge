---
tipo: referencia
status: pronto
atualizado: 2026-12-05
---
# Build e CI

## Para que serve

Como o projeto compila e o que o CI verifica. Base: NeoForge 21.1.211, Minecraft 1.21.1, JDK 21, Gradle wrapper no repositório, mappings Parchment `2024.11.17`.

## Passo a passo

```
./gradlew build              # compila + test + jar
./gradlew runClient          # cliente de desenvolvimento
./gradlew runServer          # servidor de desenvolvimento
./gradlew runData            # datagen
./gradlew runGameTestServer  # gametests
```

Depois de mudar dependências do template: `./gradlew --refresh-dependencies`; para limpar saída antiga: `./gradlew clean`.

## Arquivos e testes

| Arquivo | Papel |
|---|---|
| `build.gradle` | plugins, dependências, configuração de runs |
| `gradle.properties` | `mod_id=vohasarpro`, versão 0.0.1, NeoForge, Parchment |
| `settings.gradle` | pluginManagement e foojay resolver |
| `.github/workflows/build.yml` | CI: JDK 21 Temurin + `./gradlew build` em push e PR |

O CI não roda `runData` nem `runGameTestServer`; divergência de `src/generated` só aparece em `./gradlew test` local.
