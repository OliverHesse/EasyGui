package net.lucent.easygui.gui.events.type;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventPhase;
import net.minecraft.client.input.MouseButtonEvent;
import org.joml.Vector2i;

public class EasyMouseEvent extends EasyEvent {
    private final MouseButtonEvent buttonEvent;
    private final double x,y;
    private final double dragY,dragX;
    private final double scrollY,scrollX;
    private final boolean doubleClicked;
    public EasyMouseEvent(RenderableElement target, String event, MouseButtonEvent buttonEvent, double x, double y, double dragY, double dragX, double scrollY, double scrollX, boolean doubleClicked){
        super(target,event);
        this.buttonEvent = buttonEvent;
        this.x = x;
        this.y = y;
        this.dragY = dragY;
        this.dragX = dragX;
        this.scrollY = scrollY;
        this.scrollX = scrollX;
        this.doubleClicked = doubleClicked;
    }


    public static EasyMouseEvent MouseDownEvent(RenderableElement target,MouseButtonEvent event,boolean doubleClicked){
        return MouseDownEvent(target,event,doubleClicked,false);
    }
    public static EasyMouseEvent MouseDownEvent(RenderableElement target,MouseButtonEvent event,boolean doubleClicked,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_MOUSE_DOWN_EVENT : EasyEvents.MOUSE_DOWN_EVENT;
        return new EasyMouseEvent(target,eventName,event,event.x(),event.y(),0,0,0,0,doubleClicked);
    }

    public static EasyMouseEvent MouseUpEvent(RenderableElement target,MouseButtonEvent event){
        return MouseUpEvent(target,event,false);
    }
    public static EasyMouseEvent MouseUpEvent(RenderableElement target,MouseButtonEvent event,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_MOUSE_UP_EVENT : EasyEvents.MOUSE_UP_EVENT;
        return new EasyMouseEvent(target,eventName,event,event.x(),event.y(),0,0,0,0,false);
    }

    public static EasyMouseEvent MouseMoveEvent(RenderableElement target,double mouseX,double mouseY){
        return MouseMoveEvent(target,mouseX,mouseY,false);
    }
    public static EasyMouseEvent MouseMoveEvent(RenderableElement target,double mouseX,double mouseY,boolean global){
        String event = global ? EasyEvents.GLOBAL_MOUSE_MOVE_EVENT : EasyEvents.MOUSE_MOVE_EVENT;
        return new EasyMouseEvent(target,event,null,mouseX,mouseY,0,0,0,0,false);
    }

    public static EasyMouseEvent MouseDragEvent(RenderableElement target,MouseButtonEvent event,double dragX,double dragY){
        return MouseDragEvent(target,event,dragX,dragY,false);
    }
    public static EasyMouseEvent MouseDragEvent(RenderableElement target,MouseButtonEvent event,double dragX,double dragY,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_MOUSE_DRAG_EVENT : EasyEvents.MOUSE_DRAG_EVENT;
        return new EasyMouseEvent(target,eventName,event,event.x(),event.y(),dragY,dragX,0,0,false);
    }

    public static EasyMouseEvent MouseScrollEvent(RenderableElement target,double mouseX,double mouseY,double deltaX,double deltaY){
        return MouseScrollEvent(target,mouseX,mouseY,deltaX,deltaY,false);
    }
    public static EasyMouseEvent MouseScrollEvent(RenderableElement target,double mouseX,double mouseY,double deltaX,double deltaY,boolean global){
        String event = global ? EasyEvents.GLOBAL_MOUSE_SCROLL_EVENT : EasyEvents.MOUSE_SCROLL_EVENT;
        return new EasyMouseEvent(target,event,null,mouseX,mouseY,0,0,deltaY,deltaX,false);
    }

    public MouseButtonEvent getMouseEvent(){return buttonEvent;}
    public boolean wasDoubleClicked(){return doubleClicked;}
    public Vector2i getMousePosition(){return new Vector2i((int) this.x, (int) this.y);}
    public double getMouseX(){return this.x;}
    public double getMouseY(){return this.y;}
    public double getScrollX(){return this.scrollX;}
    public double getScrollY(){return this.scrollY;}
    public double getDragX(){return this.dragX;}
    public double getDragY(){return this.dragY;}
}
