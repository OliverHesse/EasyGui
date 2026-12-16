package net.lucent.easygui.gui.paint;

import net.lucent.easygui.gui.textures.ITextureData;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Fills an area, e.g. the background of an element. Can be a lambda, and can be shared between elements
 */
@FunctionalInterface
public interface IPaint {

    /**
     * draws from (0,0) to (width,height), the position of the element is already applied
     */
    void paint(GuiGraphicsExtractor guiGraphics,int width,int height);

    /** @param color argb */
    static IPaint color(int color){
        return (guiGraphics,width,height) -> guiGraphics.fill(0,0,width,height,color);
    }

    /** colors are argb */
    static IPaint verticalGradient(int top,int bottom){
        return (guiGraphics,width,height) -> guiGraphics.fillGradient(0,0,width,height,top,bottom);
    }

    /** colors are argb */
    static IPaint horizontalGradient(int left,int right){
        return (guiGraphics,width,height) -> {
            //minecraft only has vertical gradients, so this draws one that is turned on its side
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(0,height);
            guiGraphics.pose().rotate((float) (-Math.PI/2));
            guiGraphics.fillGradient(0,0,height,width,left,right);
            guiGraphics.pose().popMatrix();
        };
    }

    /**
     * repeats the texture, starting in the top left corner
     */
    static IPaint pattern(ITextureData texture){
        return (guiGraphics,width,height) -> {
            int tileWidth = texture.getWidth();
            int tileHeight = texture.getHeight();
            if(tileWidth <= 0 || tileHeight <= 0) return;
            //one by one, since repeating it in a single draw would also repeat the rest of the image for a subsection
            for(int x = 0;x < width;x += tileWidth){
                for(int y = 0;y < height;y += tileHeight){
                    texture.renderAt(guiGraphics,x,y,Math.min(tileWidth,width-x),Math.min(tileHeight,height-y));
                }
            }
        };
    }
}
