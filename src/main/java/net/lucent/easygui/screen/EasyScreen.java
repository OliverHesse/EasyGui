package net.lucent.easygui.screen;

import net.lucent.easygui.gui.UIFrame;
import net.lucent.easygui.gui.events.EasyEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class EasyScreen extends Screen implements IEasyScreen{
    private UIFrame frame;


    public EasyScreen(Component title,UIFrame frame){
        super(title);
        this.frame = frame;
        getUIFrame().onWindowResize(Minecraft.getInstance());
    }
    public EasyScreen(Component title) {
        super(title);
        frame = new UIFrame();
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        getUIFrame().run(graphics,mouseX,mouseY,a);
        super.extractRenderState(graphics,mouseX,mouseY,a);

    }


    @Override
    protected void init() {
        getUIFrame().onWindowResize(Minecraft.getInstance());
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        getUIFrame().onWindowResize(minecraft);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        boolean result = getUIFrame().mouseClicked(event,doubleClick);
        boolean result2 =  super.mouseClicked(event,doubleClick);


        return result2 || result;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean result = getUIFrame().mouseReleased(event);
        return  super.mouseReleased(event) || result;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        boolean result = getUIFrame().mouseDragged(event,dx,dy);
        return super.mouseDragged(event, dx, dy) || result;
    }



    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
        getUIFrame().mouseMoved(mouseX,mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        boolean result = getUIFrame().mouseScrolled(mouseX,mouseY,scrollX,scrollY);
        return super.mouseScrolled(mouseX,mouseY,scrollX,scrollY) || result;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean result = getUIFrame().keyPressed(event);
        return super.keyPressed(event) || result;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        boolean result = getUIFrame().keyReleased(event);
        return super.keyReleased(event) || result;
    }


    @Override
    public boolean isPauseScreen() {
        return getUIFrame().shouldPauseGame();
    }

    @Override
    public UIFrame getUIFrame() {
        return frame;
    }

    @Override
    public void setUIFrame(UIFrame frame) {
        this.frame = frame;
    }
}
