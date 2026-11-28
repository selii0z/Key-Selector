package io.github.selii0z.keyselector.client;
import java.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class LauncherScreen extends Screen {
    private final String category;
    private final int page;
    private final List<Entry> entries=new ArrayList<>();
    private record Entry(String label,Runnable action){}
    public LauncherScreen(String category,int page){super(Component.literal("Key Selector"));this.category=category;this.page=page;}
    @Override protected void init(){
        entries.clear();
        var catalog=ModCatalog.scan();
        List<Entry> all=new ArrayList<>();
        if(category==null){
            for(String id:catalog.keySet())if(Preferences.INSTANCE.enabledCategories.contains(id))
                all.add(new Entry(ModCatalog.label(id),()->minecraft.setScreen(new LauncherScreen(id,0))));
        }else{
            for(KeyMapping m:catalog.getOrDefault(category,List.of()))
                all.add(new Entry(Component.translatable(m.getName()).getString(),()->{onClose();KeySelectorClient.activate(m);}));
        }
        int start=Math.min(page*6,all.size());
        entries.addAll(all.subList(start,Math.min(start+6,all.size())));
        if(page>0)entries.add(new Entry("Précédent",()->minecraft.setScreen(new LauncherScreen(category,page-1))));
        if(start+6<all.size())entries.add(new Entry("Suivant",()->minecraft.setScreen(new LauncherScreen(category,page+1))));
    }
    private int radius(){return Math.max(24,Math.min(140,Math.min(width,height)/2-25));}
    private int inner(){return radius()/3;}
    private int sector(double x,double y){
        int n=entries.size();double d=Math.hypot(x,y);
        if(n==0||d<inner()||d>radius())return -1;
        double a=(Math.atan2(x,-y)+Math.PI*2)%(Math.PI*2);
        double v=a*n/(Math.PI*2);
        if(n>1&&Math.abs(v-Math.floor(v)-0.5)<0.035)return -1;
        return (int)Math.floor(v+0.5)%n;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        int cx=width/2,cy=height/2,r=radius(),in=inner(),hover=sector(mx-cx,my-cy);
        for(int y=-r;y<=r;y++){
            int last=-2,from=-r;
            for(int x=-r;x<=r+1;x++){
                int s=x>r?-1:sector(x,y);
                if(s!=last){if(last>=0)g.fill(cx+from,cy+y,cx+x,cy+y+1,last==hover?0xFF527A60:0xF02B3632);from=x;last=s;}
            }
        }
        for(int y=-in;y<=in;y++){int x=(int)Math.sqrt(in*in-y*y);g.fill(cx-x,cy+y,cx+x+1,cy+y+1,0xF017211D);}
        for(int i=0;i<entries.size();i++){
            double a=i*Math.PI*2/entries.size();
            int x=cx+(int)(Math.sin(a)*(r+in)/2),y=cy-(int)(Math.cos(a)*(r+in)/2);
            g.drawCenteredString(font,font.plainSubstrByWidth(entries.get(i).label(),Math.max(20,r/2)),x,y-4,0xFFFFFF);
        }
        g.drawCenteredString(font,category==null?"MODS":"Retour",cx,cy-4,0xFFFFFF);
        g.drawCenteredString(font,category==null?"KEY SELECTOR":ModCatalog.label(category),cx,cy-r-14,0xFFFFFF);
        g.drawCenteredString(font,entries.isEmpty()?"Aucun raccourci — configuration F7":hover>=0?entries.get(hover).label():"Cliquez pour sélectionner",cx,cy+r+8,0xFFFFFF);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==1){back();return true;}
        if(button!=0)return false;
        double dx=x-width/2,dy=y-height/2;
        if(Math.hypot(dx,dy)<inner()){back();return true;}
        int s=sector(dx,dy);if(s>=0)entries.get(s).action().run();return true;
    }
    private void back(){if(category==null)onClose();else minecraft.setScreen(new LauncherScreen(null,0));}
    @Override public boolean isPauseScreen(){return false;}
}
