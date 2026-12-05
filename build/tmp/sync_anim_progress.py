"""Syncs the animation swap into docs/mobs.md (§13.2 new row and §13.3 bullet)."""

from pathlib import Path

doc = Path("docs/mobs.md")
text = doc.read_text(encoding="utf-8")

old_row = (
    "| Registro dos renderers em `Vohasar.ClientModEvents` (§8.5) | "
    "`RegisterLayerDefinitions`/`RegisterRenderers` em `VohasarClient` | "
    "o `ClientModEvents` aninhado em `Vohasar` continua só com partículas e HUD; "
    "o atributo `bus` do `@EventBusSubscriber` está deprecado no FML 4.0.42 e é inferido pelo tipo do evento |"
)
new_row = old_row + (
    "\n| — (depois da fase 1) | `idle`, `walk` e `sit` passaram a keyframes: `AnimationSet` em "
    "`CapivaraRenderer` (6 + 17 + 16 keyframes), `AnimationState` no rig, e o `setupAnim` só escolhe "
    "o estado | o §6 prevê keyframes por rig, o rig é compartilhado com o mico e o `AnimationSet` da "
    "fase 0 estava sem uso; a cabeça continua procedural porque segue o olhar a cada tick |"
)

old_bullet = (
    "- **Animações keyframed** (§6: idle, walk, sit, eat, reação à troca): o rig e a pose sentada "
    "existem, mas nenhum `AnimationDefinition` foi escrito."
)
new_bullet = (
    "- **`eat` e reação à troca** (§6): ainda faltam — `eat` precisa de um goal de pastar que o "
    "dispare, e a reação à troca de um gancho em `barter(...)`; `idle`, `walk` e `sit` já estão "
    "keyframed."
)

for old, new in ((old_row, new_row), (old_bullet, new_bullet)):
    assert text.count(old) == 1, f"âncora não encontrada uma vez: {old[:60]!r}"
    text = text.replace(old, new)

doc.write_text(text, encoding="utf-8")
print("docs/mobs.md atualizado:", len(text.splitlines()), "linhas")
