package io.github.knito58.oreexcavationfly;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Holds the vein chunks (see {@link Prospecting#key}) that players have shared with this stone. */
public class ProspectorStoneBlockEntity extends BlockEntity {
    private static final Codec<List<Long>> CODEC = Codec.LONG.listOf();
    private final Set<Long> veins = new HashSet<>();

    public ProspectorStoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PROSPECTOR_STONE_BE, pos, state);
    }

    private String owner;

    /** Name of the first placer, or null for stones placed before owners existed. */
    public String owner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
        setChanged();
    }

    public Set<Long> veins() {
        return veins;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("veins", CODEC, List.copyOf(veins));
        if (owner != null) output.store("owner", Codec.STRING, owner);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModBlocks.STONE_VEINS, List.copyOf(veins));
        if (owner != null) components.set(ModBlocks.STONE_OWNER, owner);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        veins.clear();
        veins.addAll(components.getOrDefault(ModBlocks.STONE_VEINS, List.of()));
        owner = components.get(ModBlocks.STONE_OWNER);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        veins.clear();
        input.read("veins", CODEC).ifPresent(veins::addAll);
        owner = input.read("owner", Codec.STRING).orElse(null);
    }
}
