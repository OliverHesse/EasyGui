package net.lucent.easygui.screen;

import net.lucent.easygui.gui.frame.UIFrame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class EasyContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements IEasyScreen {

    UIFrame frame = new UIFrame();

    public EasyContainerScreen(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    public UIFrame getUIFrame() {
        return frame;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        if(getUIFrame().shouldRenderLabels() && getUIFrame().renderLabels(graphics,xm,ym)){
            super.extractLabels(graphics, xm, ym);
        }

    }


    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if(!getUIFrame().renderItemTooltip(graphics,this,mouseX,mouseY)) super.extractTooltip(graphics,mouseX,mouseY);

    }

    @Override
    protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
        if(getUIFrame().renderItemSlot(graphics,slot)){
            super.extractSlot(graphics, slot,mouseX,mouseY);

        }
        graphics.pose().popMatrix();
    }

    @Override
    public void extractSlotHighlightFront(GuiGraphicsExtractor graphics) {
        if(getUIFrame().renderHoveredItemSlot(graphics,this)){
            super.extractSlotHighlightFront(graphics);

        }
        graphics.pose().popMatrix();
        super.extractSlotHighlightFront(graphics);
    }

    @Override
    public void extractSlotHighlightBack(GuiGraphicsExtractor graphics) {
        if(getUIFrame().renderHoveredItemSlot(graphics,this)){
            super.extractSlotHighlightBack(graphics);

        }
        graphics.pose().popMatrix();
        super.extractSlotHighlightBack(graphics);
    }

    @Override
    public boolean isHovering(Slot slot, double mouseX, double mouseY) {
        Boolean result = getUIFrame().isHoveringSlot(slot,mouseX,mouseY);
        if(result == null) return super.isHovering(slot,mouseX,mouseY);
        return result;
    }

    @Override
    public void extractFloatingItem(GuiGraphicsExtractor graphics, ItemStack carried, int x, int y, @Nullable String itemCount) {
        if(getUIFrame().renderFloatingItem(graphics,carried,x,y,itemCount)){
            super.extractFloatingItem(graphics, carried, 0, 0, itemCount);
        }
        graphics.pose().popMatrix();
    }


    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        getUIFrame().run(graphics,mouseX,mouseY,a);
        super.extractRenderState(graphics,mouseX,mouseY,a);
        getUIFrame().renderItemTooltip(graphics,this,mouseX,mouseY);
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

        if(menu.getCarried() == ItemStack.EMPTY && getUIFrame().getCarriedItemSlot() != null ) getUIFrame().setCarriedItemSlot(null);
        else if(menu.getCarried() != ItemStack.EMPTY && hoveredSlot != null && getUIFrame().hasRenderableLinkedToSlot(hoveredSlot.index)){
            getUIFrame().setCarriedItemSlot(hoveredSlot.index);
        }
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
    public void setUIFrame(UIFrame frame) {
        this.frame = frame;
    }

    @Override
    public boolean isPauseScreen() {
        return getUIFrame().shouldPauseGame();
    }
}
