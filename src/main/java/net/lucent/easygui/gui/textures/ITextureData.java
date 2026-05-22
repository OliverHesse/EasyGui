package net.lucent.easygui.gui.textures;


import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public interface ITextureData {

    Identifier getResource();

    int getTextureWidth();
    int getTextureHeight();

    int getWidth();
    int getHeight();

    void render(GuiGraphicsExtractor guiGraphics);
    void render(GuiGraphicsExtractor guiGraphics, int widthOverride, int heightOverride);
    void renderAt(GuiGraphicsExtractor guiGraphics,int x, int y);
    void renderAt(GuiGraphicsExtractor guiGraphics,int x,int y, int widthOverride,int heightOverride);
    void renderWithOffset(GuiGraphicsExtractor guiGraphicsExtractor,int u,int v);
    void renderWithOffset(GuiGraphicsExtractor guiGraphicsExtractor,int u,int v,int widthOverride,int heightOverride);
    void renderWithOffestAt(GuiGraphicsExtractor guiGraphics,int x,int y,int u,int v, int widthOverride,int heightOverride);


}
