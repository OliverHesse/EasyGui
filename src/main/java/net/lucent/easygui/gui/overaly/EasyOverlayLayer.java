package net.lucent.easygui.gui.overaly;

import com.mojang.blaze3d.platform.InputConstants;
import net.lucent.easygui.gui.UIFrame;
import net.lucent.easygui.screen.IEasyScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

import java.awt.event.MouseEvent;


//TODO by default cannot detect screen resize
//TODO add all events
//TODO add mouse move events since i can tell mc to "release mouse"
public class EasyOverlayLayer implements IEasyScreen, GuiLayer {

    private  UIFrame frame;
    private final EasyOverlayType type;
    double oldMouseX;
    double oldMouseY;
    int oldWidth;
    int oldHeight;
    double oldGuiScale = 1.0;
    public EasyOverlayLayer(UIFrame frame, EasyOverlayType type){
        this.frame = frame;
        this.type = type;
        NeoForge.EVENT_BUS.register(this);
    }

    @Override
    public UIFrame getUIFrame() {
        return frame;
    }



    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        MouseHandler handler = Minecraft.getInstance().mouseHandler;
        int width =  Minecraft.getInstance().getWindow().getWidth();
        int height =  Minecraft.getInstance().getWindow().getHeight();
        double scale = Minecraft.getInstance().getWindow().getGuiScale();
        if(width != oldWidth || height != oldHeight || oldGuiScale != scale){
            frame.onWindowResize(Minecraft.getInstance());
            oldWidth = width;
            oldHeight = height;
            oldGuiScale = scale;
        }

        getUIFrame().mouseMoved(Minecraft.getInstance().mouseHandler.xpos()/scale,Minecraft.getInstance().mouseHandler.ypos()/scale);

        getUIFrame().run(
                guiGraphics,
                (int) (Minecraft.getInstance().mouseHandler.xpos()/scale), (int) (Minecraft.getInstance().mouseHandler.ypos()/scale),
                deltaTracker.getGameTimeDeltaTicks());
    }

    @SubscribeEvent
    private void onClientTick(ClientTickEvent.Pre event){
        double mouseX = Minecraft.getInstance().mouseHandler.xpos();
        double mouseY = Minecraft.getInstance().mouseHandler.ypos();
        if(oldMouseX != mouseX || oldMouseY != mouseY){
            getUIFrame().mouseMoved(mouseX,mouseY);
            oldMouseY = mouseY;
            oldMouseX = mouseX;
        }


    }



    public void onInputEvent(InputEvent.Key keyEvent){
        if(keyEvent.getAction() == InputConstants.PRESS){
            getUIFrame().keyPressed(new KeyEvent(keyEvent.getKey(),keyEvent.getScanCode(),keyEvent.getModifiers()));
        }else{
            getUIFrame().keyReleased(new KeyEvent(keyEvent.getKey(),keyEvent.getScanCode(),keyEvent.getModifiers()));
        }
    }





    @Override
    public void setUIFrame(UIFrame frame) {
        this.frame = frame;
    }


}
