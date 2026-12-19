package io.github.knito58.oreexcavationfly;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What a player has prospected: the chunks of veins found with a powered finder. A vein is fully
 * defined by its chunk (type and place come from the world seed), so a find is just a chunk key.
 * Stored as a Fabric data attachment on the player, so it lives in the player's data in the world save.
 */
public final class Prospecting {
    private Prospecting() {}

    private static final AttachmentType<List<Long>> FOUND = AttachmentRegistry.<List<Long>>create(
        Identifier.fromNamespaceAndPath(OreExcavationFly.MOD_ID, "prospected"),
        b -> b.persistent(Codec.LONG.listOf()).copyOnDeath());

    /**
     * Forces the attachment type to be registered at mod init. Without this the class loads on first use,
     * after the player's saved data was already read, and the saved findings are dropped.
     */
    public static void init() {}

    public static long key(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    /** A copy of the player's findings. */
    public static Set<Long> get(Player player) {
        List<Long> list = player.getAttached(FOUND);
        return list == null ? new HashSet<>() : new HashSet<>(list);
    }

    /** Adds findings (server side). Returns true if anything was new. */
    public static boolean add(Player player, Set<Long> more) {
        Set<Long> all = get(player);
        if (!all.addAll(more)) return false;
        player.setAttached(FOUND, List.copyOf(all));
        return true;
    }

    /** Remembers the vein in the chunk the player stands in, if there is one. */
    public static void record(Player player, ServerLevel level) {
        if (!Config.hasVeins(level)) return;
        int cx = player.blockPosition().getX() >> 4, cz = player.blockPosition().getZ() >> 4;
        if (Veins.at(level.getSeed(), cx, cz) != null) add(player, Set.of(key(cx, cz)));
    }
}
