package net.lucent.easygui.gui.elements.built_in;

import com.mojang.blaze3d.platform.InputConstants;
import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHelper;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.lucent.easygui.gui.events.type.EasyMouseEvent;
import org.joml.Vector2i;

public class EasyDraggableElement extends RenderableElement {
    private boolean pressed = false;
    private boolean hovered = false;
    private int clickedMouseX;
    private int clickedMouseY;
    public EasyDraggableElement(UIFrame frame, int x, int y) {
        super(frame, x, y);
        addEventListener(EasyEvents.MOUSE_DOWN_EVENT,this::onMouseDown);
        //only the press has to be on this element. After that the mouse can be anywhere, e.g. ahead of it or where it is culled
        addEventListener(EasyEvents.GLOBAL_MOUSE_DOWN_EVENT,this::onGlobalMouseDown);
        addEventListener(EasyEvents.GLOBAL_MOUSE_MOVE_EVENT,this::onGlobalMouseMove);
        addEventListener(EasyEvents.GLOBAL_MOUSE_UP_EVENT,this::onGlobalMouseUp);
    }

    //also true for events on a child, unless something in between handles clicks itself (e.g. a button inside this element)
    private boolean isOwnEvent(EasyEvent event){
        return EventHelper.getClosestListener(event.getTarget(),EasyEvents.MOUSE_DOWN_EVENT) == this;
    }

    //being culled does not count, so it can be dragged out of view and back
    private boolean canBeDragged(){
        return isActiveInTree() && isMarkedVisibleInTree();
    }

    private void stopDrag(){
        setPressed(false);
        setHovered(false);
        setLayer(0);
    }

    public void onMouseDown(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent)) return;//make sure the right event was called (should always be this but double check)
        if(!isOwnEvent(easyMouseEvent)) return; //make sure this element was pressed
        if(easyMouseEvent.getMouseEvent().button() != InputConstants.MOUSE_BUTTON_LEFT) return; // check the correct button was used
        setPressed(true); //start pressing
        Vector2i point = getTransform().localPoint(easyMouseEvent.getMousePosition());
        clickedMouseX =  point.x;
        clickedMouseY =  point.y;
        if(isHovered()) setLayer(100);
    }

    private void onGlobalMouseDown(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent) || isOwnEvent(event)) return;
        if(!isPressed()) setLayer(0);
        else if(easyMouseEvent.getMouseEvent().button() == InputConstants.MOUSE_BUTTON_LEFT) stopDrag(); //never got the release
    }

    private void onGlobalMouseMove(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent)) return;
        if(isPressed() && !canBeDragged()) stopDrag();
        if(isPressed()){
            //keep the point that was grabbed under the mouse
            Vector2i point = getTransform().localPoint(easyMouseEvent.getMousePosition());
            moveBy(point.x-clickedMouseX,point.y-clickedMouseY);
            return;
        }
        boolean hovered = isOwnEvent(event); //the target of these events is the highest priority ordered element
        if(isHovered() != hovered) setHovered(hovered);
        if(!hovered) setLayer(0);
    }

    private void onGlobalMouseUp(EasyEvent event){
        if(!isPressed() || !(event instanceof EasyMouseEvent easyMouseEvent)) return;
        if(easyMouseEvent.getMouseEvent().button() != InputConstants.MOUSE_BUTTON_LEFT) return;// check the correct button was used
        if(isOwnEvent(event) && canBeDragged()){
            setPressed(false);
            setLayer(10);
        }else stopDrag();
    }

    @Override
    public void onRemoved(){
        super.onRemoved();
        stopDrag();
    }

    //==================== GETTERS AND SETTERS====================
    public boolean isPressed(){
        return pressed;
    }
    public void setPressed(boolean state){
        this.pressed = state;
    }
    public boolean isHovered(){return hovered;}
    public void setHovered(boolean state){
        this.hovered = state;
    }
}
