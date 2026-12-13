package com.anticheatdetector.core;

import com.anticheatdetector.config.Config;
import com.anticheatdetector.network.NetworkMonitor;
import com.anticheatdetector.network.PacketListener;
import com.anticheatdetector.tracking.PlayerSample;
import com.anticheatdetector.tracking.TickFrame;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.*;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldSettings;
import java.util.HashMap;
import java.util.Map;

/** Lê o jogo na thread principal e produz um TickFrame independente. */
public final class GameCollector {
    private static final class Movement {
        float yaw, pitch;
        boolean onGround;
        long movedTick;
    }

    private final Map<Integer, Movement> movement = new HashMap<Integer, Movement>();
    private final Minecraft mc = Minecraft.getMinecraft();
    private long tick;

    public TickFrame collect(PacketListener packets, NetworkMonitor network, Config config) {
        TickFrame f = new TickFrame();
        f.tick = ++tick;
        f.config = config;
        f.localId = mc.thePlayer.getUniqueID();
        long now = System.currentTimeMillis();
        f.stalled = network.stalled(now);
        f.networkQuality = network.quality(now);
        if (packets != null) drain(packets, f);
        // O servidor não devolve o próprio swing: registrar evita atribuir meus golpes a outro jogador.
        if (mc.thePlayer.isSwingInProgress) f.swings.add(f.localId);

        double max = config.general.observationDistance;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            boolean local = p == mc.thePlayer;
            if (p.isDead || p.isSpectator() || (!local && mc.thePlayer.getDistanceSqToEntity(p) > max * max)) continue;
            NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(p.getUniqueID());
            // NPCs normalmente não aparecem na lista de jogadores.
            if (info == null) continue;
            f.players.add(sample(p, info, local));
        }
        return f;
    }

    private void drain(PacketListener packets, TickFrame f) {
        Object m;
        while ((m = packets.queue.poll()) != null) {
            if (m instanceof S14PacketEntity) {
                S14PacketEntity s = (S14PacketEntity) m;
                Entity e = s.getEntity(mc.theWorld);
                if (!(e instanceof EntityPlayer)) continue;
                Movement mv = movement(e);
                mv.onGround = s.getOnGround();
                mv.movedTick = f.tick;
                if (s.func_149060_h()) {
                    mv.yaw = s.func_149066_f() * 360f / 256f;
                    mv.pitch = s.func_149063_g() * 360f / 256f;
                }
            } else if (m instanceof S18PacketEntityTeleport) {
                S18PacketEntityTeleport s = (S18PacketEntityTeleport) m;
                Entity e = mc.theWorld.getEntityByID(s.getEntityId());
                if (!(e instanceof EntityPlayer)) continue;
                Movement mv = movement(e);
                mv.onGround = s.getOnGround();
                mv.movedTick = f.tick;
                mv.yaw = s.getYaw() * 360f / 256f;
                mv.pitch = s.getPitch() * 360f / 256f;
            } else if (m instanceof S0BPacketAnimation) {
                S0BPacketAnimation s = (S0BPacketAnimation) m;
                Entity e = mc.theWorld.getEntityByID(s.getEntityID());
                if (!(e instanceof EntityPlayer)) continue;
                if (s.getAnimationType() == 0) f.swings.add(e.getUniqueID());
                else if (s.getAnimationType() == 4) f.crits.add(e.getUniqueID());
            } else if (m instanceof S19PacketEntityStatus) {
                S19PacketEntityStatus s = (S19PacketEntityStatus) m;
                Entity e = s.getEntity(mc.theWorld);
                if (s.getOpCode() == 2 && e instanceof EntityPlayer) f.hurts.add(e.getUniqueID());
            } else if (m instanceof S23PacketBlockChange) {
                S23PacketBlockChange s = (S23PacketBlockChange) m;
                if (s.getBlockState().getBlock().getMaterial().blocksMovement()) {
                    BlockPos p = s.getBlockPosition();
                    f.placements.add(new int[] { p.getX(), p.getY(), p.getZ() });
                }
            }
        }
    }

    private Movement movement(Entity e) {
        Movement m = movement.get(e.getEntityId());
        if (m == null) {
            movement.put(e.getEntityId(), m = new Movement());
            m.yaw = e.rotationYaw;
            m.pitch = e.rotationPitch;
            m.onGround = e.onGround;
        }
        return m;
    }

    private PlayerSample sample(EntityPlayer p, NetworkPlayerInfo info, boolean local) {
        PlayerSample s = new PlayerSample();
        s.id = p.getUniqueID();
        s.name = p.getName();
        s.entityId = p.getEntityId();
        s.tick = tick;
        s.pingEstimate = info.getResponseTime();
        if (local) {
            s.x = p.posX; s.y = p.posY; s.z = p.posZ;
            s.yaw = p.rotationYaw; s.pitch = p.rotationPitch;
            s.onGround = p.onGround;
            s.moved = true;
        } else {
            Movement m = movement(p);
            s.x = p.serverPosX / 32.0; s.y = p.serverPosY / 32.0; s.z = p.serverPosZ / 32.0;
            s.yaw = m.yaw; s.pitch = m.pitch;
            s.onGround = m.onGround;
            s.moved = m.movedTick == tick;
        }
        s.sneaking = p.isSneaking();
        s.riding = p.isRiding();
        WorldSettings.GameType mode = info.getGameType();
        s.exempt = mode == WorldSettings.GameType.CREATIVE || mode == WorldSettings.GameType.SPECTATOR;
        // Índice 7 do DataWatcher: cor das partículas de poção (única pista sobre efeitos alheios).
        s.potion = p.getDataWatcher().getWatchableObjectInt(7) != 0;
        ItemStack held = p.getHeldItem();
        if (held != null && p.isEating()) {
            EnumAction a = held.getItemUseAction();
            s.usingBowOrFood = a == EnumAction.BOW || a == EnumAction.EAT || a == EnumAction.DRINK;
        }
        environment(p, s);
        return s;
    }

    private void environment(EntityPlayer p, PlayerSample s) {
        AxisAlignedBB box = new AxisAlignedBB(s.x - 0.3, s.y, s.z - 0.3, s.x + 0.3, s.y + 1.8, s.z + 0.3);
        // Chunk não carregado: assume apoio para nunca acusar por falta de dados.
        if (!mc.theWorld.isBlockLoaded(new BlockPos(s.x, s.y, s.z))) {
            s.groundBelow = true;
            s.exempt = true;
            return;
        }
        s.groundBelow = !mc.theWorld.getCollidingBoundingBoxes(p,
                new AxisAlignedBB(s.x - 0.55, s.y - 0.65, s.z - 0.55, s.x + 0.55, s.y + 0.05, s.z + 0.55)).isEmpty();
        s.wallAdjacent = !mc.theWorld.getCollidingBoundingBoxes(p,
                new AxisAlignedBB(box.minX - 0.1, s.y + 0.6, box.minZ - 0.1, box.maxX + 0.1, s.y + 1.7, box.maxZ + 0.1)).isEmpty();
        for (double dx = -0.3; dx <= 0.31; dx += 0.6) {
            for (double dz = -0.3; dz <= 0.31; dz += 0.6) {
                for (double dy = -1.0; dy <= 1.01; dy += 0.5) {
                    Block b = mc.theWorld.getBlockState(new BlockPos(s.x + dx, s.y + dy, s.z + dz)).getBlock();
                    Material mat = b.getMaterial();
                    if (mat.isLiquid()) {
                        if (dy < 0) s.liquidBelow = true;
                        else s.inLiquid = true;
                    }
                    if (b == Blocks.ladder || b == Blocks.vine) s.onLadder = true;
                    if (b == Blocks.web) s.inWeb = true;
                    if (b == Blocks.ice || b == Blocks.packed_ice) s.iceBelow = true;
                    if (b == Blocks.slime_block) s.bouncyBelow = true;
                }
            }
        }
        Block body = mc.theWorld.getBlockState(new BlockPos(s.x, s.y + 0.5, s.z)).getBlock();
        s.insideSolid = body.isFullCube() && body.getMaterial().blocksMovement();
    }

    public void reset() { movement.clear(); }
}
