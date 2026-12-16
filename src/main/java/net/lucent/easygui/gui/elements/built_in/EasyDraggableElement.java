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
        addEventListener(EasyEvents.MOUSE_UP_EVENT,this::onMouseUp);
        addEventListener(EasyEvents.MOUSE_MOVE_EVENT,this::mouseMoveEvent);
        addEventListener(EasyEvents.MOUSE_DRAG_EVENT,this::mouseDragEvent);
        //the events above are not run once the mouse is somewhere else
        addEventListener(EasyEvents.GLOBAL_MOUSE_DOWN_EVENT,(easyEvent -> {
            if(isOwnEvent(easyEvent)) return;
            stopDrag(easyEvent);
            setLayer(0);
        }));
        addEventListener(EasyEvents.GLOBAL_MOUSE_UP_EVENT,(easyEvent -> {
            if(!isOwnEvent(easyEvent)) stopDrag(easyEvent);
        }));
        addEventListener(EasyEvents.GLOBAL_MOUSE_MOVE_EVENT,(easyEvent -> {
            //the mouse can be ahead of the element during a fast drag
            if(isOwnEvent(easyEvent) || isPressed()) return;
            if(isHovered()) setHovered(false);
            setLayer(0);
        }));

    }

    //also true for events on a child, unless something in between handles clicks itself (e.g. a button inside this element)
    private boolean isOwnEvent(EasyEvent event){
        return EventHelper.getClosestListener(event.getTarget(),EasyEvents.MOUSE_DOWN_EVENT) == this;
    }

    //the mouse was pressed or released somewhere else
    private void stopDrag(EasyEvent event){
        if(!isPressed() || !(event instanceof EasyMouseEvent easyMouseEvent)) return;
        if(easyMouseEvent.getMouseEvent().button() != InputConstants.MOUSE_BUTTON_LEFT) return;
        setPressed(false);
        setHovered(false);
        setLayer(0);
    }

    public void mouseDragEvent(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent)) return; //make sure the right event was called (should always be this but double check)

        if(isPressed()){

            //keep the point that was grabbed under the mouse
            Vector2i point = getTransform().localPoint(easyMouseEvent.getMousePosition());
            moveBy(point.x-clickedMouseX,point.y-clickedMouseY);
        }
    }



    public void mouseMoveEvent(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent)) return; //make sure the right event was called (should always be this but double check)
        setHovered(isOwnEvent(easyMouseEvent)); //the target of these events is the highest priority ordered element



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
    public void onMouseUp(EasyEvent event){
        if(!(event instanceof EasyMouseEvent easyMouseEvent)) return;//make sure the right event was called (should always be this but double check)
        if(!isOwnEvent(easyMouseEvent)) return;//make sure mouse was released over this element
        if(easyMouseEvent.getMouseEvent().button() != InputConstants.MOUSE_BUTTON_LEFT) return;// check the correct button was used
        if(isPressed()) setLayer(10);
        setPressed(false); //reset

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
