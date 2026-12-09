package mod.wl114514.iron_golem_s_gun.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.EntityUtil;
import mod.wl114514.iron_golem_s_gun.method.Method_114514;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;

@Mixin({EntityUtil.class})
public abstract class EntityUtilMixin {
	@Inject(method = "findEntityOnPath", remap = false, at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"), locals = LocalCapture.CAPTURE_FAILSOFT)
	private static void pillagersGun$checkFriendlyFireEntity(Projectile bulletEntity, Vec3 startVec, Vec3 endVec, CallbackInfoReturnable<EntityKineticBullet.EntityResult> cir, Vec3 hitVec, Entity hitEntity, boolean headshot, List<Entity> entities, double closestDistance, Entity owner) {
		if (owner != null) {
			entities.removeIf(entity -> Method_114514.checkFriendlyFire(entity, owner));
		}
	}
}
