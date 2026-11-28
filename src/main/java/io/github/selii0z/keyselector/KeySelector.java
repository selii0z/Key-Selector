package io.github.selii0z.keyselector;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import io.github.selii0z.keyselector.client.KeySelectorClient;

@Mod(value = KeySelector.MOD_ID, dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class KeySelector {
    public static final String MOD_ID = "keyselector";
    public KeySelector(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener(KeySelectorClient::registerKeys);
        NeoForge.EVENT_BUS.register(KeySelectorClient.class);
    }
}
