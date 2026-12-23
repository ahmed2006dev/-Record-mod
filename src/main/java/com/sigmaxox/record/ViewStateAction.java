package com.sigmaxox.record;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.action.Action;
import com.moulberry.flashback.playback.ReplayServer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

public class ViewStateAction implements Action {

    public static final ViewStateAction INSTANCE = new ViewStateAction();

    // The "optional" suffix lets Flashback open the replay even without this mod.
    private static final Identifier NAME =
            Identifier.fromNamespaceAndPath("record", "action/view_state_optional");

    @Override
    public Identifier name() {
        return NAME;
    }

    @Override
    public void handle(ReplayServer replayServer, RegistryFriendlyByteBuf buf) {
        int camera = buf.readByte();
        boolean hitboxes = buf.readBoolean();

        // Playback runs on the replay server thread; change the view on the client thread.
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            // Otherwise Flashback forces first person.
            Flashback.getConfig().advanced.disableThirdPersonCancel = true;

            CameraType type = CameraType.values()[camera];
            if (client.options.getCameraType() != type) {
                client.options.setCameraType(type);
            }
            if (client.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES) != hitboxes) {
                client.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES,
                        hitboxes ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
            }
        });
    }
}
