package io.github.knito58.oreexcavationfly;

import com.zurrtum.create.AllDataComponents;
import com.zurrtum.create.infrastructure.component.ClipboardContent;
import com.zurrtum.create.infrastructure.component.ClipboardEntry;
import com.zurrtum.create.infrastructure.component.ClipboardType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Writes what a Prospector Stone knows onto a Create clipboard. Page 1 is a summary, the following
 * pages list the nearest known vein of each type, measured from the stone. Only discovered veins appear.
 */
final class ProspectorReport {
    private ProspectorReport() {}

    private static final int PAGE = 11;
    private static final String[] COMPASS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private record Found(Veins.Vein vein, int x, int z, int dist, String dir) {
        String name() {
            return VeinFinderItem.shortName(vein);
        }
    }

    /** Replaces the whole content and the title of the clipboard. */
    static void write(ItemStack clipboard, ServerLevel level, BlockPos pos, ProspectorStoneBlockEntity stone) {
        Map<String, Found> nearest = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        Found far = null;
        int total = 0;
        for (long key : stone.veins()) {
            int cx = (int) (key >> 32), cz = (int) key;
            Veins.Vein v = Veins.at(level.getSeed(), cx, cz);
            if (v == null) continue; // vein types changed since it was found
            Found f = found(v, cx * 16 + 8, cz * 16 + 8, pos);
            total++;
            counts.merge(v.id(), 1, Integer::sum);
            nearest.merge(v.id(), f, (a, b) -> b.dist < a.dist ? b : a);
            if (far == null || f.dist > far.dist) far = f;
        }
        List<Found> sorted = nearest.values().stream().sorted(Comparator.comparingInt(Found::dist)).toList();

        String owner = stone.owner() != null ? stone.owner() : "unknown owner";
        List<ClipboardEntry> first = new ArrayList<>();
        first.add(line(Component.literal("Stone of " + owner).withStyle(ChatFormatting.BOLD), ModBlocks.PROSPECTOR_STONE.asItem()));
        first.add(line(Component.literal("At " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), Items.COMPASS));
        if (total == 0) {
            first.add(line("No veins stored yet"));
        } else {
            first.add(line(total + " veins, " + sorted.size() + " of " + Veins.ALL.size() + " types"));
            first.add(line(sorted.stream().map(f -> f.name() + " " + counts.get(f.vein.id())).collect(Collectors.joining(", "))));
            List<String> missing = Veins.ALL.stream().filter(v -> !nearest.containsKey(v.id())).map(VeinFinderItem::shortName).toList();
            first.add(line(missing.isEmpty() ? "All types found" : "Not found: " + String.join(", ", missing)));
            first.add(line(Component.literal("Nearest: " + sorted.get(0).name() + ", " + sorted.get(0).dist + " m " + sorted.get(0).dir), sorted.get(0).vein.itemOrNull()));
            if (total > 1) first.add(line(Component.literal("Farthest: " + far.name() + ", " + far.dist + " m " + far.dir), far.vein.itemOrNull()));
        }
        if (!stone.contributors().isEmpty()) first.add(line(Component.literal("Prospectors: " + String.join(", ", stone.contributors())), Items.PLAYER_HEAD));

        List<List<ClipboardEntry>> pages = new ArrayList<>();
        pages.add(new ArrayList<>(first.subList(0, Math.min(PAGE, first.size()))));
        List<ClipboardEntry> page = new ArrayList<>();
        if (!sorted.isEmpty()) page.add(line(Component.literal("List of nearest veins").withStyle(ChatFormatting.BOLD)));
        for (Found f : sorted) {
            if (page.size() == PAGE) {
                page.add(new ClipboardEntry(false, Component.literal(">>>").withStyle(ChatFormatting.DARK_GRAY)));
                pages.add(page);
                page = new ArrayList<>();
            }
            page.add(line(Component.literal(f.name() + ": " + f.x + ", " + f.z + " (" + f.dist + " m " + f.dir + ")"), f.vein.itemOrNull()));
        }
        if (!page.isEmpty()) pages.add(page);

        clipboard.set(AllDataComponents.CLIPBOARD_CONTENT, new ClipboardContent(ClipboardType.WRITTEN, pages, true));
        clipboard.set(DataComponents.CUSTOM_NAME, Component.literal("Prospector Stone - " + owner + " @ " + pos.getX() + "," + pos.getZ())
            .setStyle(Style.EMPTY.withItalic(false)));
    }

    private static Found found(Veins.Vein v, int x, int z, BlockPos from) {
        double dx = x - (from.getX() + 0.5), dz = z - (from.getZ() + 0.5);
        int idx = (int) Math.floorMod(Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8L);
        return new Found(v, x, z, (int) Math.round(Math.hypot(dx, dz)), COMPASS[idx]);
    }

    private static ClipboardEntry line(String text) {
        return line(Component.literal(text));
    }

    private static ClipboardEntry line(net.minecraft.network.chat.MutableComponent text) {
        return new ClipboardEntry(false, text);
    }

    /** A line with an item icon in front (null: no icon). */
    private static ClipboardEntry line(net.minecraft.network.chat.MutableComponent text, Item icon) {
        ClipboardEntry e = new ClipboardEntry(false, text);
        return icon == null ? e : e.displayItem(new ItemStack(icon), 0);
    }
}
