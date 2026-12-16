package net.lucent.easygui.gui.overaly;

import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.screen.IEasyScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.neoforged.neoforge.client.gui.GuiLayer;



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
        //minecraft only does this for its own layers
        if(Minecraft.getInstance().options.hideGui) return;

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

        //out of bounds, so nothing is hovered while the mouse is locked or used by a screen
        int mouseX = Integer.MAX_VALUE;
        int mouseY = Integer.MAX_VALUE;
        if(!handler.isMouseGrabbed() && Minecraft.getInstance().screen == null){
            double scaledX = handler.xpos()/scale;
            double scaledY = handler.ypos()/scale;
            mouseX = (int) scaledX;
            mouseY = (int) scaledY;
            //run every frame, so an element also finds out when it moved under (or away from) a mouse that is not moving
            getUIFrame().mouseMoved(scaledX,scaledY);
        }
        getUIFrame().run(guiGraphics,mouseX,mouseY,deltaTracker.getGameTimeDeltaTicks());
        getUIFrame().renderDeferredTooltip(guiGraphics);
    }

    @Override
    public void setUIFrame(UIFrame frame) {
        this.frame = frame;
    }


}
