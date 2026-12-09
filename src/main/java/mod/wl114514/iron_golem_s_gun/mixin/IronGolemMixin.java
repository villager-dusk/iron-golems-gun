package mod.wl114514.iron_golem_s_gun.mixin;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import dev.xkmc.mob_weapon_api.api.ai.ISmartUser;
import dev.xkmc.mob_weapon_api.api.ai.IWeaponHolder;
import mod.wl114514.iron_golem_s_gun.method.Method_114514;
import mod.wl114514.iron_golem_s_gun.tacz.content.TaczGunAttackGoal;
import mod.wl114514.iron_golem_s_gun.tacz.content.TaczSmartMainGunGoal;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

@Mixin(IronGolem.class)
public abstract class IronGolemMixin extends Entity implements IGunOperator {
    @Unique
    private final ShooterDataHolder tacz$data = new ShooterDataHolder();

    private static int pickupCooldown = 0;
    private IronGolem ironGolem = (IronGolem) (Object)this;
    private int seeTime;
    private final double speedModifier = 1;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;
    public int attackTime = - 1;

    public IronGolemMixin(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void onMobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        IronGolem golem = (IronGolem)(Object)this;
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.getItem() == Items.STICK) {
            if (!golem.level().isClientSide) {
                if(!golem.getPersistentData().getBoolean("stop")){
                    golem.getPersistentData().putBoolean("stop",true);
                    player.sendSystemMessage(Component.literal("已切换为停止移动模式"));
                } else {
                    if(golem.getPersistentData().getBoolean("stop")){
                        golem.getPersistentData().putBoolean("stop",false);
                    }
                    player.sendSystemMessage(Component.literal("已切换为保持移动模式"));
                }
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(
            method = "createAttributes",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void gun(CallbackInfoReturnable<AttributeSupplier.Builder> cir){
        cir.cancel();
        cir.setReturnValue(Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.35).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.FOLLOW_RANGE,1000f));
    }

    @Inject(
            method = "hurt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void guard(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir){
        Entity entity = source.getEntity();
        if(entity instanceof Player player) {
            IronGolem golem = (IronGolem) (Object) this;
            ItemStack itemStack = player.getMainHandItem();
            if (itemStack.getItem() == Items.STICK) {
                cir.setReturnValue(false);
                if (!golem.level().isClientSide) {
                    if (!golem.getPersistentData().getBoolean("stop")) {
                        golem.getPersistentData().putBoolean("stop", true);
                        player.sendSystemMessage(Component.literal("已切换为停止移动模式"));
                    } else {
                        if (golem.getPersistentData().getBoolean("stop")) {
                            golem.getPersistentData().putBoolean("stop", false);
                        }
                        player.sendSystemMessage(Component.literal("已切换为保持移动模式"));
                    }
                }
            }
        }
    }

    @Inject(
            method = "registerGoals",
            at = @At("HEAD")
    )
    private void goals(CallbackInfo ci){
        IronGolem ironGolem1 = (IronGolem) (Object)this;
        IWeaponHolder weaponHolderMain = new IWeaponHolder() {
            @Override
            public InteractionHand getWeaponHand() {
                return InteractionHand.MAIN_HAND;
            }

            @Override
            public void setInRangeAttack(boolean b) {
            }

            @Override
            public ISmartUser toUser() {
                return (ISmartUser) ironGolem1;
            }
        };
        ironGolem1.goalSelector.addGoal(1, new TaczSmartMainGunGoal<>(ironGolem1, weaponHolderMain, null, 0.5, 100));
        //ironGolem1.goalSelector.addGoal(1, new TaczGunAttackGoal<>(ironGolem1,2.0d));
    }

    @Unique
    public void initialData() {
        IronGolem ironGolem1 = (IronGolem) (Object)this;
        this.tacz$data.initialData();
        this.tacz$data.currentGunItem = () -> {
            return ironGolem1.getMainHandItem();
        };
        AttachmentPropertyManager.postChangeEvent(ironGolem1, ironGolem1.getMainHandItem());

        this.tacz$data.initialData();
        this.tacz$data.currentGunItem = () -> {
            return ironGolem1.getOffhandItem();
        };
        AttachmentPropertyManager.postChangeEvent(ironGolem1, ironGolem1.getOffhandItem());
    }

    @Inject(
            method = "aiStep",
            at = @At("HEAD")
    )
    private void sb3(CallbackInfo ci) {
        if (pickupCooldown > 0) {
            pickupCooldown--;
            return;
        }
        if(ironGolem.isAlive() && ironGolem.tickCount % 60 == 0 && ironGolem.getHealth() < ironGolem.getMaxHealth()){
            ironGolem.heal(1f);
            Method_114514.entity_use_command(ironGolem,"/particle minecraft:heart ~ ~2.4 ~");
        }
        if (ironGolem.getPersistentData().getBoolean("stop") && ironGolem.isAlive()) {
            if(ironGolem.tickCount % 17 == 0) {
                Method_114514.entity_use_command(ironGolem, "/effect give @s minecraft:slowness 1 255 true");
            }
            ironGolem.getNavigation().stop();
        }
        if(ironGolem.isAlive()) {
            if(ironGolem.getTarget() != null){
                this.lookAt(EntityAnchorArgument.Anchor.EYES,ironGolem.getTarget().getEyePosition());
            }
            final Vec3 box = new Vec3(ironGolem.getX(), ironGolem.getY(), ironGolem.getZ());
            List<ItemEntity> entityInBox = ironGolem.level.getEntitiesOfClass(ItemEntity.class, new AABB(box, box).inflate(4 / 2d), e -> e != null && e.isAlive() && !e.getItem().isEmpty()).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(box))).toList();
            for (ItemEntity entityiterator : entityInBox) {
                ItemStack itemStack = entityiterator.getItem();
                if (entityiterator.distanceToSqr(ironGolem) > 4.0) continue;
                if (isItem(itemStack)) {
                    ItemStack mainHand = ironGolem.getMainHandItem();
                    if (mainHand.isEmpty()) {
                        ironGolem.setItemSlot(EquipmentSlot.MAINHAND, itemStack.copy());
                        entityiterator.discard();
                        pickupCooldown = 5;
                        ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                        break;
                    } else {
                        ItemStack offHand = ironGolem.getOffhandItem();
                        if (offHand.isEmpty()) {
                            ironGolem.setItemSlot(EquipmentSlot.OFFHAND, itemStack.copy());
                            entityiterator.discard();
                            pickupCooldown = 5;
                            ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                            break;
                        }
                    }
                }
            }
        }
    }

    private boolean isItem(ItemStack stack) {
        return ForgeRegistries.ITEMS.getKey(stack.getItem()).toString().contains("tacz");
    }

}