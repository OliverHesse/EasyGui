package net.lucent.easygui.gui.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.lucent.easygui.EasyGui;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.lucent.easygui.gui.events.type.EasyMouseEvent;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.overlay.EasyOverlayHandler;
import net.lucent.easygui.screen.IEasyScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Sends key events and global mouse button and scroll events to overlays, and ticks the held keys of overlays and of the open screen.
 * Also releases keys and mouse buttons if the real release can't get to a frame, e.g. because its screen was closed.
 * Screens get their other events from minecraft.
 * Overlays only observe the mouse: nothing is canceled and the events have no position, anything clickable should be a screen
 */
@EventBusSubscriber(modid = EasyGui.MOD_ID,value = Dist.CLIENT)
public class InputHandler {

    //the frame of the screen that was open last tick
    private static UIFrame screenFrame;

    //out of bounds, so nothing is hovered. Used for mouse events that are not at any position
    public static final int NO_POSITION = Integer.MAX_VALUE;

    //the mouse buttons overlays got a down event for, but no up event yet
    private static final Map<Integer,MouseButtonInfo> pressedButtons = new HashMap<>();

    private static boolean canOverlaysUseInput(){
        return Minecraft.getInstance().screen == null && !Minecraft.getInstance().options.hideGui;
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event){
        if(event.getAction() == InputConstants.PRESS){
            if(!canOverlaysUseInput()) return;
            for(UIFrame frame : EasyOverlayHandler.getFrames()) frame.keyPressed(event.getKeyEvent());
        }else if(event.getAction() == InputConstants.RELEASE){
            for(UIFrame frame : EasyOverlayHandler.getFrames()){
                //not held if it was pressed in a screen, or already released because one was opened
                if(frame.isKeyHeld(event.getKeyEvent())) frame.keyReleased(event.getKeyEvent());
            }
        }
        //repeats are ignored, the held events replace them
    }

    public static boolean isPhysicallyDown(MouseButtonInfo button){
        if(isPhysicallyDown(button.button())) return true;
        //on mac, control and left click is turned into a right click
        return InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK
                && button.button() == InputConstants.MOUSE_BUTTON_RIGHT && isPhysicallyDown(InputConstants.MOUSE_BUTTON_LEFT);
    }
    private static boolean isPhysicallyDown(int button){
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(),button) == GLFW.GLFW_PRESS;
    }

    private static void runForOverlays(Supplier<EasyEvent> event){
        for(UIFrame frame : EasyOverlayHandler.getFrames()) EventHandler.runForAllChildren(event.get(),frame);
    }

    private static void releaseButton(MouseButtonInfo button){
        pressedButtons.remove(button.button());
        runForOverlays(()->EasyMouseEvent.MouseUpEvent(null,new MouseButtonEvent(NO_POSITION,NO_POSITION,button),true));
    }
    private static void pressButton(MouseButtonInfo button){
        if(!canOverlaysUseInput()) return;
        pressedButtons.put(button.button(),button);
        runForOverlays(()->EasyMouseEvent.MouseDownEvent(null,new MouseButtonEvent(NO_POSITION,NO_POSITION,button),false,true));
    }

    //Pre, because after a click that closed a screen it would look like there never was one
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMouseButton(InputEvent.MouseButton.Pre event){
        if(event.getAction() == InputConstants.PRESS) pressButton(event.getMouseButtonInfo());
        else if(pressedButtons.containsKey(event.getMouseButtonInfo().button())) releaseButton(event.getMouseButtonInfo());
    }

    //only called while no screen is open
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event){
        if(!canOverlaysUseInput()) return;
        runForOverlays(()->EasyMouseEvent.MouseScrollEvent(null,NO_POSITION,NO_POSITION,event.getScrollDeltaX(),event.getScrollDeltaY(),true));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event){
        for(MouseButtonInfo button : List.copyOf(pressedButtons.values())){
            //also checks the button itself, since another mod could have canceled the release
            if(!isPhysicallyDown(button) || !canOverlaysUseInput()) releaseButton(button);
        }

        for(UIFrame frame : EasyOverlayHandler.getFrames()){
            //checked for every frame, since a listener could open a screen
            if(canOverlaysUseInput()) frame.tickHeldKeys();
            else frame.releaseHeldKeys();
        }

        UIFrame current = Minecraft.getInstance().screen instanceof IEasyScreen screen ? screen.getUIFrame() : null;
        if(current != screenFrame){
            UIFrame previous = screenFrame;
            screenFrame = current;
            if(previous != null){
                previous.releaseHeldKeys();
                previous.releaseMouseButtons();
            }
        }
        if(current != null){
            current.tickHeldKeys();
            current.releaseLostMouseButtons();
        }
    }
}
