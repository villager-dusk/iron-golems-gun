package mod.wl114514.iron_golem_s_gun.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorItem.class)
public class ArmorItemMixin {
    @Inject(
            method = "use",
            at = @At("HEAD"),
            cancellable = true
    )
    private void sb2(Level p_40395_, Player p_40396_, InteractionHand p_40397_, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir){
        cir.setReturnValue(InteractionResultHolder.fail(p_40396_.getItemInHand(p_40397_)));
        cir.cancel();
    }
}
