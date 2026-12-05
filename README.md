# Hold My Beer – NeoForge 1.21.1 Port

Port der Mod *Hold My Beer* (Original: littlebroto1 / ItsWormy, Forge 1.20.1, v1.2.3)
auf **NeoForge 1.21.1** (Java 21).

Die Mod fügt einen zusätzlichen Hotbar-Slot (Taste `0`) hinzu, der immer leer ist.

## Bauen
Voraussetzungen: JDK 21 und Gradle (oder IntelliJ, das Gradle mitbringt).

    gradle wrapper --gradle-version 8.10.2   # einmalig, erzeugt gradlew
    ./gradlew build                           # Jar: build/libs/holdmybeer-1.21.1-1.2.3.jar
    ./gradlew runClient                       # Testen im Entwicklungs-Client

## Wichtigste Änderungen gegenüber 1.20.1
- `mods.toml` -> `neoforge.mods.toml`, Mixin-Config dort via `[[mixins]]`; kein Refmap mehr (Mojang-Namen zur Laufzeit).
- Forge-Overlay (`RegisterGuiOverlaysEvent`) -> NeoForge-Layer (`RegisterGuiLayersEvent`).
- `widgets.png` existiert nicht mehr -> HUD nutzt die Vanilla-Sprites `hud/hotbar_offhand_*` und `hud/hotbar_selection`.
- `MixinGui` zielt jetzt auf `Gui.renderItemHotbar` / `GuiGraphics.blitSprite(...)`.
- `SimpleChannel` -> `CustomPacketPayload` + `StreamCodec` + `PayloadRegistrar`.
- `ForgeConfigSpec` -> `ModConfigSpec`; `@Mod.EventBusSubscriber` -> `@EventBusSubscriber`.
- `MixinInventory` entfällt (enthielt nur ungenutzte Shadows).
- `SERVER_CONFIG_DATA` ist jetzt eine `ConcurrentHashMap`.
- Maus-Event: `InputEvent.MouseButton.Post` (Klick ist dann schon im KeyMapping registriert).

## Lizenz / Hinweis
Das Original steht unter "All Rights Reserved". Dieser Port ist für den privaten Gebrauch gedacht;
eine Veröffentlichung braucht die Erlaubnis des Originalautors.
