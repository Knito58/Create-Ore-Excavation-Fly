package io.github.knito58.oreexcavationfly;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Shared prospecting memory. Right-click with a Netherite Vein Finder: the player's findings go into
 * the stone and the stone's findings go to the player. Create clipboard: gets the stone report. Bare hand: shows how many veins it holds.
 */
public class ProspectorStoneBlock extends Block implements EntityBlock {
    public ProspectorStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ProspectorStoneBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && placer instanceof Player player
            && level.getBlockEntity(pos) instanceof ProspectorStoneBlockEntity stone && stone.owner() == null) {
            stone.setOwner(player.getName().getString());
            stone.addContributor(player.getName().getString());
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(com.zurrtum.create.AllItems.CLIPBOARD)) {
            if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof ProspectorStoneBlockEntity stone) {
                ProspectorReport.write(stack, server, pos, stone);
                player.sendOverlayMessage(Component.translatable("message.oreexcavationfly.stone.report"));
            }
            return InteractionResult.SUCCESS;
        }
        if (!(stack.getItem() instanceof VeinFinderItem finder)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (finder.tier != VeinFinderItem.NETHERITE) {
            if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("message.oreexcavationfly.stone.netherite_only"));
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ProspectorStoneBlockEntity stone) {
            boolean stoneGrew = stone.veins().addAll(Prospecting.get(player));
            Prospecting.add(player, stone.veins());
            stone.addContributor(player.getName().getString());
            if (stoneGrew) stone.setChanged();
            player.sendOverlayMessage(Component.translatable("message.oreexcavationfly.stone.synced", stone.veins().size()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ProspectorStoneBlockEntity stone) {
            player.sendOverlayMessage(Component.translatable("message.oreexcavationfly.stone.holds", stone.veins().size()));
        }
        return InteractionResult.SUCCESS;
    }
}
