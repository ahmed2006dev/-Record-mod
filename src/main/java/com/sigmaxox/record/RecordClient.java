package com.sigmaxox.record;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.action.ActionRegistry;
import com.moulberry.flashback.record.Recorder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;

public class RecordClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ActionRegistry.register(ViewStateAction.INSTANCE);
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    // Writes F5 + hitbox state once per tick (a few bytes), so seeking also works.
    private void onTick(Minecraft client) {
        Recorder recorder = Flashback.RECORDER;
        if (recorder == null || client.player == null || Flashback.isInReplay()) {
            return;
        }

        int camera = client.options.getCameraType().ordinal();
        boolean hitboxes = client.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES);

        recorder.submitCustomTask(writer -> {
            writer.startAction(ViewStateAction.INSTANCE);
            writer.friendlyByteBuf().writeByte(camera);
            writer.friendlyByteBuf().writeBoolean(hitboxes);
            writer.finishAction(ViewStateAction.INSTANCE);
        });
    }
}
