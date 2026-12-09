package mod.wl114514.iron_golem_s_gun.main;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod("iron_golem_s_gun")
public class IronGolemSGunMod {
    public static final Logger LOGGER = LogManager.getLogger(IronGolemSGunMod.class);
    public static final String MODID = "iron_golem_s_gun";
    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue();
    private static final String PROTOCOL_VERSION = "1";

    public IronGolemSGunMod() {
        MinecraftForge.EVENT_BUS.register(this);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
    }
    PlayerRenderer
    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getTarget() instanceof IronGolem ironGolem)) return;
        if (ModList.get().isLoaded("armored_iron_golem")) return;
        ItemStack itemStack = event.getItemStack();
        Item item = itemStack.getItem();
        if(!event.getEntity().isShiftKeyDown()){
            if(item instanceof ArmorItem armorItem) {
                Player player = event.getEntity();
                InteractionHand hand = event.getHand();
                ItemStack heldItem = player.getItemInHand(hand);
                EquipmentSlot slot = armorItem.getEquipmentSlot();
                ItemStack golemArmor = ironGolem.getItemBySlot(slot);
                if (golemArmor.isEmpty()) {
                    ironGolem.setItemSlot(slot, heldItem.copy());
                    if(!player.isCreative() && !player.isSpectator()) {
                        player.setItemInHand(hand, ItemStack.EMPTY);
                    }
                } else {
                    player.setItemInHand(hand, golemArmor.copy());
                    ironGolem.setItemSlot(slot, heldItem.copy());
                }
            } else {
                Player player = event.getEntity();
                InteractionHand hand = event.getHand();
                if (hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty()) {
                    EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                    for (EquipmentSlot slot : slots) {
                        ItemStack golemArmor = ironGolem.getItemBySlot(slot);
                        if (!golemArmor.isEmpty()) {
                            player.setItemInHand(hand, golemArmor.copy());
                            ironGolem.setItemSlot(slot, ItemStack.EMPTY);
                            if (golemArmor.getItem() instanceof ArmorItem armorItem) {
                                ironGolem.playSound(armorItem.getEquipSound(), 1.5f, 1f);
                            } else {
                                ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 1f);
                            }
                            return;
                        }
                    }
                }
            }
        } else {
            Player player = event.getEntity();
            InteractionHand hand = event.getHand();
            ItemStack heldItem = player.getItemInHand(hand);
            if(!heldItem.isEmpty()){
                if(ironGolem.getMainHandItem().isEmpty()){
                    ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 1f);
                    ironGolem.setItemSlot(EquipmentSlot.MAINHAND, heldItem);
                    if(!player.isCreative() && !player.isSpectator()) {
                        player.setItemInHand(hand, ItemStack.EMPTY);
                    }
                } else {
                    if(ironGolem.getOffhandItem().isEmpty()) {
                        ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 1f);
                        ironGolem.setItemSlot(EquipmentSlot.OFFHAND, heldItem);
                        if(!player.isCreative() && !player.isSpectator()) {
                            player.setItemInHand(hand, ItemStack.EMPTY);
                        }
                    }
                }
            } else {
                if (hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty()) {
                    EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
                    for (EquipmentSlot slot : slots) {
                        ItemStack golemArmor = ironGolem.getItemBySlot(slot);
                        if (!golemArmor.isEmpty()) {
                            player.setItemInHand(hand, golemArmor.copy());
                            ironGolem.setItemSlot(slot, ItemStack.EMPTY);
                            if (golemArmor.getItem() instanceof ArmorItem armorItem) {
                                ironGolem.playSound(armorItem.getEquipSound(), 1.5f, 1f);
                            } else {
                                ironGolem.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 1f);
                            }
                            return;
                        }
                    }
                }
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void joinWorld(EntityJoinLevelEvent event){
        Entity entity = event.getEntity();
        if(entity instanceof IronGolem ironGolem){
            ironGolem.getPersistentData().putBoolean("stop",false);
        }
    }
}