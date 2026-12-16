package net.lucent.easygui.gui.overaly;

import com.mojang.blaze3d.platform.InputConstants;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.screen.IEasyScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.client.input.KeyEvent;

import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;


//TODO add all events
//TODO add mouse move events since i can tell mc to "release mouse"
public class EasyOverlayLayer implements IEasyScreen, GuiLayer {

    private  UIFrame frame;
    private final EasyOverlayType type;
    int oldWidth;
    int oldHeight;
    double oldGuiScale = 1.0;
    public EasyOverlayLayer(UIFrame frame, EasyOverlayType type){
        this.frame = frame;
        this.type = type;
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

        double mouseX = handler.xpos()/scale;
        double mouseY = handler.ypos()/scale;
        //run every frame, so an element also finds out when it moved under (or away from) a mouse that is not moving
        getUIFrame().mouseMoved(mouseX,mouseY);
        getUIFrame().run(guiGraphics,(int) mouseX,(int) mouseY,deltaTracker.getGameTimeDeltaTicks());
        getUIFrame().renderDeferredTooltip(guiGraphics);
    }

    //TODO not subscribed to anything yet, so overlays do not get key events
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
