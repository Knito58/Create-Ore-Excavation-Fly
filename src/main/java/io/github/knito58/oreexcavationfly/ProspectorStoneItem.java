package io.github.knito58.oreexcavationfly;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Consumer;

/** Shows how many veins a mined Prospector Stone holds. A stone that never held data has no tooltip. */
public class ProspectorStoneItem extends BlockItem {
    public ProspectorStoneItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        String owner = stack.get(ModBlocks.STONE_OWNER);
        if (owner != null) tooltip.accept(Component.translatable("tooltip.oreexcavationfly.stone_owner", owner).withStyle(ChatFormatting.GRAY));
        List<Long> veins = stack.get(ModBlocks.STONE_VEINS);
        if (veins != null) {
            tooltip.accept(Component.translatable("tooltip.oreexcavationfly.stone", veins.size()).withStyle(ChatFormatting.GRAY));
        }
    }
}
