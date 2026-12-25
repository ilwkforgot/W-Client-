package client;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Draws boxes through walls for BlockESP and StorageESP. */
public final class BoxEsp {
    private static final Set<Block> ORES = Set.of(
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.ANCIENT_DEBRIS,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.SPAWNER);
    private static final List<BlockPos> ores = new ArrayList<>();
    private static final List<BlockPos> storage = new ArrayList<>();
    private static final List<BlockPos> holes = new ArrayList<>();
    private static final List<BlockPos> spawners = new ArrayList<>();
    private static long lastScan;

    private static void scan(MinecraftClient mc) {
        ores.clear();
        storage.clear();
        holes.clear();
        spawners.clear();
        BlockPos c = mc.player.getBlockPos();
        if (Module.HOLE_ESP.on) {
            for (BlockPos pos : BlockPos.iterate(c.add(-12, -8, -12), c.add(12, 8, 12))) {
                if (isHole(mc, pos)) holes.add(pos.toImmutable());
            }
        }
        if (Module.SPAWNER_BEAM.on) {
            for (BlockPos pos : BlockPos.iterate(c.add(-32, -32, -32), c.add(32, 32, 32))) {
                if (mc.world.getBlockState(pos).isOf(Blocks.SPAWNER)) spawners.add(pos.toImmutable());
            }
        }
        if (Module.BLOCK_ESP.on) {
            for (BlockPos pos : BlockPos.iterate(c.add(-24, -24, -24), c.add(24, 24, 24))) {
                if (ORES.contains(mc.world.getBlockState(pos).getBlock())) ores.add(pos.toImmutable());
            }
        }
        if (Module.STORAGE_ESP.on) {
            for (BlockPos pos : BlockPos.iterate(c.add(-32, -24, -32), c.add(32, 24, 32))) {
                BlockEntity be = mc.world.getBlockEntity(pos);
                if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity
                        || be instanceof EnderChestBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                    storage.add(pos.toImmutable());
                }
            }
        }
    }

    /** A one-block gap walled in by obsidian or bedrock. */
    private static boolean isHole(MinecraftClient mc, BlockPos p) {
        if (!mc.world.getBlockState(p).isAir() || !mc.world.getBlockState(p.up()).isAir()) return false;
        for (BlockPos n : new BlockPos[] {p.down(), p.north(), p.south(), p.east(), p.west()}) {
            var s = mc.world.getBlockState(n);
            if (!s.isOf(Blocks.OBSIDIAN) && !s.isOf(Blocks.BEDROCK)) return false;
        }
        return true;
    }

    public static void render() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean blocks = Module.BLOCK_ESP.active(mc), chests = Module.STORAGE_ESP.active(mc);
        if (mc.player == null || mc.world == null || (!blocks && !chests
                && !Module.HOLE_ESP.active(mc) && !Module.SPAWNER_BEAM.active(mc))) return;
        if (System.currentTimeMillis() - lastScan > 1000) {
            scan(mc);
            lastScan = System.currentTimeMillis();
        }
        if (blocks) for (BlockPos p : ores) box(p, 0xFF4DE6FF);
        if (chests) for (BlockPos p : storage) box(p, 0xFFC08CFF);
        if (Module.HOLE_ESP.active(mc)) for (BlockPos p : holes) box(p, 0xFF55FF77);
        if (Module.SPAWNER_BEAM.active(mc)) for (BlockPos p : spawners) {
            Box beam = new Box(p.getX() + 0.4, p.getY(), p.getZ() + 0.4, p.getX() + 0.6, p.getY() + 64, p.getZ() + 0.6);
            GizmoDrawing.box(beam, DrawStyle.stroked(0xFFFF5555, 2f)).ignoreOcclusion();
        }
    }

    private static void box(BlockPos p, int color) {
        GizmoDrawing.box(new Box(p), DrawStyle.stroked(color, 2f)).ignoreOcclusion();
    }
}
