package vexora.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EquipmentSlot;
import vexora.VexoraClient;
import vexora.core.Category;
import vexora.core.Module;
import vexora.core.Setting;
import vexora.ui.Ui;
import vexora.ui.theme.Theme;

/** Target HUD for the player currently under the crosshair. */
public final class TargetHudModule extends Module {
    private final Setting.Mode design=add(new Setting.Mode("Design","Sigma","Modern"));
    private final Setting.Slider x=add(new Setting.Slider("X",600,0,2500));
    private final Setting.Slider y=add(new Setting.Slider("Y",70,0,1500));
    private final Setting.Slider scale=add(new Setting.Slider("Scale",1.0,.6,1.8));
    private final Setting.Toggle distance=add(new Setting.Toggle("Show Distance",true));
    private float healthAnim=1f, visibility=0f;
    private PlayerEntity lastTarget;
    private double dragX,dragY; private boolean dragging;
    public TargetHudModule(){super("Target HUD", Category.HUD,true);}

    @Override public void onHudRender(DrawContext ctx){
        MinecraftClient mc=MinecraftClient.getInstance(); if(mc.player==null||mc.options.hudHidden)return;
        PlayerEntity target=null;
        if(mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity p && p!=mc.player) target=p;
        if(target!=null) lastTarget=target;
        float goal=target==null?0f:1f; visibility+=(goal-visibility)*.22f;
        if(lastTarget==null||visibility<.015f)return;
        Theme t=VexoraClient.theme(); float s=(float)scale.value;
        float hp=lastTarget.getHealth()/Math.max(1f,lastTarget.getMaxHealth());
        healthAnim+=(hp-healthAnim)*.18f;
        int px=(int)x.value,py=(int)y.value;
        if("Sigma".equals(design.value)) drawSigma(ctx,t,lastTarget,px,py,healthAnim,s,visibility);
        else drawModern(ctx,t,lastTarget,px,py,healthAnim,s,visibility,mc);
        if(mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen){int w="Sigma".equals(design.value)?190:218;ctx.fill(px,py,px+w,py+1,t.accent());ctx.fill(px,py+69,px+w,py+70,t.accent());ctx.fill(px,py,px+1,py+70,t.accent());ctx.fill(px+w-1,py,px+w,py+70,t.accent());}
    }

    private void drawAvatar(DrawContext c,PlayerEntity p,int x,int y){
        if(p instanceof AbstractClientPlayerEntity cp)c.drawTexture(RenderPipelines.GUI_TEXTURED,cp.getSkin().body().texturePath(),x,y,8f,8f,32,32,64,64,64,64,0xFFFFFFFF);
    }
    public boolean editorClick(double mx,double my){ if(mx>=x.value&&mx<=x.value+230&&my>=y.value&&my<=y.value+80){dragging=true;dragX=mx-x.value;dragY=my-y.value;return true;}return false;}
    public boolean isEditorDragging(){return dragging;}
    public void editorDrag(double mx,double my){if(dragging){x.set(mx-dragX);y.set(my-dragY);}}
    public void editorRelease(){dragging=false;}
    private void drawSigma(DrawContext c,Theme t,PlayerEntity p,int x,int y,float hp,float s,float alpha){
        int w=(int)(190*s),h=(int)(58*s); Ui.panel(c,t,x,y,w,h,Theme.alpha(t.panel(),alpha));
        c.fill(x+8,y+9,x+40,y+41,0xFF24202F); drawAvatar(c,p,x+8,y+9);
        Ui.text(c,p.getName().getString(),x+47,y+10,t.text());
        String health=String.format(java.util.Locale.ROOT,"%.1f / %.1f",Math.max(0,p.getHealth()),p.getMaxHealth());
        Ui.text(c,health,x+47,y+26,t.muted());
        c.fill(x+47,y+43,x+w-9,y+49,t.line()); c.fill(x+47,y+43,x+47+(int)((w-56)*Math.max(0,Math.min(1,hp))),y+49,t.accent());
    }
    private void drawModern(DrawContext c,Theme t,PlayerEntity p,int x,int y,float hp,float s,float alpha,MinecraftClient mc){
        int w=(int)(218*s),h=(int)(70*s); Ui.panel(c,t,x,y,w,h,Theme.alpha(t.panel(),alpha));
        c.fill(x+8,y+10,x+40,y+42,0xFF24202F); drawAvatar(c,p,x+8,y+10);
        Ui.text(c,p.getName().getString(),x+47,y+8,t.text());
        Ui.text(c,String.format(java.util.Locale.ROOT,"HP %.1f",Math.max(0,p.getHealth())),x+47,y+23,t.muted());
        int cx=x+w-25,cy=y+25; int radius=12; int segments=36; int active=(int)(segments*Math.max(0,Math.min(1,hp)));
        for(int i=0;i<segments;i++){double a=Math.PI*2*i/segments;int sx=cx+(int)(Math.cos(a)*radius),sy=cy+(int)(Math.sin(a)*radius);c.fill(sx,sy,sx+2,sy+2,i<active?t.accent():t.line());}
        ItemStack[] hands={p.getOffHandStack(),p.getMainHandStack()};
        for(int i=0;i<2;i++)if(!hands[i].isEmpty())c.drawItem(hands[i],x+8+i*19,y+48);
        EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
        for(int i=0;i<4;i++){ItemStack st=p.getEquippedStack(slots[i]);if(!st.isEmpty())c.drawItem(st,x+55+i*18,y+48);}
        if(distance.value){String d=String.format(java.util.Locale.ROOT,"%.1fm",mc.player.distanceTo(p));Ui.text(c,d,x+w-53,y+49,t.muted());}
    }
}
