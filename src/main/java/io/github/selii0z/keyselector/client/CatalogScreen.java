package io.github.selii0z.keyselector.client;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import java.util.*;
public final class CatalogScreen extends Screen {
    private int page;
    public CatalogScreen(){super(Component.literal("Key Selector"));}
    private void refresh(){clearWidgets();init();}
    private void button(String s,int x,int y,int w,Runnable r){addRenderableWidget(Button.builder(Component.literal(s),b->r.run()).bounds(x,y,w,20).build());}
    @Override protected void init(){
        var catalog=ModCatalog.scan();
        var categories=new ArrayList<>(catalog.keySet());
        var prefs=Preferences.INSTANCE;
        int rows=Math.max(1,(height-80)/24);
        page=Math.max(0,Math.min(page,Math.max(0,(categories.size()-1)/rows)));
        int w=Math.min(300,width-16),x=(width-w)/2;
        for(int i=page*rows;i<Math.min(categories.size(),(page+1)*rows);i++){
            String id=categories.get(i);
            String label=ModCatalog.label(id)+" ("+catalog.get(id).size()+")";
            button((prefs.enabledCategories.contains(id)?"[X] ":"[ ] ")+font.plainSubstrByWidth(label,w-35),x,32+(i-page*rows)*24,w,()->{if(!prefs.enabledCategories.remove(id))prefs.enabledCategories.add(id);prefs.save();refresh();});
        }
        button("<",x,height-30,30,()->{page--;refresh();});
        button(">",x+34,height-30,30,()->{page++;refresh();});
        button("Terminer",x+68,height-30,w-68,this::onClose);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        g.fill(0,0,width,height,0xD0182020);
        g.drawCenteredString(font,"KEY SELECTOR — Choisir les mods",width/2,12,0xFFFFFF);
        super.render(g,mx,my,delta);
    }
    @Override public boolean isPauseScreen(){return false;}
}
