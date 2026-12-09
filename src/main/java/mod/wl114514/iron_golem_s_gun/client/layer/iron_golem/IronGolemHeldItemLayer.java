package mod.wl114514.iron_golem_s_gun.client.layer.iron_golem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(Dist.CLIENT)
public class IronGolemHeldItemLayer extends RenderLayer<IronGolem, IronGolemModel<IronGolem>> {
    private final ItemInHandRenderer itemInHandRenderer;
   // private final ItemRenderer itemRenderer;

    public IronGolemHeldItemLayer(RenderLayerParent<IronGolem, IronGolemModel<IronGolem>> parent) {
        super(parent);
       // this.itemRenderer = Minecraft.getInstance().getItemRenderer();
        this.itemInHandRenderer = Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer();
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, IronGolem golem, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        renderItemInHand(poseStack, bufferSource, packedLight, golem, golem.getMainHandItem(), true);
        if(!ForgeRegistries.ITEMS.getKey(golem.getMainHandItem().getItem()).toString().contains("tacz")) {
            renderItemInHand(poseStack, bufferSource, packedLight, golem, golem.getOffhandItem(), false);
        }
    }

    private void renderItemInHand(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, IronGolem golem, ItemStack itemStack, boolean isMainHand) {
        if (itemStack.isEmpty()) {
            return;
        }
        poseStack.pushPose();

        ModelPart arm = isMainHand ? this.getParentModel().rightArm : this.getParentModel().leftArm;
        arm.translateAndRotate(poseStack);
        double dx = 0.6825D;
        poseStack.translate(isMainHand ? -dx : dx, 1.4, !(itemStack.getItem() instanceof AxeItem) ? -0.2 : 0.05);
        if(itemStack.getItem() instanceof BowItem){
            poseStack.translate(-0.15,0,0);
        }
        if(ForgeRegistries.ITEMS.getKey(itemStack.getItem()).toString().contains("tacz")){
            poseStack.scale(1.25f,1.25f,1.25f);
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(1.75F, 1.75F, 1.75F);

        //this.itemRenderer.renderStatic(itemStack,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,packedLight,packedLight,poseStack,bufferSource,golem.level,golem.getId());
        //this.itemRenderer.renderStatic(golem,itemStack,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,false,poseStack,bufferSource,golem.level,packedLight,packedLight,0);
        this.itemInHandRenderer.renderItem(golem,itemStack,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,false,poseStack,bufferSource,packedLight);
       // System.err.println(packedLight);
        poseStack.popPose();
    }
}