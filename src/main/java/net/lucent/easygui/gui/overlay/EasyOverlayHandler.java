package net.lucent.easygui.gui.overlay;

import net.lucent.easygui.EasyGui;
import net.lucent.easygui.gui.frame.UIFrame;
import net.minecraft.resources.Identifier;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = EasyGui.MOD_ID,value = Dist.CLIENT)
public class EasyOverlayHandler {
    public record EasyOverlay(EasyOverlayType type, EasyOverlayPosition position, UIFrame frame){};

    private static final HashMap<Identifier,EasyOverlay> customOverlays = new HashMap<>();

    private static final HashMap<Identifier,EasyOverlayLayer> vanillaOverrides = new HashMap<>();

    public static void registerOverlay(Identifier key,EasyOverlayPosition position,UIFrame frame){
        customOverlays.put(key,new EasyOverlay(EasyOverlayType.GAME,position,frame));
    }
    public static void overrideVanillaOverlay(Identifier vanillaKey,UIFrame frame){
        vanillaOverrides.put(vanillaKey,new EasyOverlayLayer(frame,EasyOverlayType.GAME));
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
        //first, so overlays registered by other mods are included below
        ModLoader.postEvent(new RegisterEasyOverlaysEvent());

        for(Map.Entry<Identifier, EasyOverlay> overlay : customOverlays.entrySet()){
            overlay.getValue().position.register(event,overlay.getKey(),overlay.getValue());
        }

    }

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event){
        if(vanillaOverrides.containsKey(event.getName())){
            event.setCanceled(true);
            vanillaOverrides.get(event.getName()).render(event.getGuiGraphics(),event.getPartialTick());
        }
    }

    /**
     * @return a copy of the frames of all overlays, including the ones replacing vanilla layers
     */
    public static List<UIFrame> getFrames(){
        List<UIFrame> frames = new ArrayList<>();
        for(EasyOverlay overlay : customOverlays.values()) frames.add(overlay.frame());
        for(EasyOverlayLayer layer : vanillaOverrides.values()) frames.add(layer.getUIFrame());
        return frames;
    }

    public static UIFrame getFrame(Identifier layer){
        if(vanillaOverrides.containsKey(layer)) return vanillaOverrides.get(layer).getUIFrame();
        if(customOverlays.containsKey(layer)) return customOverlays.get(layer).frame;
        return null;
    }

}
