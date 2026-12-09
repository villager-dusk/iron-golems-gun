package mod.wl114514.iron_golem_s_gun.method;

import mod.wl114514.iron_golem_s_gun.main.IronGolemSGunMod;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class Method_114514 {
    public static boolean checkFriendlyFire(@NotNull Entity target, @NotNull Entity owner) {
        if (owner.getType() == target.getType() || owner.isAlliedTo(target)) {
            return true;
        }
        return false;
    }
    //例如：
    //Method_114514.entity_use_command(entity,"/weather clear");
    //要加斜杠
    public static void entity_use_command(Entity entity,String command){
        try {
            if (!entity.level.isClientSide() && entity.getServer() != null && entity.level.getServer() != null) {
                entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level instanceof ServerLevel ? (ServerLevel) entity.level : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level.getServer(), entity), command);
            }
        } catch (Exception e){
            IronGolemSGunMod.LOGGER.error(entity.getDisplayName().getString() + " was failed to use command : " + command + " , err in : " + e);
        }
    }

    //空间距离
    public static double entity1_distance_to_entity2_xyz(Entity entity1, Entity entity2){
        float deltaX = (float)(entity1.getX() - entity2.getX());
        float deltaY = (float)(entity1.getY() - entity2.getY());
        float deltaZ = (float)(entity1.getZ() - entity2.getZ());
        float squared_deltaX = deltaX * deltaX;
        float squared_deltaY = deltaY * deltaY;
        float squared_deltaZ = deltaZ * deltaZ;
        return Math.sqrt(squared_deltaX + squared_deltaY + squared_deltaZ);
    }

    //平面距离
    public static double entity1_distance_to_entity2_xy(Entity entity1, Entity entity2){
        float deltaX = (float)(entity1.getX() - entity2.getX());
        float deltaZ = (float)(entity1.getZ() - entity2.getZ());
        float squared_deltaX = deltaX * deltaX;
        float squared_deltaZ = deltaZ * deltaZ;
        return Math.sqrt(squared_deltaX + squared_deltaZ);
    }


    public static void send_message_to_all_over_the_world(Level world,String message){
        if (!world.isClientSide() && world.getServer() != null)
            world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(message), false);
    }

    public static void send_message_to_all_over_the_world_by_sb_self(Entity entity,Level world,String message,boolean enable_translate){
        String send_message = "<" + entity.getDisplayName().getString() + "> " + message;
        if(enable_translate) {
            if (!world.isClientSide() && world.getServer() != null)
                world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(send_message), false);
        } else {
            if (!world.isClientSide() && world.getServer() != null)
                world.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(send_message), false);
        }
    }

    public static Entity NearestEntity(Entity sourceEntity, double searchRadius) {
        /*if (sourceEntity.level.isClientSide()) {
            return sourceEntity;
        }
         */
        List<Entity> nearbyEntities = sourceEntity.level.getEntities(sourceEntity, sourceEntity.getBoundingBox().inflate(searchRadius), entity -> entity != sourceEntity && entity.isAlive());
        Entity nearestEntity = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Entity entity : nearbyEntities) {
            double distance = sourceEntity.distanceToSqr(entity);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestEntity = entity;
                if(nearestEntity instanceof Projectile projectile){
                    nearestEntity = projectile.getOwner();
                }
            }
        }
        return nearestEntity;
    }

    public static void setMaxHealth(LivingEntity entity, double maxHealth) {
        AttributeInstance maxHealthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttribute != null) {
            maxHealthAttribute.setBaseValue(maxHealth);
            entity.setHealth(entity.getMaxHealth());
        }
    }

    public static void throweffect_up(LivingEntity entity,Potion potion){
        Vec3 $$2 = entity.getDeltaMovement();
        double $$3 = entity.getX() + $$2.x - entity.getX();
        double $$4 = entity.getEyeY() - 1.100000023841858 - entity.getY();
        double $$5 = entity.getZ() + $$2.z - entity.getZ();
        double d = Math.sqrt($$3 * $$3 + $$5 * $$5);
        ThrownPotion $$8 = new ThrownPotion(entity.level, entity);
        $$8.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion));
        $$8.setXRot($$8.getXRot() - -20.0F);
        $$8.shoot($$3, $$4 + d * 0.2 , $$5, 0.45F, 4.0F);
        if (!entity.isSilent()) {
            entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.WITCH_THROW, entity.getSoundSource(), 1.0F, 0.8F + entity.getRandom().nextFloat() * 0.4F);
        }
        entity.level.addFreshEntity($$8);
    }

    public static void play_sound(Entity entity,String soundpath){
        if(entity == null){
            return;
        }
        Level _level = entity.level;
        double x = entity.getX(),y = entity.getY(),z = entity.getZ();
        try {
            if (!_level.isClientSide()) {
                _level.playSound(null, new BlockPos((int)x, (int)y, (int)z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, 1.5f, 1);
            } else {
                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, 1.5f, 1, false);
            }
        } catch (Exception e){
            System.err.println("failed to playsonund : " + soundpath + " , err in : " + e);
        }
    }

    public static void play_sound(Entity entity,String soundpath,float xd,float yd){
        if(entity == null){
            return;
        }
        Level _level = entity.level;
        double x = entity.getX(),y = entity.getY(),z = entity.getZ();
        try {
            if (!_level.isClientSide()) {
                _level.playSound(null, new BlockPos((int)x, (int)y, (int)z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, xd, yd);
            } else {
                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, xd, yd, false);
            }
        } catch (Exception e){
            System.err.println("failed to playsonund : " + soundpath + " , err in : " + e);
        }
    }

    public static void play_sound(Level world,Vec3 pos,String soundpath,float xd,float yd){
        if(world == null || pos == null){
            return;
        }
        double x = pos.x,y = pos.y,z = pos.z;
        try {
            if (!world.isClientSide()) {
                world.playSound(null, new BlockPos((int)x, (int)y, (int)z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, xd, yd);
            } else {
                world.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundpath)), SoundSource.NEUTRAL, xd, yd, false);
            }
        } catch (Exception e){
            System.err.println("failed to playsonund : " + soundpath + " , err in : " + e);
        }
    }
}
