package me.bbijabnpobatejb.waila.service;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.bbijabnpobatejb.waila.listeners.WailaHudListener;
import me.bbijabnpobatejb.waila.render.WailaHudRenderer;
import me.bbijabnpobatejb.waila.ui.WailaHud;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the lifecycle of HUD updates and player HUD instances.
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WailaHudService {
    Map<PlayerRef, WailaHud> playerWailaHud = new ConcurrentHashMap<>();
    WailaHudListener listener = new WailaHudListener();
    WailaHudRenderer renderer = new WailaHudRenderer();

    public void setup() {
        listener.register();
    }

    public void onTick(Player player, PlayerRef playerRef, CommandBuffer<EntityStore> commandBuffer) {

        val wailaHud = playerWailaHud.computeIfAbsent(playerRef, WailaHud::new);
        val canShow = (player.getWindowManager().getWindows().isEmpty() && player.getPageManager().getCustomPage() == null);
        if (!canShow) return;

        renderer.onTick(wailaHud, player, playerRef, commandBuffer);

        val hudManager = player.getHudManager();
        if (hudManager.getCustomHud(wailaHud.getKey()) == wailaHud) {
            wailaHud.show();
        } else {
            hudManager.addCustomHud(playerRef, wailaHud);
        }
    }

    public void updatePreview(PlayerRef playerRef, boolean preview, boolean mirrorX, float guiScale, int guiOffsetX, int guiOffsetY) {
        val wailaHud = playerWailaHud.get(playerRef);
        if (wailaHud == null) return;
        wailaHud.setPreview(preview);
        wailaHud.setMirrorX(mirrorX);
        wailaHud.setPreviewGuiScale(guiScale);
        wailaHud.setPreviewGuiOffsetX(guiOffsetX);
        wailaHud.setPreviewGuiOffsetY(guiOffsetY);
    }
}