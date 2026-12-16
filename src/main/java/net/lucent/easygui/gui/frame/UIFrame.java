package net.lucent.easygui.gui.frame;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.EventHelper;
import net.lucent.easygui.gui.events.InputHandler;
import net.lucent.easygui.gui.events.type.EasyKeyEvent;
import net.lucent.easygui.gui.events.type.EasyMouseEvent;
import net.lucent.easygui.gui.layout.CullRegion;
import net.minecraft.client.Minecraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Consumer;

public class UIFrame {
    private boolean pauseGame;

    private RenderableElement root;

    private record DeferredTooltip(Matrix3x2f pose, Consumer<GuiGraphicsExtractor> tooltip){}
    private DeferredTooltip deferredTooltip;

    private final RenderOrderManager renderOrderManager = new RenderOrderManager();

    private Matrix3x2f baseTransform;
    private boolean useMinecraftScale = true;

    private final HashMap<String,RenderableElement> idMap = new HashMap<>();
    private final HashMap<String, List<RenderableElement>> classMap = new HashMap<>();

    private RenderableElement highestPriorityHoveredElement;
    private RenderableElement focusedElement;

    private static class HeldKey{
        private final KeyEvent event;
        private int ticks;
        private HeldKey(KeyEvent event){this.event = event;}
    }
    private final LinkedHashMap<InputConstants.Key,HeldKey> heldKeys = new LinkedHashMap<>();

    //buttons that were pressed in this frame and not released yet
    private final LinkedHashMap<Integer,MouseButtonInfo> pressedButtons = new LinkedHashMap<>();

    //if the last mouse press or release was outside of the GUI
    private boolean clickedOutside;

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
        //rebuild everything first so listeners see the new layout
        if(root != null) root.rebuildTransforms();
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
        idMap.remove(element.getId(),element);
        if(id == null) return;
        //only one element can have an id, the newest one gets it
        RenderableElement oldElement = idMap.get(id);
        if(oldElement != null) oldElement.setId(null);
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
            focusedElement = null;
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
        if(element == root) return;
        if(root != null) onElementRemoved(root);
        root = element;
        markRenderOrderDirty();
        if(root == null) return;
        onElementAdded(root);
        root.rebuildTransforms();
    }
    public void setPauseGame(boolean pause){this.pauseGame = pause;}
    public void setShouldRenderLabels(boolean state){shouldRenderLabels = state;}
    //======================= GETTERS =======================

    public RenderableElement getRoot(){return root;}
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

    /**
     * @return the topmost visible and active element at this point, or null
     */
    public RenderableElement getElementAt(int x,int y){
        return renderOrderManager.getElementBoundedBy(root,x,y);
    }

    /**
     * Decides what counts as outside of the GUI, which is where a click drops the carried item.
     * By default that is everywhere without an element. Can be overridden
     */
    public boolean isOutside(double mouseX,double mouseY){
        RenderableElement element = getElementAt((int) mouseX,(int) mouseY);
        return element == null || fillsScreen(element);
    }
    /**
     * @return true if the last mouse press or release was outside of the GUI
     */
    public boolean hasClickedOutside(){return clickedOutside;}

    //e.g. a root or a backdrop as large as the screen, otherwise nothing would ever be outside
    private static boolean fillsScreen(RenderableElement element){
        Window window = Minecraft.getInstance().getWindow();
        CullRegion area = CullRegion.of(element.getTransform().getGlobalTransformMatrix(),element.getWidth(),element.getHeight());
        return area.getLeft() <= 0 && area.getTop() <= 0
                && area.getRight() >= window.getGuiScaledWidth() && area.getBottom() >= window.getGuiScaledHeight();
    }

    //========================= RUNTIME ==========================
    private final List<RenderableElement> toRun = new ArrayList<>();
    public void run(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick){
        highestPriorityHoveredElement = renderOrderManager.getElementBoundedBy(root,mouseX,mouseY);


        if(root != null) {
            toRun.clear();
            toRun.add(root);
            while(!toRun.isEmpty()){
                RenderableElement currentElement = toRun.removeFirst();

                currentElement.clearChildAdditionBuffer();
                currentElement.clearChildRemovalBuffer();
                toRun.addAll(currentElement.getRenderableChildren());

                if(currentElement.isActiveInTree()) currentElement.tick(mouseX,mouseY,partialTick);
            }
        }
        //the base transform is already part of every global transform, so it is not applied here
        renderOrderManager.render(root,guiGraphics,mouseX,mouseY,partialTick);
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

    /**
     * Draws a tooltip on top of everything else at the end of this frame. If called several times only the last one is drawn.
     * Unlike the version in GuiGraphicsExtractor this keeps the pose.
     * @param pose applied before the tooltip is drawn. It is copied, so it can be graphics.pose()
     * @param tooltip draws the tooltip, e.g. g -> g.tooltip(...). Do not use g.setTooltipForNextFrame here,
     *                minecraft would draw that one later without the pose
     */
    public void setTooltipForNextFrame(Matrix3x2fc pose, Consumer<GuiGraphicsExtractor> tooltip){
        deferredTooltip = new DeferredTooltip(new Matrix3x2f(pose),tooltip);
    }

    /**
     * must be called by whatever is showing this frame, after everything else is drawn
     */
    public void renderDeferredTooltip(GuiGraphicsExtractor guiGraphics){
        if(deferredTooltip == null) return;
        DeferredTooltip current = deferredTooltip;
        deferredTooltip = null;

        guiGraphics.nextStratum();
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().mul(current.pose());
        current.tooltip().accept(guiGraphics);
        guiGraphics.pose().popMatrix();
    }

    /**
     * shows the tooltip of the hovered item at its normal position, but with the same scale as the item
     * @return false = there is nothing to show a tooltip for
     */
    public boolean renderItemTooltip(GuiGraphicsExtractor guiGraphics, AbstractContainerScreen<?> screen, int x, int y){
        if(screen.hoveredSlot == null || !screen.hoveredSlot.hasItem()) return false;
        ItemStack itemstack = screen.hoveredSlot.getItem();
        if(!screen.getMenu().getCarried().isEmpty() && !showsTooltipWhileCarrying(itemstack)) return false;

        RenderableElement element = getSlotLinkedRenderable(screen.hoveredSlot.index);
        if(element != null && (!element.isVisibleInTree() || !element.isActiveInTree())) return true;

        //only the scale, the rest of the transform would move the tooltip away from the mouse
        Vector2f scale = element == null ? new Vector2f(1,1) : element.getTransform().getGlobalScale();
        //the screen size is scaled too, so long lines are wrapped based on the space there really is
        List<ClientTooltipComponent> lines = ClientHooks.gatherTooltipComponents(
                itemstack,screen.getTooltipFromContainerItem(itemstack),itemstack.getTooltipImage(),
                (int)(x/scale.x),(int)(guiGraphics.guiWidth()/scale.x),(int)(guiGraphics.guiHeight()/scale.y),screen.getFont());
        if(lines.isEmpty()) return true;

        //finds the normal position using the size on screen, then undoes the scale that is applied by the pose
        ClientTooltipPositioner positioner = (screenWidth,screenHeight,mouseX,mouseY,width,height)->{
            Vector2ic position = DefaultTooltipPositioner.INSTANCE.positionTooltip(screenWidth,screenHeight,mouseX,mouseY,
                    (int) Math.ceil(width*scale.x),(int) Math.ceil(height*scale.y));
            return new Vector2i(Math.round(position.x()/scale.x),Math.round(position.y()/scale.y));
        };
        setTooltipForNextFrame(
                new Matrix3x2f().scale(scale.x,scale.y),
                graphics -> graphics.tooltip(screen.getFont(),lines,x,y,positioner,itemstack.get(DataComponents.TOOLTIP_STYLE),itemstack)
        );
        return true;
    }
    //same check minecraft uses, e.g true for bundles
    private static boolean showsTooltipWhileCarrying(ItemStack stack){
        return stack.getTooltipImage().map(ClientTooltipComponent::create).map(ClientTooltipComponent::showTooltipWithItemInHand).orElse(false);
    }

    /*
        these 3 only push a pose if they return true, the caller must then pop it
     */
    public boolean renderItemSlot(GuiGraphicsExtractor guiGraphics,Slot slot){
        RenderableElement element = getSlotLinkedRenderable(slot.index);
        if(element == null || !element.isVisibleInTree() || !element.isActiveInTree()) return false;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().mul(element.getTransform().getGlobalTransformMatrix());
        return true;
    }
    public boolean renderHoveredItemSlot(GuiGraphicsExtractor guiGraphics,AbstractContainerScreen<?> screen){
        return screen.hoveredSlot != null && renderItemSlot(guiGraphics,screen.hoveredSlot);
    }
    public boolean renderFloatingItem(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y, String text){
        RenderableElement element = carriedItemSlot == null ? null : getElementById(carriedItemSlot);
        if(element == null) return false;

        //follows the mouse, but keeps the size and rotation of the slot it came from
        Matrix3x2f itemTransform = new Matrix3x2f(element.getTransform().getGlobalTransformMatrix()).setTranslation(0,0);
        //x and y only center a normal 16x16 item, so move it by how far the transform moved its center
        Vector2f center = itemTransform.transformPosition(new Vector2f(8,8));
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(x+8-center.x,y+8-center.y);
        guiGraphics.pose().mul(itemTransform);
        return true;
    }
    /**
     * Slots without a linked element are not drawn, so they can't be hovered or clicked either
     * @return null = use minecraft's own check, only for frames that override this
     */
    public Boolean isHoveringSlot(Slot slot, double mouseX, double mouseY) {
        RenderableElement element = getSlotLinkedRenderable(slot.index);
        return element != null && element.isActiveInTree() && element.isVisibleInTree() && element.isPointBounded((int) mouseX, (int) mouseY);
    }

    //======================= ELEMENT LIFECYCLE =======================

    public void markRenderOrderDirty(){
        renderOrderManager.markDirty();
    }

    /**
     * makes the element and everything in it available by id and class again, in case it was removed before
     */
    public void onElementAdded(RenderableElement addedElement){
        for(RenderableElement element : EventHelper.getAllElements(addedElement)){
            if(element.getId() != null) setId(element.getId(),element);
            for(String classId : element.getClasses()){
                if(!classMap.containsKey(classId) || !classMap.get(classId).contains(element)) addClass(classId,element);
            }
        }
    }

    /**
     * cleans up after the element and everything in it
     */
    public void onElementRemoved(RenderableElement removedElement){
        for(RenderableElement element : EventHelper.getAllElements(removedElement)){
            element.onRemoved();
            removeElementFromIdAndClasses(element);
            if(focusedElement == element) focusedElement = null;
            if(highestPriorityHoveredElement == element) highestPriorityHoveredElement = null;
        }
    }

    //the element itself keeps its id and classes, so it can be added again
    public void removeElementFromIdAndClasses(RenderableElement element){
        idMap.remove(element.getId(),element);
        for(String classId : element.getClasses()) removeClass(classId,element);
    }
    //uses the slot index rather than the slot directly
    public boolean hasRenderableLinkedToSlot(int index){
        return idMap.containsKey("slot_index_"+index);
    }

    //===================================== EVENT HANDLER================================
    public boolean mouseClicked(MouseButtonEvent event,boolean doubleClicked) {
        //checked before any listener runs, since one of them could hide what was clicked
        clickedOutside = isOutside(event.x(),event.y());
        //added before any listener runs, so it is still released if one of them closes this frame
        pressedButtons.put(event.button(),event.buttonInfo());

        EasyEvent globalEvent = EasyMouseEvent.MouseDownEvent(highestPriorityHoveredElement,event,doubleClicked,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseDownEvent(highestPriorityHoveredElement,event,doubleClicked);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }
    public boolean mouseReleased(MouseButtonEvent event) {
        clickedOutside = isOutside(event.x(),event.y()); //before any listener, see mouseClicked
        pressedButtons.remove(event.button());
        EasyEvent globalEvent = EasyMouseEvent.MouseUpEvent(highestPriorityHoveredElement,event,true);
        EventHandler.runForAllChildren(globalEvent,this);
        if(highestPriorityHoveredElement == null) return false;
        EasyEvent targetedEvent = EasyMouseEvent.MouseUpEvent(highestPriorityHoveredElement,event);
        EventHandler.runEvent(targetedEvent);

        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }
    public void mouseMoved(double mouseX, double mouseY){
        //highestPriorityHoveredElement is from the last frame, so it might not be under the mouse anymore.
        //it is not updated here because a drag event can follow, which should still go to the element being dragged
        RenderableElement target = renderOrderManager.getElementBoundedBy(root,(int) mouseX,(int) mouseY);

        EasyEvent globalEvent = EasyMouseEvent.MouseMoveEvent(target,mouseX,mouseY,true);
        EventHandler.runForAllChildren(globalEvent,this);
        if(target == null) return;

        EasyEvent targetedEvent = EasyMouseEvent.MouseMoveEvent(target,mouseX,mouseY);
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
        //added before any listener runs, so it is still released if one of them closes this frame
        //screens also call this for every repeat, that does not restart the hold
        heldKeys.putIfAbsent(InputConstants.getKey(event),new HeldKey(event));

        EasyEvent globalEvent = EasyKeyEvent.KeyDownEvent(focusedElement,event,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(focusedElement == null) return false;
        EasyEvent targetedEvent = EasyKeyEvent.KeyDownEvent(focusedElement,event);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }


    public boolean keyReleased(KeyEvent event) {
        //null if the key was already down before this frame was shown
        HeldKey heldKey = heldKeys.remove(InputConstants.getKey(event));
        int heldTicks = heldKey == null ? 0 : heldKey.ticks;

        EasyEvent globalEvent = EasyKeyEvent.KeyUpEvent(focusedElement,event,heldTicks,true);
        EventHandler.runForAllChildren(globalEvent,this);

        if(focusedElement == null) return false;
        EasyEvent targetedEvent = EasyKeyEvent.KeyUpEvent(focusedElement,event,heldTicks,false);
        EventHandler.runEvent(targetedEvent);
        return targetedEvent.didRunListener() || globalEvent.didRunListener();
    }

    public boolean isKeyHeld(KeyEvent event){
        return heldKeys.containsKey(InputConstants.getKey(event));
    }

    /**
     * Runs the key held events. Called once per client tick by InputHandler while this frame can get key events
     */
    public void tickHeldKeys(){
        for(HeldKey heldKey : List.copyOf(heldKeys.values())){
            //a listener of an earlier key could have released this one
            if(!heldKeys.containsValue(heldKey)) continue;
            //the release never got here, e.g. another mod canceled it
            if(!isPhysicallyDown(heldKey.event)){
                keyReleased(heldKey.event);
                continue;
            }
            heldKey.ticks++;
            EventHandler.runForAllChildren(EasyKeyEvent.KeyHeldEvent(focusedElement,heldKey.event,heldKey.ticks,true),this);
            if(focusedElement != null) EventHandler.runEvent(EasyKeyEvent.KeyHeldEvent(focusedElement,heldKey.event,heldKey.ticks));
        }
    }

    /**
     * Releases all held keys. Called by InputHandler when this frame stops getting key events
     */
    public void releaseHeldKeys(){
        for(HeldKey heldKey : List.copyOf(heldKeys.values())){
            if(heldKeys.containsValue(heldKey)) keyReleased(heldKey.event);
        }
    }

    /**
     * Releases the mouse buttons that are not down anymore, but whose release never got here.
     * Called once per client tick by InputHandler while this frame is open
     */
    public void releaseLostMouseButtons(){
        for(MouseButtonInfo button : List.copyOf(pressedButtons.values())){
            if(!InputHandler.isPhysicallyDown(button)) releaseMouseButton(button);
        }
    }

    /**
     * Releases all pressed mouse buttons. Called by InputHandler when this frame stops getting mouse events
     */
    public void releaseMouseButtons(){
        for(MouseButtonInfo button : List.copyOf(pressedButtons.values())) releaseMouseButton(button);
    }

    //only runs the global event without a target, so this never counts as a click
    private void releaseMouseButton(MouseButtonInfo button){
        if(!pressedButtons.remove(button.button(),button)) return; //a listener already released it
        MouseButtonEvent event = new MouseButtonEvent(InputHandler.NO_POSITION,InputHandler.NO_POSITION,button);
        EventHandler.runForAllChildren(EasyMouseEvent.MouseUpEvent(null,event,true),this);
    }

    private static boolean isPhysicallyDown(KeyEvent event){
        //keys without a key code can not be checked, so those wait for their release event
        if(event.key() == InputConstants.UNKNOWN.getValue()) return true;
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(),event.key());
    }


}
