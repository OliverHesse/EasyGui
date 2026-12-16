package net.lucent.easygui.gui.elements.built_in;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.paint.IPaint;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Groups other elements. Draws nothing itself unless it is given a background.
 * It does not cut off its children, use setCullable for that
 */
public class EasyContainer extends RenderableElement {

    private IPaint background; //null = no background

    public EasyContainer(UIFrame frame) {
        super(frame);
    }
    public EasyContainer(UIFrame frame, int x, int y) {
        super(frame,x,y);
    }
    public EasyContainer(UIFrame frame, int x, int y, int width, int height) {
        super(frame,x,y);
        setShape(width,height);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if(background != null) background.paint(guiGraphics,getWidth(),getHeight());
    }

    //==================== GETTERS AND SETTERS ====================

    public IPaint getBackground(){return background;}
    /** @param background fills the whole container, null = no background */
    public void setBackground(IPaint background){this.background = background;}
}
