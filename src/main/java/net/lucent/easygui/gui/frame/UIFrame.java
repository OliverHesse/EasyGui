package net.lucent.easygui.gui.frame;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.elements.EasyTooltip;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.type.EasyKeyEvent;
import net.lucent.easygui.gui.events.type.EasyMouseEvent;
import net.minecraft.client.Minecraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UIFrame {
    private boolean pauseGame;

    private RenderableElement root;
    private EasyTooltip tooltip;

    private final RenderOrderManager renderOrderManager = new RenderOrderManager();

    private Matrix3x2f baseTransform;
    private boolean useMinecraftScale = true;

    private final HashMap<String,RenderableElement> idMap = new HashMap<>();
    private final HashMap<String, List<RenderableElement>> classMap = new HashMap<>();

    private RenderableElement highestPriorityHoveredElement;
    private RenderableElement focusedElement;

    private boolean shouldRenderLabels;

    private String carriedItemSlot;

    public UIFrame(){
        updateBaseTransform();
        updateDimensions(Minecraft.getInstance());
    }

    public double getMinecraftScale(){
        return Minecraft.getInstance().getWindow().getGuiScale();
    }

    public void updateBaseTransform(){
        baseTransform = new Matrix3x2f();
        if(!isUsingMinecraftScale()) baseTransform.scale((float) (1/getMinecraftScale()));

    }

    public void updateDimensions(Minecraft minecraft){
        EventHandler.runForAllChildren(new EasyEvent(null,EasyEvents.FRAME_DIMENSIONS_CHANGE_EVENT),this);

    }


    public void onWindowResize(Minecraft minecraft){
        updateBaseTransform();
        updateDimensions(minecraft);
    }

    //======================= SETTERS =======================

    public void setUseMinecraftScale(boolean useMinecraftScale) {
        this.useMinecraftScale = useMinecraftScale;
        updateBaseTransform();
        updateDimensions(Minecraft.getInstance());
        //TODO trigger layout change
    }

    public void setId(String id,RenderableElement element){
        if(idMap.containsKey(id)) idMap.get(id).setId(null);
        idMap.remove(element.getId());
        idMap.put(id,element);
    }
    public void addClass(String classId, RenderableElement element){
        if(!classMap.containsKey(classId)) classMap.put(classId,new ArrayList<>());
        classMap.get(classId).add(element);
    }
    public void removeClass(String classId,RenderableElement element){
        if(!classMap.containsKey(classId)) return;
        classMap.get(classId).remove(element);
    }
    //TODO add focus enter and focus leave events
    public void trySetFocus(RenderableElement element,boolean focus){
        if(element == focusedElement && !focus){
            element = null;
            return;
        }
        if(element == focusedElement || !focus) return;

        focusedElement = element;
    }
    public RenderableElement getFocusedElement(){
        return focusedElement;
    }
    public void setCarriedItemSlot(int index){
        this.carriedItemSlot = "slot_index_"+index;
    }
    public void setCarriedItemSlot(String id){
        this.carriedItemSlot = id;
    }
    public void setRoot(RenderableElement element) {
        if(root != null){
            removeElementFromIdAndClasses(getRoot());
        }
        root = element;
    }
    public void setPauseGame(boolean pause){this.pauseGame = pause;}
    public void setTooltip(EasyTooltip tooltip){this.tooltip = tooltip;}
    public void createTooltipAtPosWithScale(int x,int y,float scale){
        tooltip.getTransform().setScale(scale);
        tooltip.getTransform().setX(x);
        tooltip.getTransform().setY(y);
    }
    public void setShouldRenderLabels(boolean state){shouldRenderLabels = state;}
    //======================= GETTERS =======================

    public RenderableElement getRoot(){return root;}
    public EasyTooltip getTooltip(){return tooltip;}
    public boolean isUsingMinecraftScale(){return this.useMinecraftScale;}
    public boolean shouldPauseGame(){return this.pauseGame;}
    public boolean shouldRenderLabels(){return shouldRenderLabels;}
    public int getHeight(){
        return isUsingMinecraftScale() ? Minecraft.getInstance().getWindow().getGuiScaledHeight() : Minecraft.getInstance().getWindow().getHeight();

    }
    public int getWidth(){
        return isUsingMinecraftScale() ? Minecraft.getInstance().getWindow().getGuiScaledWidth() : Minecraft.getInstance().getWindow().getWidth();
    }

    /*
        because i am not calculating the elements transform using the actual guiGraphics pose
        this is needed so it actually includes the scale in the pose
     */
    public Matrix3x2f getBaseTransform() {

        return baseTransform;
    }
    public RenderableElement getSlotLinkedRenderable(int index){
        return getElementById("slot_index_"+index);
    }
    public RenderableElement getElementById(String id){
        return idMap.get(id);
    }
    public String getCarriedItemSlot(){
        return carriedItemSlot;
    }

    //========================= RUNTIME ==========================
    private final List<RenderableElement> toRun = new ArrayList<>();
    public void run(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick){
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().mul(getBaseTransform());

        highestPriorityHoveredElement = renderOrderManager.getElementBoundedBy(mouseX,mouseY);


        if(root != null) {
            toRun.clear();
            toRun.add(root);
            while(!toRun.isEmpty()){
                RenderableElement currentElement = toRun.removeFirst();
                toRun.addAll(currentElement.getRenderableChildren());
                currentElement.tick(mouseX,mouseY,partialTick);
            }
        }
        renderOrderManager.render(guiGraphics,mouseX,mouseY,partialTick);


        guiGraphics.pose().popMatrix();
        //TODO run tooltip
        if(tooltip == null) return;
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(0,0);
        tooltip.getTransform().setX(mouseX);
        tooltip.getTransform().setY(mouseY);
        if(tooltip.isActive()) tooltip.tick(mouseX,mouseY,partialTick);
        if(tooltip.isActive() && tooltip.isVisible())tooltip.render(guiGraphics,mouseX,mouseY,partialTick);
        guiGraphics.pose().popMatrix();
        tooltip = null;
    }

    /**
     * an access point for allowing elements to control label rendering behaviour
     * @param guiGraphics
     * @param mouseX
     * @param mouseY
     * @return true = allow default behaviour, false = cancel default behaviour
     */
    public boolean renderLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY){
        return true;
    }

    //todo
    public boolean renderItemTooltip(GuiGraphicsExtractor guiGraphics, AbstractContainerScreen<?> screen, int x, int y){
        if (screen.getMenu().getCarried().isEmpty() && screen.hoveredSlot != null && screen.hoveredSlot.hasItem()) {

            guiGraphics.pose().pushMatrix();
            if(hasRenderableLinkedToSlot(screen.hoveredSlot.index)){
                RenderableElement element = getSlotLinkedRenderable(screen.hoveredSlot.index);
                guiGraphics.pose().mul(element.getTransform().getTransformMatrix());

                if(!element.isVisible() || !element.isActive()){
                    guiGraphics.pose().popMatrix();
                    return true;
                }
            }

            ItemStack itemstack = screen.hoveredSlot.getItem();
            guiGraphics.setTooltipForNextFrame(screen.getFont(), screen.getTooltipFromContainerItem(itemstack), itemstack.getTooltipImage(), itemstack, x, y, (Identifier)itemstack.get(DataComponents.TOOLTIP_STYLE));
            guiGraphics.pose().popMatrix();
            return true;


        }
        return false;
    }
    public boolean renderItemSlot(GuiGraphicsExtractor guiGraphics,Slot slot){
        if(hasRenderableLinkedToSlot(slot.index)){
            guiGraphics.pose().pushMatrix();
            RenderableElement element = getSlotLinkedRenderable(slot.index);
            guiGraphics.pose().mul(element.getTransform().getGlobalTransformMatrix());

            return element.isVisible() && element.isActive();
        }
        return false;

    }
    public boolean renderHoveredItemSlot(GuiGraphicsExtractor guiGraphics,AbstractContainerScreen<?> screen){
        if(screen.hoveredSlot != null && screen.hoveredSlot.hasItem()){
            if(hasRenderableLinkedToSlot(screen.hoveredSlot.index)){
                guiGraphics.pose().pushMatrix();
                RenderableElement element = getSlotLinkedRenderable(screen.hoveredSlot.index);
                guiGraphics.pose().mul(element.getTransform().getGlobalTransformMatrix());

                return element.isVisible() && element.isActive();
            }
        }
        return false;
    }
    public boolean renderFloatingItem(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y, String text){
        if(carriedItemSlot != null) {
            guiGraphics.pose().pushMatrix();
            RenderableElement renderable = getElementById(carriedItemSlot);
            guiGraphics.pose().mul(renderable.getTransform().getTransformMatrix());

            return true;
        }
        return false;
    }
    public Boolean isHoveringSlot(Slot slot, double mouseX, double mouseY) {
        if(hasRenderableLinkedToSlot(slot.index)){
            return getSlotLinkedRenderable(slot.index).isPointBounded((int) mouseX, (int) mouseY);
        }
        return null;
    }

    public void removeElementFromIdAndClasses(RenderableElement element){
        idMap.remove(element.getId());
        element.clearClasses();
    }
    //uses the slot index rather than the slot directly
    public boolean hasRenderableLinkedToSlot(int index){
        return idMap.containsKey("slot_index_"+index);
    }

    //===================================== EVENT HANDLER================================
    public boolean mouseClicked(MouseButtonEvent event,boolean doubleClicked) {


        EasyEvent globalEvent = EasyMouseEvent.MouseDownEvent(highestPriorityHoveredElement,event,doubleClicked,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseDownEvent(highestPriorityHoveredElement,event,doubleClicked);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }
    public boolean mouseReleased(MouseButtonEvent event) {
        EasyEvent globalEvent = EasyMouseEvent.MouseUpEvent(highestPriorityHoveredElement,event,true);
        EventHandler.runForAllChildren(globalEvent,this);
        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseUpEvent(highestPriorityHoveredElement,event);
        EventHandler.runEvent(targetedEvent);

        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }
    public void mouseMoved(double mouseX, double mouseY){
        EasyEvent globalEvent = EasyMouseEvent.MouseMoveEvent(highestPriorityHoveredElement,mouseX,mouseY,true);
        EventHandler.runForAllChildren(globalEvent,this);
        if(highestPriorityHoveredElement == null) return;

        EasyEvent targetedEvent = EasyMouseEvent.MouseMoveEvent(highestPriorityHoveredElement,mouseX,mouseY);
        EventHandler.runEvent(targetedEvent);



    }

    public boolean mouseDragged(MouseButtonEvent event,double dragX, double dragY) {
        EasyEvent globalEvent = EasyMouseEvent.MouseDragEvent(highestPriorityHoveredElement,event,dragX,dragY,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseDragEvent(highestPriorityHoveredElement,event,dragX,dragY);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }


    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        EasyEvent globalEvent = EasyMouseEvent.MouseScrollEvent(highestPriorityHoveredElement,mouseX,mouseY,scrollX,scrollY,true);
        EventHandler.runForAllChildren(globalEvent,this);
        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseScrollEvent(highestPriorityHoveredElement,mouseX,mouseY,scrollX,scrollY);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }

    public boolean keyPressed(KeyEvent event) {
        EasyEvent globalEvent = EasyKeyEvent.KeyDownEvent(highestPriorityHoveredElement,event,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(focusedElement == null) return false;
        EasyEvent targetedEvent = EasyKeyEvent.KeyDownEvent(highestPriorityHoveredElement,event);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }


    public boolean keyReleased(KeyEvent event) {
        EasyEvent globalEvent = EasyKeyEvent.KeyUpEvent(highestPriorityHoveredElement,event,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(focusedElement == null) return false;
        EasyEvent targetedEvent = EasyKeyEvent.KeyUpEvent(highestPriorityHoveredElement,event);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }


}
