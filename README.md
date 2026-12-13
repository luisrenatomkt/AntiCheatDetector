# AntiCheat Detector 1.8.9 Forge

Mod somente cliente que marca comportamentos compatíveis com cheats. **Suspeita não é prova**: não denuncie alguém só com base nele.

## Compilar
- **GitHub Actions:** envie o conteúdo desta pasta para a raiz de um repositório. O artifact `AntiCheatDetector-1.0` contém o JAR.
- **Local:** JDK 8 e 17 instalados, Gradle 8.8 rodando com o 17: `gradle build` → `build/libs/AntiCheatDetector-1.0.jar`.
  Não há Gradle wrapper no repositório (rode `gradle wrapper --gradle-version 8.8` se quiser um).
- **Testes do núcleo (sem Minecraft):** `sh run-core-tests.sh`.

Copie o JAR para `.minecraft/mods` (Forge 11.15.1.2318).

## Uso
- Mire em um jogador e pressione **I** (configurável em Controls) para o Player Inspector.
- Configuração em `config/anticheatdetector.json`, ou pelo comando:
  - `/acd set hud.x 10`, `/acd set hud.scale 1.2`, `/acd set rendering.maxDistance 24`
  - `/acd set categories.movement.sensitivity 0.8`, `/acd set notifications.sound false`
  - `/acd toggle SPEED`, `/acd limits`, `/acd reload`, `/acd reset`

## Arquitetura
`GameCollector` e `PacketListener` (Forge) → `TickFrame` (cópia independente) → `AnalysisEngine` em thread própria
(tracking, detectores, `SuspicionEngine`) → `PlayerReport` imutável → indicadores, HUD, inspetor e notificações.
A análise estatística e temporal fica em `Stats`, nas janelas de `AbstractDetector` e no decaimento do `SuspicionEngine`.

## Pontuação
Meia-vida de 90 s; o mesmo evento não conta duas vezes; uma evidência isolada fica em no máximo 45,
um único detector em 65 e VERY HIGH (80+) exige duas categorias diferentes.
Antes de 10 s de observação, sem pontos suficientes, o estado é INCONCLUSIVE.

## Detectores ativos
KillAura, Reach, MultiAura, Criticals, AntiKnockback, Hitbox, AimAssist (experimental), snap de mira,
rotação inválida, rotação repetitiva, Speed, Fly, NoFall, Jesus, Spider, Step, LongJump, AirJump, Phase,
Scaffold, FastPlace, Tower e Blink (experimental, fraco).

## NOT_OBSERVABLE
AutoClicker, TriggerBot, BHop (coberto por Speed), Nuker, FastBreak, AutoTool, todos os visuais
(X-Ray, ESP, ChestESP, Freecam, Tracers, Fullbright), AutoFish, AutoEat, AutoSoup, AutoArmor, InventoryMove,
FastBow, AutoBow, AutoRespawn, AutoFarm, AntiAFK, Timer e manipulação de pacotes.
Os motivos aparecem no inspetor e em `/acd limits`.

## Limitações
- Os limiares são estimativas iniciais, **não calibrados em servidores reais**. Espere falsos positivos e negativos.
- O cliente não sabe quem causou um dano. O golpe só é atribuído quando há um único candidato próximo que fez swing.
- Posições chegam a ~10 Hz e rotações com ~1,4° de precisão.
- Minigames com voo, double jump, launchers ou knockback customizado geram falsos positivos; desative os detectores afetados.
- Ping vem da tab list e TPS do intervalo de atualização de tempo; ambos são estimativas. O lag individual de um adversário não é conhecido.
- Jogadores fora da tab list (em geral NPCs), em criativo ou espectador são ignorados ou isentos.
- Perfis são apagados após 30 s sem observação ou ao trocar de mundo; nada é salvo em disco.
- Os limiares internos de cada detector são constantes no código; o JSON controla ativação e sensibilidade.
- Não há menu gráfico de configurações.
- OptiFine: não há coremod nem mixins, mas a compatibilidade não foi testada.
