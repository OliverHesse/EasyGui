package net.lucent.easygui.gui.elements.built_in;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.textures.ITextureData;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Shows a texture. It is always as large as the texture, so use the scale to make it larger or smaller
 */
public class EasyImage extends RenderableElement {

    private ITextureData texture;

    /** @param texture null = no size, and nothing is drawn */
    public EasyImage(UIFrame frame, ITextureData texture) {
        this(frame,texture,0,0);
    }
    public EasyImage(UIFrame frame, ITextureData texture, int x, int y) {
        super(frame,x,y);
        setTexture(texture);
    }

    private void updateSize(){
        if(texture == null) applyShape(0,0);
        else applyShape(texture.getWidth(),texture.getHeight());
    }

    //the texture could change its own size, e.g. if it is animated
    @Override
    public void tick(int mouseX, int mouseY, float partialTick) {
        super.tick(mouseX, mouseY, partialTick);
        updateSize();
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if(texture != null) texture.render(guiGraphics);
    }

    //==================== GETTERS AND SETTERS ====================

    public ITextureData getTexture(){return texture;}
    /** @param texture null = no size, and nothing is drawn */
    public void setTexture(ITextureData texture){
        this.texture = texture;
        updateSize();
    }

    /** does nothing, the texture decides the size */
    @Override
    public void setWidth(int width) {}
    /** does nothing, the texture decides the size */
    @Override
    public void setHeight(int height) {}
    /** does nothing, the texture decides the size */
    @Override
    public void setShape(int width, int height) {}
}
