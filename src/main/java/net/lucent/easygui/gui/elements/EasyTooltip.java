package net.lucent.easygui.gui.elements;

import net.lucent.easygui.EasyGui;
import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.UIFrame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.util.List;

public class EasyTooltip extends RenderableElement {

    public Component component = Component.empty();

    public EasyTooltip(UIFrame frame) {
        super(frame);
        //setActive(false);
        getTransform().setUseScale(true);
    }

    @Override
    public void setActive(boolean active) {
        super.setActive(active);
        if(!active){

            component = Component.empty();
        }
    }

    @Override
    public void renderTick(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderTick(guiGraphics, mouseX, mouseY, partialTick);
    }


    public void appendText(Component component){
        Component.empty().append(this.component).append(component);
    }
    public void setScale(float scale){
        getTransform().setScale(scale);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.tooltip(
                Minecraft.getInstance().font,
                List.<ClientTooltipComponent>of(
                        new ClientTooltipComponent() {

                            @Override
                            public int getHeight(Font font) {
                                return font.lineHeight * font.split(component, getWidth(font)).size();
                            }

                            @Override
                            public int getWidth(Font font) {
                                return font.width(component);
                            }

                            @Override
                            public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
                                graphics.text(font, component, x, y, -1, false);
                            }
                        }
                ),
                0, 0, new ClientTooltipPositioner() {
                    @Override
                    public Vector2ic positionTooltip(int i, int i1, int i2, int i3, int i4, int i5) {
                        return new Vector2i();
                    }
                },
                Identifier.fromNamespaceAndPath(EasyGui.MOD_ID,"easy_tooltip/"+(getId()==null ?"":getId()))
        );
    }
}
