package net.lucent.easygui.gui.textures;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;

public record TextureData(Identifier identifier, int textureWidth, int textureHeight) implements ITextureData {

    @Override
    public Identifier getResource() {
        return identifier;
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
        return textureWidth;
    }

    @Override
    public int getHeight() {
        return textureHeight;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,identifier,0,0,0,0,getTextureWidth(),getTextureHeight(),getTextureWidth(),getTextureHeight());
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int widthOverride, int heightOverride) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,identifier,0,0,0,0,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderAt(GuiGraphicsExtractor guiGraphics, int x, int y){
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,identifier,x,y,0,0,getTextureWidth(),getTextureHeight(),getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderAt(GuiGraphicsExtractor guiGraphics, int x, int y, int widthOverride, int heightOverride) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED,identifier,x,y,0,0,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderWithOffset(GuiGraphicsExtractor extractor, int u, int v) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,identifier,0,0,u,v,getTextureWidth(),getTextureHeight(),getTextureWidth(),getTextureHeight());
    }

    @Override
    public void renderWithOffset(GuiGraphicsExtractor extractor, int u, int v, int widthOverride, int heightOverride) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,identifier,0,0,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());

    }

    @Override
    public void renderWithOffestAt(GuiGraphicsExtractor extractor, int x, int y, int u, int v, int widthOverride, int heightOverride) {
        extractor.blit(RenderPipelines.GUI_TEXTURED,identifier,x,y,u,v,widthOverride,heightOverride,getTextureWidth(),getTextureHeight());

    }
}
