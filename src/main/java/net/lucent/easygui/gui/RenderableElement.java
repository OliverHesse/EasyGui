package net.lucent.easygui.gui;

import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventPhase;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.layout.v2.PositioningContext;
import net.lucent.easygui.gui.layout.v2.PositioningRule;
import net.lucent.easygui.gui.layout.v2.Transform;
import net.lucent.easygui.gui.listeners.IEasyEventListener;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RenderableElement {



    private Transform transform;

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
        transform  = new Transform(this, PositioningContext.ABSOLUTE, PositioningRule.START,PositioningRule.START);
        addEventListener(EasyEvents.FRAME_DIMENSIONS_CHANGE_EVENT,(easyEvent)->{
            transform.build();
        });
    }
    public RenderableElement(UIFrame frame,int x, int y){
        this(frame);
        transform.blockBuild();
        transform.setX(x);
        transform.setY(y);
        transform.build();
    }

    //================ SHAPE =================//TODO move methods over to transform



    public boolean isPointBounded(GuiGraphicsExtractor guiGraphics,int x,int y){
        if(!guiGraphics.containsPointInScissor((int) x, (int) y)) return false;
        return isPointBounded(x,y);
    }
    public boolean isPointBounded(int x,int y){

        Vector2i p1 = getTransform().globalPosition();

        Vector2i p2 = getTransform().globalCorner();

        Vector2i mouse = new Vector2i(x,y);
        return mouse.x > p1.x && mouse.y > p1.y && mouse.x < p2.x && mouse.y < p2.y;
    }


    //================= GETTERS =======================

    public Transform getTransform(){return this.transform;}


    public RenderableElement getParent() {
        return parent;
    }
    public UIFrame getUiFrame(){
        return uiFrame;
    }
    public boolean isActive(){return this.active;}
    public boolean isVisible(){return this.visible;}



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
    }
    public void setUiFrame(UIFrame frame){this.uiFrame=frame;}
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

    public void addChild(RenderableElement element){
        element.setParent(this);
        childAdditionBuffer.add(element);
    }
    public void clearChildAdditionBuffer(){
        children.addAll(childAdditionBuffer);
        childAdditionBuffer.clear();
    }
    public int getChildIndex(RenderableElement element){
        return children.indexOf(element);
    }
    public void clearChildRemovalBuffer(){
        for(RenderableElement element : childRemovalBuffer){
            element.onRemoved();
            element.removeChildren();
            children.remove(element);
        }
        childRemovalBuffer.clear();
    }

    public void removeChildren(){
        childRemovalBuffer.addAll(children);
    }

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


