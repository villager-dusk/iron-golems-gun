package mod.wl114514.iron_golem_s_gun.mixin;

import mod.wl114514.iron_golem_s_gun.client.layer.iron_golem.IronGolemHeldItemLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IronGolemRenderer.class)
public abstract class IronGolemRendererMixin {
    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void sb(EntityRendererProvider.Context context, CallbackInfo ci){
        IronGolemRenderer ironGolemRenderer = (IronGolemRenderer) (Object)this;
        ironGolemRenderer.addLayer(new IronGolemHeldItemLayer(ironGolemRenderer));
    }
}
