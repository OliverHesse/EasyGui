package net.lucent.easygui.gui.layout.v2;

import net.lucent.easygui.gui.frame.UIFrame;
import org.joml.Vector2f;
import org.joml.Vector2i;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Something with a {@link Transform} that can be placed in a tree.
 * This is the only place a transform can be changed from. Every change will
 * rebuild this and all of its children, update the render order if needed
 * and then call {@link #onTransformChanged} once. Setting a value it already has does nothing.
 */
public abstract class Transformable {

    private final Transform transform = new Transform(this,PositioningContext.ABSOLUTE,PositioningRule.START,PositioningRule.START);

    private final EnumSet<TransformChange> pendingChanges = EnumSet.noneOf(TransformChange.class);
    private int batchDepth = 0;

    public abstract Transformable getParent();
    public abstract UIFrame getUiFrame();
    public abstract List<? extends Transformable> getChildren();

    /**
     * Called after the transform of this element was changed and everything is rebuilt.
     * Not called for the children, even though they moved too, or while it is not part of a frame's tree.
     */
    protected void onTransformChanged(Set<TransformChange> changes){}

    //========================== GETTERS ==========================

    public final Transform getTransform(){return transform;}

    public int getX(){return transform.getX();}
    public int getY(){return transform.getY();}
    public Vector2i getPosition(){return transform.getPosition();}
    public int getWidth(){return transform.getWidth();}
    public int getHeight(){return transform.getHeight();}
    public Vector2i getShape(){return transform.getShape();}
    public float getScaleX(){return transform.getScaleX();}
    public float getScaleY(){return transform.getScaleY();}
    public Vector2f getScale(){return transform.getScale();}
    public float getRotation(){return transform.getRotation();}
    public int getLayer(){return transform.getLayer();}
    public int getGlobalLayer(){return transform.getGlobalLayer();}
    public boolean isCullable(){return transform.isCullable();}

    //========================== POSITION ==========================

    public void setX(int x){setPosition(x,getY());}
    public void setY(int y){setPosition(getX(),y);}
    public void setPosition(int x,int y){
        if(x == getX() && y == getY()) return;
        transform.setPosition(x,y);
        changed(TransformChange.POSITION);
    }

    /**
     * moves the element right and down, no matter which positioning rules it uses
     */
    public void moveBy(int dx,int dy){
        if(dx == 0 && dy == 0) return;
        transform.setRawPosition(transform.getRawX()+dx,transform.getRawY()+dy);
        changed(TransformChange.POSITION);
    }

    public void setPositioningContext(PositioningContext context){
        if(context == transform.getPositioningContext()) return;
        transform.setPositioningContext(context);
        changed(TransformChange.POSITION);
    }

    public void setPositioningRule(PositioningRule rule){
        setPositioningRules(rule,rule,false);
    }
    public void setPositioningRuleX(PositioningRule rule){
        setPositioningRuleX(rule,false);
    }
    public void setPositioningRuleX(PositioningRule rule,boolean maintainRawPosition){
        setPositioningRules(rule,transform.getPositioningRuleY(),maintainRawPosition);
    }
    public void setPositioningRuleY(PositioningRule rule){
        setPositioningRuleY(rule,false);
    }
    public void setPositioningRuleY(PositioningRule rule,boolean maintainRawPosition){
        setPositioningRules(transform.getPositioningRuleX(),rule,maintainRawPosition);
    }

    /**
     * @param maintainRawPosition true = x and y are converted so the element stays in the same place,
     *                            false = x and y are kept, and now measured using the new rules
     */
    public void setPositioningRules(PositioningRule xRule,PositioningRule yRule,boolean maintainRawPosition){
        if(xRule == transform.getPositioningRuleX() && yRule == transform.getPositioningRuleY()) return;
        int rawX = transform.getRawX();
        int rawY = transform.getRawY();
        transform.setPositioningRules(xRule,yRule);
        if(maintainRawPosition) transform.setRawPosition(rawX,rawY);
        changed(TransformChange.POSITION);
    }

    //========================== SHAPE ==========================

    public void setWidth(int width){applyShape(width,getHeight());}
    public void setHeight(int height){applyShape(getWidth(),height);}
    public void setShape(int width,int height){applyShape(width,height);}

    /**
     * for elements that work out their own size and override the setters above
     */
    protected final void applyShape(int width,int height){
        if(width == transform.getWidth() && height == transform.getHeight()) return;
        transform.setShape(width,height);
        changed(TransformChange.SHAPE);
    }

    //========================== SCALE, ROTATION, LAYER ==========================

    public void setScaleX(float x){setScale(x,getScaleY());}
    public void setScaleY(float y){setScale(getScaleX(),y);}
    public void setScale(float scale){setScale(scale,scale);}
    public void setScale(float x,float y){
        if(x == getScaleX() && y == getScaleY()) return;
        transform.setScale(x,y);
        changed(TransformChange.SCALE);
    }

    /** @param rotation in radians, around the top left corner */
    public void setRotation(float rotation){
        if(rotation == getRotation()) return;
        transform.setRotation(rotation);
        changed(TransformChange.ROTATION);
    }

    /** @param layer relative to the layer given by the positioning context (the parent's layer by default) */
    public void setLayer(int layer){
        if(layer == getLayer()) return;
        transform.setLayer(layer);
        changed(TransformChange.LAYER);
    }

    //========================== CULLING ==========================

    /**
     * @param cullable true = everything inside this element is only drawn, and can only be clicked, where it is inside
     *                 the area of this element. The element itself is not affected, and neither is anything with PositioningContext.FIXED.
     *                 If this element is rotated the unrotated box around it is used
     */
    public void setCullable(boolean cullable){
        if(cullable == isCullable()) return;
        transform.setCullable(cullable);
        changed(TransformChange.CULLING);
    }

    //========================== UPDATING ==========================

    /**
     * Makes several changes but only rebuilds and notifies once, at the end.
     * Matrices, global positions, cull regions and global layers are out of date until then. Can be nested.
     */
    public void batchTransform(Runnable changes){
        batchDepth++;
        try {
            changes.run();
        } finally {
            batchDepth--;
            applyPendingChanges();
        }
    }

    private void changed(TransformChange change){
        pendingChanges.add(change);
        applyPendingChanges();
    }

    private void applyPendingChanges(){
        if(batchDepth > 0 || pendingChanges.isEmpty()) return;
        Set<TransformChange> changes = Collections.unmodifiableSet(EnumSet.copyOf(pendingChanges));
        pendingChanges.clear();

        rebuildTransforms();
        if(isAttached()) onTransformChanged(changes);
    }

    /**
     * Rebuilds this and all children without running any events.
     * Needed when something outside the transform changes, e.g the parent or the frame size
     */
    public final void rebuildTransforms(){
        if(rebuildTree()) getUiFrame().markRenderOrderDirty();
    }

    private boolean rebuildTree(){
        boolean layerChanged = transform.rebuild();
        for(Transformable child : getChildren()) layerChanged |= child.rebuildTree();
        return layerChanged;
    }

    /**
     * @return true if this is part of the tree of its frame
     */
    public boolean isAttached(){
        Transformable top = this;
        while(top.getParent() != null) top = top.getParent();
        return getUiFrame().getRoot() == top;
    }
}
