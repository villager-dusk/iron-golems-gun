package mod.wl114514.iron_golem_s_gun.mixin;

import com.tacz.guns.entity.shooter.LivingEntityAmmoCheck;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {LivingEntityAmmoCheck.class},remap = false)
public abstract class LivingEntityAmmoCheckMixin {

	@Shadow
	@Final
	private LivingEntity shooter;

	@Inject(method = {"needCheckAmmo", "consumesAmmoOrNot"}, remap = false, cancellable = true, at = {@At("HEAD")})
	private void modulargolems$checkAmmo(CallbackInfoReturnable<Boolean> cir) {
		if (this.shooter instanceof IronGolem golem) {
			//cir.setReturnValue(!golem.getTarget());
			cir.setReturnValue(false);
		}
	}
	
}
