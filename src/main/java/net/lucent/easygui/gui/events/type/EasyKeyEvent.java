package net.lucent.easygui.gui.events.type;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.minecraft.client.input.KeyEvent;

public class EasyKeyEvent extends EasyEvent{

    private final KeyEvent event;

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
        String eventName = global ? EasyEvents.GLOBAL_KEY_UP_EVENT : EasyEvents.KEY_UP_EVENT;
        return new EasyKeyEvent(target,eventName,event);
    }

    public EasyKeyEvent(RenderableElement target, String eventName, KeyEvent event) {
        super(target, eventName);
        this.event = event;
    }


    public KeyEvent getKeyEvent(){
        return event;
    }
}
