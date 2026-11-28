package io.github.selii0z.keyselector.client;
import net.minecraft.client.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;
public final class KeySelectorClient {
    private static final KeyMapping CONFIG=new KeyMapping("key.keyselector.config",GLFW.GLFW_KEY_F7,"key.categories.keyselector");
    private static final KeyMapping OPEN=new KeyMapping("key.keyselector.open",GLFW.GLFW_KEY_SLASH,"key.categories.keyselector");
    public static void registerKeys(RegisterKeyMappingsEvent event){event.register(CONFIG);event.register(OPEN);}
    @SubscribeEvent public static void onTick(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.screen!=null)return;
        if(CONFIG.consumeClick())mc.setScreen(new CatalogScreen());
        else if(OPEN.consumeClick())mc.setScreen(new LauncherScreen(null,0));
    }
    public static boolean keyEvent(int key,int scanCode,int action){return false;}
    public static boolean mouseEvent(int button,int action){return false;}
    public static void activate(KeyMapping mapping){
        var a=(io.github.selii0z.keyselector.mixin.KeyMappingAccessor)(Object)mapping;
        a.keyselector$setClickCount(a.keyselector$getClickCount()+1);
    }
}
