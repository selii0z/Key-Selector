package io.github.selii0z.keyselector.client;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
public final class ModCatalog {
    public static Map<String,List<KeyMapping>> scan() {
        Map<String,List<KeyMapping>> result = new TreeMap<>();
        for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) {
            String category = mapping.getCategory();
            if (category.equals("key.categories.keyselector") || Set.of("key.categories.movement","key.categories.gameplay","key.categories.inventory","key.categories.creative","key.categories.multiplayer","key.categories.ui","key.categories.misc").contains(category)) continue;
            result.computeIfAbsent(category,k->new ArrayList<>()).add(mapping);
        }
        result.values().forEach(list->list.sort(Comparator.comparing(m->Component.translatable(m.getName()).getString())));
        return result;
    }
    public static String label(String category) {return Component.translatable(category).getString();}
}
