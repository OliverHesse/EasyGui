package net.lucent.easygui.gui.frame;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.layout.v2.CullRegion;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the order in which the elements of a frame should be rendered.
 * Elements are ordered by global layer. Within a layer children are above their parent,
 * and later siblings are above earlier ones.
 * The order is only rebuilt when it is needed after {@link #markDirty()} was called
 */
public class RenderOrderManager {
    //lowest element first
    private List<RenderableElement> elements = List.of();
    private boolean dirty = true;

    public void markDirty(){
        dirty = true;
    }

    private List<RenderableElement> getOrderedElements(RenderableElement root){
        if(dirty){
            dirty = false;
            List<RenderableElement> ordered = new ArrayList<>();
            if(root != null) collectElements(root,ordered);
            //the sort is stable, so elements on the same layer stay in tree order
            ordered.sort(Comparator.comparingInt(RenderableElement::getGlobalLayer));
            elements = ordered;
        }
        return elements;
    }

    private void collectElements(RenderableElement element,List<RenderableElement> result){
        result.add(element);
        for(RenderableElement child : element.getRenderableChildren()) collectElements(child,result);
    }

    public void render(RenderableElement root,GuiGraphicsExtractor graphics,int mouseX,int mouseY,float delta){
        for(RenderableElement element : getOrderedElements(root)){
            if(!element.isActiveInTree() || !element.isVisibleInTree()) continue;
            CullRegion region = element.getTransform().getCullRegion();
            if(region != null) region.enable(graphics);
            graphics.pose().pushMatrix();
            graphics.pose().mul(element.getTransform().getGlobalTransformMatrix());
            element.render(graphics,mouseX,mouseY,delta);

            graphics.pose().popMatrix();
            if(region != null) region.disable(graphics);
        }
    }

    /**
     * @return the topmost element at this point, or null
     */
    public RenderableElement getElementBoundedBy(RenderableElement root,int x,int y){
        for(RenderableElement element : getOrderedElements(root).reversed()){
            if(element.isPointBounded(x,y) && element.isActiveInTree() && element.isVisibleInTree()) return element;
        }
        return null;
    }
}
