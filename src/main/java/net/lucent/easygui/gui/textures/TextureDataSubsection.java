package net.lucent.easygui.gui.textures;


import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;


public record TextureDataSubsection(
        Identifier texture,
        int textureWidth,
        int textureHeight,
        int u,
        int v,
        int width,
        int height
) implements ITextureData{

    @Override
    public Identifier getResource() {
        return texture;
    }

    @Override
    public int getTextureWidth() {
        return textureWidth;
    }

    @Override
    public int getTextureHeight() {
        return textureHeight;
    }

    @Override
    public int getWidth() {
        return width();
    }

    @Override
    public int getHeight() {
        return height();
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,texture,0,0,u,v,getWidth(),getHeight(),getTextureWidth(),getTextureHeight());

    }

    @Override
    public void renderAt(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,v,getWidth(),getHeight(),getTextureWidth(),getTextureHeight());
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int widthOverride, int heightOverride){
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,texture,0,0,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());

    }

    @Override
    public void renderAt(GuiGraphicsExtractor guiGraphics, int x, int y, int widthOverride, int heightOverride) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderWithOffset(GuiGraphicsExtractor extractor, int u, int v) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,texture,0,0,u,v,getWidth(),getHeight(),getTextureWidth(),getTextureHeight());

    }

    @Override
    public void renderWithOffset(GuiGraphicsExtractor extractor, int u, int v, int widthOverride, int heightOverride) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,texture,0,0,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderWithOffestAt(GuiGraphicsExtractor extractor, int x, int y, int u, int v, int widthOverride, int heightOverride) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,texture,x,y,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());

    }
}
