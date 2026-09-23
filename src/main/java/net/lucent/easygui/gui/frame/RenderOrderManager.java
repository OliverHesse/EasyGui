package net.lucent.easygui.gui.frame;

import net.lucent.easygui.gui.RenderableElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/**
 * A class that manages the elements of a frame, as well as the order in which they should be rendered
 */
public class RenderOrderManager {
    private final List<RenderableElement> elements = new ArrayList<>();

    public int getPosition(RenderableElement element){
        for(int i =0;i<elements.size();i++){
            if(elements.get(i).getTransform().getLayer() > element.getTransform().getLayer()) return i;
        }
        return elements.size();
    }

    public void addElement(RenderableElement element){
        elements.remove(element);
        elements.add(getPosition(element),element);
    }
    public void removeElement(RenderableElement element){
        elements.remove(element);
    }

    public void render(GuiGraphicsExtractor graphics,int mouseX,int mouseY,float delta){
        for(RenderableElement element: elements){
            if(!element.isActive() || !element.isVisible())continue;
            graphics.pose().pushMatrix();
            graphics.pose().mul(element.getTransform().getGlobalTransformMatrix());
            element.render(graphics,mouseX,mouseY,delta);

            graphics.pose().popMatrix();

        }
    }

    public RenderableElement getElementBoundedBy(int x,int y){
        for(RenderableElement element: elements){
            if(element.isActive() && element.isVisible() && element.isPointBounded(x,y)) return element;
        }
        return null;
    }
}
