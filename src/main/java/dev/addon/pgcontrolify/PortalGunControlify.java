package dev.addon.pgcontrolify;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Portal Gun shoots the blue portal from a raw mouse event, which Controlify never fires:
 * it only presses the attack KeyMapping. So we watch the KeyMapping instead.
 * A real mouse click is cancelled by Portal Gun before it reaches the KeyMapping, so no double shot.
 */
@Mod("pgcontrolify")
@Mod.EventBusSubscriber(modid = "pgcontrolify", value = Dist.CLIENT)
public class PortalGunControlify {
    private static final ResourceLocation PORTAL_GUN = new ResourceLocation("portalgun", "portal_gun");
    private static boolean wasDown;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        boolean down = mc.options.keyAttack.isDown();
        boolean pressed = down && !wasDown; // one shot per press, not one per tick
        wasDown = down;

        Item gun = heldGun(mc);
        if (pressed && gun != null && mc.screen == null && !mc.player.getCooldowns().isOnCooldown(gun)) {
            shootBlue();
        }
    }

    /** Same as with the mouse: the gun never swings, punches or mines. */
    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && heldGun(Minecraft.getInstance()) != null) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    private static Item heldGun(Minecraft mc) {
        if (mc.player == null) return null;
        Item item = mc.player.getMainHandItem().getItem();
        return PORTAL_GUN.equals(ForgeRegistries.ITEMS.getKey(item)) ? item : null;
    }

    // Reflection: avoids needing the Immersive Portals jar to build.
    private static void shootBlue() {
        try {
            Class.forName("qouteall.q_misc_util.api.McRemoteProcedureCall")
                    .getMethod("tellServerToInvoke", String.class, Object[].class)
                    .invoke(null, "tk.meowmc.portalgun.misc.RemoteCallables.onClientLeftClickPortalGun", new Object[0]);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Immersive Portals API changed", e);
        }
    }
}
