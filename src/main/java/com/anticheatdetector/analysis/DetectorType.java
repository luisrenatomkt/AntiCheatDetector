package com.anticheatdetector.analysis;

/** Catálogo de todas as categorias, com o que um cliente realmente consegue observar. */
public enum DetectorType {
    KILLAURA("KillAura", Category.COMBAT, 1.0, "Golpes atribuídos por heurística (swing + dano)"),
    REACH("Reach", Category.COMBAT, 1.0, "Distância estimada com tolerância de interpolação"),
    MULTIAURA("MultiAura", Category.COMBAT, 0.9, "Danos em área ou plugins podem imitar"),
    CRITICALS("Criticals", Category.COMBAT, 0.8, "Plugins de crítico customizado invalidam"),
    VELOCITY("AntiKnockback", Category.COMBAT, 0.7, "Plugins podem alterar o knockback"),
    HITBOX("Hitbox", Category.COMBAT, 0.7, "Rotação de rede tem precisão de ~1,4 grau"),
    AIMASSIST("AimAssist", Category.ROTATION, 0.6, "Experimental: rotação a ~10 Hz"),
    ROTATION_SNAP("Snap de mira", Category.ROTATION, 0.9, "Flicks humanos raros podem ocorrer"),
    INVALID_ROTATION("Rotação inválida", Category.ROTATION, 1.0, "Pitch fora de 90 graus"),
    SPIN("Rotação repetitiva", Category.ROTATION, 0.6, "Mouse travado ou emotes podem imitar"),
    FLY("Fly", Category.MOVEMENT, 1.0, "Permissões de voo do servidor não são visíveis"),
    SPEED("Speed", Category.MOVEMENT, 0.9, "Poções de outros jogadores não têm nível visível"),
    NOFALL("NoFall", Category.MOVEMENT, 0.8, "Baseado na flag onGround repassada pelo servidor"),
    JESUS("Jesus", Category.MOVEMENT, 0.8, "Entidades/blocos customizados podem imitar"),
    SPIDER("Spider", Category.MOVEMENT, 0.8, "Blocos escaláveis customizados"),
    STEP("Step", Category.MOVEMENT, 0.7, "Lag pode juntar um pulo em uma atualização"),
    LONGJUMP("LongJump", Category.MOVEMENT, 0.7, "Lançadores do servidor podem imitar"),
    AIRJUMP("AirJump", Category.MOVEMENT, 0.8, "Itens de double jump do servidor"),
    PHASE("Phase", Category.MOVEMENT, 0.8, "Blocos fantasmas e ressincronização"),
    SCAFFOLD("Scaffold", Category.BUILDING, 0.9, "Atribuição do bloco é heurística"),
    FASTPLACE("FastPlace", Category.BUILDING, 0.6, "Só blocos sob os pés são atribuíveis"),
    TOWER("Tower", Category.BUILDING, 0.8, "Atribuição do bloco é heurística"),
    BLINK("Blink", Category.NETWORK, 0.4, "Indistinguível de lag do adversário na maioria dos casos"),

    AUTOCLICKER("AutoClicker", Category.COMBAT, "O servidor limita a animação de swing; o CPS real não chega ao cliente"),
    TRIGGERBOT("TriggerBot", Category.COMBAT, "Exige tempo de reação por tick e mira exata, não transmitidos"),
    BHOP("BHop", Category.MOVEMENT, "Indistinguível de sprint-jump; excesso de velocidade é coberto por Speed"),
    NUKER("Nuker", Category.BUILDING, "Blocos destruídos não informam o autor"),
    FASTBREAK("FastBreak", Category.BUILDING, "Haste e efeitos de ferramenta de terceiros são desconhecidos"),
    AUTOTOOL("AutoTool", Category.BUILDING, "Trocar de ferramenta é comportamento legítimo"),
    XRAY("X-Ray", Category.VISUAL, "Alteração puramente local do adversário"),
    ESP("ESP", Category.VISUAL, "Alteração puramente local do adversário"),
    CHESTESP("ChestESP", Category.VISUAL, "Alteração puramente local do adversário"),
    FREECAM("Freecam", Category.VISUAL, "A câmera não é transmitida"),
    TRACERS("Tracers", Category.VISUAL, "Alteração puramente local do adversário"),
    FULLBRIGHT("Fullbright", Category.VISUAL, "Alteração puramente local do adversário"),
    AUTOFISH("AutoFish", Category.MISC, "Momento da fisgada não é atribuível com segurança"),
    AUTOEAT("AutoEat", Category.MISC, "Fome de outros jogadores é desconhecida"),
    AUTOSOUP("AutoSoup", Category.MISC, "Vida e inventário não são confiáveis no cliente"),
    AUTOARMOR("AutoArmor", Category.MISC, "Inventário é desconhecido"),
    INVENTORYMOVE("InventoryMove", Category.MISC, "Telas abertas por outros não são transmitidas"),
    FASTBOW("FastBow", Category.MISC, "Autoria e força da flecha não são confiáveis"),
    AUTOBOW("AutoBow", Category.MISC, "Autoria e força da flecha não são confiáveis"),
    AUTORESPAWN("AutoRespawn", Category.MISC, "Tela de morte não é transmitida"),
    AUTOFARM("AutoFarm", Category.MISC, "Autoria das colheitas é desconhecida"),
    ANTIAFK("AntiAFK", Category.MISC, "Intenção não é observável"),
    TIMER("Timer", Category.MISC, "O servidor reagrupa as posições a cada 2 ticks"),
    PACKETS("Packet manipulation", Category.MISC, "Pacotes de terceiros nunca chegam ao cliente");

    public enum Category { COMBAT, ROTATION, MOVEMENT, BUILDING, NETWORK, VISUAL, MISC }

    public final String display, limitation;
    public final Category category;
    public final double weight;
    public final boolean observable;

    DetectorType(String display, Category category, double weight, String limitation) {
        this.display = display; this.category = category; this.weight = weight;
        this.limitation = limitation; this.observable = true;
    }

    DetectorType(String display, Category category, String limitation) {
        this.display = display; this.category = category; this.weight = 0;
        this.limitation = limitation; this.observable = false;
    }
}
