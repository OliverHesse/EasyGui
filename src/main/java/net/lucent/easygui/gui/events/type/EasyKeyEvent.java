package net.lucent.easygui.gui.events.type;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.minecraft.client.input.KeyEvent;

public class EasyKeyEvent extends EasyEvent{

    private final KeyEvent event;
    private final int heldTicks;

    public static EasyKeyEvent KeyDownEvent(RenderableElement target,KeyEvent event){
        return KeyDownEvent(target,event,false);
    }
    public static EasyKeyEvent KeyDownEvent(RenderableElement target,KeyEvent event,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_KEY_DOWN_EVENT : EasyEvents.KEY_DOWN_EVENT;
        return new EasyKeyEvent(target,eventName,event);
    }

    public static EasyKeyEvent KeyUpEvent(RenderableElement target,KeyEvent event){
        return KeyUpEvent(target,event,false);
    }
    public static EasyKeyEvent KeyUpEvent(RenderableElement target,KeyEvent event,boolean global){
        return KeyUpEvent(target,event,0,global);
    }
    public static EasyKeyEvent KeyUpEvent(RenderableElement target,KeyEvent event,int heldTicks,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_KEY_UP_EVENT : EasyEvents.KEY_UP_EVENT;
        return new EasyKeyEvent(target,eventName,event,heldTicks);
    }

    public static EasyKeyEvent KeyHeldEvent(RenderableElement target,KeyEvent event,int heldTicks){
        return KeyHeldEvent(target,event,heldTicks,false);
    }
    public static EasyKeyEvent KeyHeldEvent(RenderableElement target,KeyEvent event,int heldTicks,boolean global){
        String eventName = global ? EasyEvents.GLOBAL_KEY_HELD_EVENT : EasyEvents.KEY_HELD_EVENT;
        return new EasyKeyEvent(target,eventName,event,heldTicks);
    }

    public EasyKeyEvent(RenderableElement target, String eventName, KeyEvent event) {
        this(target,eventName,event,0);
    }
    public EasyKeyEvent(RenderableElement target, String eventName, KeyEvent event, int heldTicks) {
        super(target, eventName);
        this.event = event;
        this.heldTicks = heldTicks;
    }


    public KeyEvent getKeyEvent(){
        return event;
    }

    /**
     * @return how many client ticks the key has been held for. Always 0 for key down events
     */
    public int getHeldTicks(){
        return heldTicks;
    }
}
