package mod.wl114514.iron_golem_s_gun.mixin;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.client.animation.third.InnerThirdPersonManager;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IronGolemModel.class)
public class IronGolemModelMixin<T extends IronGolem> {

    @Shadow @Final
    public ModelPart rightArm;
    @Shadow @Final
    public ModelPart leftArm;

    @Shadow @Final public ModelPart head;

    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Shadow @Final public ModelPart root;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/animal/IronGolem;FFFFF)V", at = @At("HEAD"),cancellable = true)
    private void onSetupAnim(T golem, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        ci.cancel();
        this.head.yRot = netHeadYaw * 0.017453292F;
        this.head.xRot = headPitch * 0.017453292F;
        this.rightLeg.xRot = -1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        this.leftLeg.xRot = 1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        this.rightLeg.yRot = 0.0F;
        this.leftLeg.yRot = 0.0F;
        /*
        if (golem.getMainHandItem().is(Items.BOW) && golem.isAggressive() || golem.getMainHandItem().is(Items.CROSSBOW) && golem.isAggressive() || ForgeRegistries.ITEMS.getKey(golem.getMainHandItem().getItem()).toString().contains("tacz")) {
            this.rightArm.xRot = -1.5f;
        }
        if (golem.getOffhandItem().is(Items.BOW) && golem.isAggressive() || golem.getOffhandItem().is(Items.CROSSBOW) && golem.isAggressive() || ForgeRegistries.ITEMS.getKey(golem.getOffhandItem().getItem()).toString().contains("tacz")) {
            this.leftArm.xRot = -1.5f;
        }

         */

        if ("tacz".equals(ForgeRegistries.ITEMS.getKey(golem.getMainHandItem().getItem()).getNamespace())) {
            /*
            this.rightArm.z = 0.0F;
            this.rightArm.x = -5.0F;
            this.leftArm.z = 0.0F;
            this.leftArm.x = 5.0F;

             */
            /*
            if(this.rightArm != null) {
                this.rightArm.z = this.rightArm.z - 0.3f;
            }
            if(this.leftArm != null) {
                this.leftArm.z = this.leftArm.z - 0.3f;
            }

             */
            //this.body.zScale = 1.5f;
            /*
            if(this.rightArm != null) {
                rightArm.xScale = 1.5f;
                rightArm.zScale = 1.5f;
            }
            if(this.leftArm != null) {
                leftArm.xScale = 1.5f;
                leftArm.zScale = 2.0f;
            }

             */
            if(!golem.getMainHandItem().getDisplayName().getString().equals("[M134 Minigun]")){
                this.leftArm.yScale = 0.75f;
            }

            this.rightArm.z = 0;
            this.rightArm.z = this.rightArm.z - 0.3f;
            this.rightArm.yRot = 0;
            this.rightArm.yRot = this.rightArm.yRot + 0.3f;

            this.leftArm.z = 0;
            this.leftArm.z = this.leftArm.z - 0.3f;
            this.leftArm.yRot = 0;
            this.leftArm.yRot = this.leftArm.yRot + 0.3f;
            /*
            this.rightArm.z = 0.0F;
            this.rightArm.x = 0F;
            this.leftArm.z = 0.0F;
            this.leftArm.x = 0F;

             */
            InnerThirdPersonManager.setRotationAnglesHead(golem, this.rightArm, this.leftArm, this.head, this.head, limbSwingAmount);
            this.leftArm.visible = true;
            this.rightArm.visible = true;
            //ci.cancel();
        }
    }
}