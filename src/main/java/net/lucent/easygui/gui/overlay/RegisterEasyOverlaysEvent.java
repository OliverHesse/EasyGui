package net.lucent.easygui.gui.overlay;

import net.lucent.easygui.gui.frame.UIFrame;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/**
 * Used to register overlays. Runs once while the game starts, right before EasyGui registers them as gui layers.
 * The window already exists, so frames and elements can be created here.
 * <p>
 * Runs on the mod event bus, only on the client
 */
public class RegisterEasyOverlaysEvent extends Event implements IModBusEvent {

    /**
     * @param key a unique id for the overlay
     * @param position where the overlay is drawn, compared to the other layers
     */
    public void registerOverlay(Identifier key,EasyOverlayPosition position,UIFrame frame){
        EasyOverlayHandler.registerOverlay(key,position,frame);
    }

    /**
     * Draws the frame instead of a vanilla layer
     * @param vanillaKey the layer to replace, see VanillaGuiLayers
     */
    public void overrideVanillaOverlay(Identifier vanillaKey,UIFrame frame){
        EasyOverlayHandler.overrideVanillaOverlay(vanillaKey,frame);
    }
}
