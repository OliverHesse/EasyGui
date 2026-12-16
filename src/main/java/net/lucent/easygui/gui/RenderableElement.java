package net.lucent.easygui.gui;

import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.EventPhase;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.layout.v2.CullRegion;
import net.lucent.easygui.gui.layout.v2.TransformChange;
import net.lucent.easygui.gui.layout.v2.Transformable;
import net.lucent.easygui.gui.listeners.IEasyEventListener;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class RenderableElement extends Transformable {

    private RenderableElement parent;
    private UIFrame uiFrame;

    private String id;
    private final List<String> classes = new ArrayList<>();

    private final HashMap<String, List<IEasyEventListener>> bubbleListeners = new HashMap<>();
    private final HashMap<String, List<IEasyEventListener>> captureListeners = new HashMap<>();


    private boolean active = true;
    private boolean visible  =true;


    private final List<RenderableElement> children = new ArrayList<>();
    private final List<RenderableElement> childAdditionBuffer = new ArrayList<>();
    private final List<RenderableElement> childRemovalBuffer = new ArrayList<>();

    private boolean canBeFocused;

    public RenderableElement(UIFrame frame){
        this.uiFrame = frame;
        rebuildTransforms();
    }
    public RenderableElement(UIFrame frame,int x, int y){
        this(frame);
        setPosition(x,y);
    }

    //================ SHAPE =================

    public boolean isPointBounded(GuiGraphicsExtractor guiGraphics,int x,int y){
        if(!guiGraphics.containsPointInScissor((int) x, (int) y)) return false;
        return isPointBounded(x,y);
    }
    /**
     * @return true if the point is on a part of this element that is not culled
     */
    public boolean isPointBounded(int x,int y){
        CullRegion region = getTransform().getCullRegion();
        return isPointBoundedByShape(x,y) && (region == null || region.contains(x,y));
    }

    /**
     * Ignores culling. Override this one for elements that are not rectangular
     */
    public boolean isPointBoundedByShape(int x,int y){
        return getTransform().containsGlobalPoint(x,y);
    }


    //================= GETTERS =======================

    @Override
    public RenderableElement getParent() {
        return parent;
    }
    @Override
    public UIFrame getUiFrame(){
        return uiFrame;
    }
    public boolean isActive(){return this.active;}
    /** @return false if it was hidden, or if it is fully culled */
    public boolean isVisible(){return isMarkedVisible() && !isFullyCulled();}
    /** @return what was set by setVisible, even if the element is culled */
    public boolean isMarkedVisible(){return this.visible;}
    public boolean isFullyCulled(){return getTransform().isFullyCulled();}

    //an element is also hidden/inactive when any of its parents are
    public boolean isActiveInTree(){
        for(RenderableElement element = this;element != null;element = element.getParent()){
            if(!element.isActive()) return false;
        }
        return true;
    }
    //a culled parent does not hide its children, since they can be somewhere else
    public boolean isVisibleInTree(){
        return isVisible() && isMarkedVisibleInTree();
    }
    /** @return same as isVisibleInTree, but ignores culling */
    public boolean isMarkedVisibleInTree(){
        for(RenderableElement element = this;element != null;element = element.getParent()){
            if(!element.isMarkedVisible()) return false;
        }
        return true;
    }



    public String getId() {
        return id;
    }
    public List<String> getClasses(){
        return classes;
    }

    public boolean isFocusable(){
        return canBeFocused;
    }
    public boolean isFocused(){
        return isFocusable() && getUiFrame().getFocusedElement() == this;
    }

    //================= SETTERS =======================
    public void setParent(RenderableElement parent){
        this.parent = parent;
        rebuildTransforms();
    }
    public void setUiFrame(UIFrame frame){
        this.uiFrame=frame;
        rebuildTransforms();
    }
    public void setActive(boolean active){this.active = active;}
    public void setVisible(boolean visible){this.visible =visible;}


    public void clearClasses(){
        for(String classId : getClasses()){
            getUiFrame().removeClass(classId,this);
        }
        getClasses().clear();
    }
    public void setId(String id){
        getUiFrame().setId(id,this);
        this.id = id;
    }

    public void removeClass(String classId){
        getUiFrame().removeClass(classId,this);
        getClasses().remove(classId);
    }

    public void addClasses(List<String> classIds){
        for(String classId : classIds){
            getUiFrame().addClass(classId,this);
        }
        getClasses().addAll(classIds);

    }

    public void addClass(String classId){
        getUiFrame().addClass(classId,this);
        getClasses().add(classId);
    }

    public void setFocusable(boolean focusable){
        this.canBeFocused = focusable;
        if(!focusable) setFocused(false);
    }
    public void setFocused(boolean focus){
        getUiFrame().trySetFocus(this,focus);
    }

    //================= OTHER =========================

    //================== METHODS ======================

    //run if active, order nodes are run in is based of tree position
    public void tick(int mouseX,int mouseY,float partialTick){

    }
    //run if active and visible, no guarantee of which order nodes are run in(based of layers)
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX,int mouseY, float partialTick){

    }


    public void onRemoved(){}


    //====================== EVENTS ============================

    //only run for the element that was changed, not for its children
    @Override
    protected void onTransformChanged(Set<TransformChange> changes){
        if(changes.contains(TransformChange.POSITION)){
            EventHandler.runEvent(new EasyEvent(this,EasyEvents.CHILD_POSITION_TRANSFORM_CHANGED_EVENT));
            EventHandler.runForAllChildren(new EasyEvent(this,EasyEvents.ELEMENT_POSITION_TRANSFORM_CHANGED_EVENT),getUiFrame());
        }
        EventHandler.runEvent(new EasyEvent(this,EasyEvents.CHILD_TRANSFORM_CHANGED_EVENT));
        EventHandler.runForAllChildren(new EasyEvent(this,EasyEvents.ELEMENT_TRANSFORM_CHANGED_EVENT),getUiFrame());
    }

    public void addEventListener(String event, IEasyEventListener eventListener, EventPhase phase){
        if(phase == EventPhase.CAPTURE){
            captureListeners.computeIfAbsent(event,key -> new ArrayList<>()).addFirst(eventListener);
        }else{
            bubbleListeners.computeIfAbsent(event,key -> new ArrayList<>()).addFirst(eventListener);
        }
    }
    public void addEventListener(String event,IEasyEventListener eventListener){
        addEventListener(event,eventListener,EventPhase.BUBBLE);
    }

    public List<IEasyEventListener> getCaptureListeners(String event){
        return captureListeners.containsKey(event) ? captureListeners.get(event) : List.of();
    }
    public List<IEasyEventListener> getBubbleListeners(String event){
        return bubbleListeners.containsKey(event) ? bubbleListeners.get(event) : List.of();
    }
    //====================== CHILDREN ==========================

    public boolean hasChildren(){
        return !children.isEmpty() || !childAdditionBuffer.isEmpty();
    }

    /**
     * the child is added at the start of the next frame tick. If it already has a parent it is moved over
     */
    public void addChild(RenderableElement element){
        RenderableElement oldParent = element.getParent();
        if(oldParent == this){
            childRemovalBuffer.remove(element);
            if(children.contains(element) || childAdditionBuffer.contains(element)) return;
        }else if(oldParent != null
                && !oldParent.childAdditionBuffer.remove(element)
                && !oldParent.childRemovalBuffer.contains(element)){
            oldParent.childRemovalBuffer.add(element);
        }
        element.setParent(this);
        childAdditionBuffer.add(element);
    }
    public void clearChildAdditionBuffer(){
        if(childAdditionBuffer.isEmpty()) return;
        //listeners might add more children
        List<RenderableElement> added = new ArrayList<>(childAdditionBuffer);
        childAdditionBuffer.clear();
        children.addAll(added);
        getUiFrame().markRenderOrderDirty();
        for(RenderableElement element : added){
            getUiFrame().onElementAdded(element);
            EventHandler.runForAllChildren(
                    new EasyEvent(element, EasyEvents.ELEMENT_ADDED_EVENT),
                    getUiFrame()
            );
        }
    }
    public int getChildIndex(RenderableElement element){
        return children.indexOf(element);
    }
    public void clearChildRemovalBuffer(){
        if(childRemovalBuffer.isEmpty()) return;
        List<RenderableElement> removed = new ArrayList<>(childRemovalBuffer);
        childRemovalBuffer.clear();
        children.removeAll(removed);
        getUiFrame().markRenderOrderDirty();
        for(RenderableElement element : removed){
            if(element.getParent() != this) continue; //moved to a different parent, not removed
            getUiFrame().onElementRemoved(element);
            element.setParent(null);
            EventHandler.runForAllChildren(
                    new EasyEvent(element, EasyEvents.ELEMENT_REMOVED_EVENT),
                    getUiFrame()
            );
        }
    }

    /**
     * the child, and everything in it, is removed at the start of the next frame tick
     */
    public void removeChild(RenderableElement element){
        if(element.getParent() != this) return;
        if(childAdditionBuffer.remove(element)){
            //was never part of the frame
            getUiFrame().onElementRemoved(element);
            element.setParent(null);
        }else if(children.contains(element) && !childRemovalBuffer.contains(element)){
            childRemovalBuffer.add(element);
        }
    }
    public void removeChildren(){
        for(RenderableElement child : getChildren()) removeChild(child);
    }

    @Override
    public List<RenderableElement> getChildren(){
        ArrayList<RenderableElement> arrayList = new ArrayList<>();
        arrayList.addAll(children);
        arrayList.addAll(childAdditionBuffer);
        return arrayList;
    }
    public List<RenderableElement> getRenderableChildren(){
        return children;
    }


}


