package net.lucent.easygui.gui.layout.v2;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import org.joml.Vector2i;

/**
 * Holds the transform data of an element and the matrices built from it.
 * Read only outside this package: changes go through {@link Transformable}, which makes sure
 * children are rebuilt, the render order is updated and events are run.
 */
public class Transform {
    private final Transformable element;
    private final Vector2i position = new Vector2i();
    //TODO add some sort of shape class?
    private final Vector2i shape = new Vector2i();

    private final Vector2f scale = new Vector2f(1,1);

    private int layer = 0; //relative to the layer given by the positioning context
    private int globalLayer = 0;

    private float rotation = 0; //radians

    private boolean cullable = false;
    private CullRegion cullRegion; //null = not limited
    private CullRegion childCullRegion;
    private boolean fullyCulled = false;

    private PositioningContext positioningContext;
    private PositioningRule positioningRuleX;
    private PositioningRule positioningRuleY;

    private Matrix3x2f positionMatrix = new Matrix3x2f();
    private Matrix3x2f transformMatrix = new Matrix3x2f();

    private Matrix3x2f globalPositionMatrix = new Matrix3x2f();
    private Matrix3x2f globalTransformMatrix = new Matrix3x2f();

    Transform(Transformable element, PositioningContext context, PositioningRule xRule, PositioningRule yRule){
        this.element = element;
        this.positioningContext = context;
        this.positioningRuleX = xRule;
        this.positioningRuleY = yRule;
    }

    //========================== GETTERS ==========================

    public PositioningContext getPositioningContext(){return positioningContext;}
    public PositioningRule getPositioningRuleX(){return positioningRuleX;}
    public PositioningRule getPositioningRuleY(){return positioningRuleY;}

    public int getX(){return position.x;}
    public int getY(){return position.y;}
    public Vector2i getPosition() {return new Vector2i(position);}

    /** x and y as they would be with PositioningRule.START */
    public int getRawX(){return positioningRuleX.getRawValue(position.x,positioningContext.getContextWidth(element));}
    public int getRawY(){return positioningRuleY.getRawValue(position.y,positioningContext.getContextHeight(element));}

    public int getWidth(){return shape.x;}
    public int getHeight(){return shape.y;}
    public Vector2i getShape(){return new Vector2i(shape);}

    public float getScaleX(){return scale.x;}
    public float getScaleY(){return scale.y;}
    public Vector2f getScale() {return new Vector2f(scale);}

    /** scale on screen, including all parents and the frame. Rotation does not affect it */
    public Vector2f getGlobalScale(){
        return new Vector2f(
                new Vector2f(globalTransformMatrix.m00,globalTransformMatrix.m01).length(),
                new Vector2f(globalTransformMatrix.m10,globalTransformMatrix.m11).length()
        );
    }

    public float getRotation(){return rotation;}

    /** layer relative to the positioning context */
    public int getLayer(){return layer;}
    /** layer within the whole frame, this is what decides the render order */
    public int getGlobalLayer(){return globalLayer;}

    /** true = everything inside this element is limited to its area. Does not affect the element itself */
    public boolean isCullable(){return cullable;}
    /** the overlap of all cull regions that apply to this element, or null if there are none */
    public CullRegion getCullRegion(){return cullRegion;}
    /** same, but for what is inside this element */
    public CullRegion getChildCullRegion(){return childCullRegion;}
    /** true if no part of this element is inside its cull region. Never true for elements without a size, since those can draw anywhere */
    public boolean isFullyCulled(){return fullyCulled;}

    public Matrix3x2fc getPositionMatrix(){return positionMatrix;}
    public Matrix3x2fc getTransformMatrix(){return transformMatrix;}

    public Matrix3x2fc getGlobalPositionMatrix(){return globalPositionMatrix;}
    public Matrix3x2fc getGlobalTransformMatrix(){return globalTransformMatrix;}

    //========================== POINTS ==========================

    public Vector2i globalPosition(){
        return transformPoint(globalPositionMatrix,0,0);
    }

    public Vector2i globalCorner(){
        return transformPoint(globalTransformMatrix,getWidth(),getHeight());
    }

    public Vector2i localPoint(Vector2i globalPoint){
        return transformPoint(globalPositionMatrix.invert(new Matrix3x2f()),globalPoint.x,globalPoint.y);
    }
    public Vector2i globalPoint(Vector2i localPoint){
        return transformPoint(globalPositionMatrix,localPoint.x,localPoint.y);
    }

    /** checks against the actual shape on screen, so it also works for scaled and rotated elements */
    public boolean containsGlobalPoint(float x,float y){
        Vector2f local = globalTransformMatrix.invert(new Matrix3x2f()).transformPosition(new Vector2f(x,y));
        return local.x >= 0 && local.y >= 0 && local.x < getWidth() && local.y < getHeight();
    }

    private static Vector2i transformPoint(Matrix3x2fc matrix,float x,float y){
        Vector2f point = matrix.transformPosition(new Vector2f(x,y));
        return new Vector2i((int) point.x,(int) point.y);
    }

    //========================== SETTERS ==========================
    // these only store values, Transformable is responsible for calling rebuild

    void setPosition(int x,int y){position.set(x,y);}
    void setRawPosition(int rawX,int rawY){
        position.set(
                positioningRuleX.getValue(rawX,positioningContext.getContextWidth(element)),
                positioningRuleY.getValue(rawY,positioningContext.getContextHeight(element))
        );
    }
    void setShape(int width,int height){shape.set(width,height);}
    void setScale(float x,float y){scale.set(x,y);}
    void setRotation(float rotation){this.rotation = rotation;}
    void setLayer(int layer){this.layer = layer;}
    void setCullable(boolean cullable){this.cullable = cullable;}
    void setPositioningContext(PositioningContext context){this.positioningContext = context;}
    void setPositioningRules(PositioningRule xRule,PositioningRule yRule){
        this.positioningRuleX = xRule;
        this.positioningRuleY = yRule;
    }

    //========================== METHODS ==========================

    /**
     * rebuilds the matrices, cull regions and global layer, the parent must already be up to date
     * @return true if the global layer changed
     */
    boolean rebuild(){
        Matrix3x2f contextMatrix = positioningContext.getContext(element);
        positionMatrix = new Matrix3x2f().translate(getRawX(),getRawY());
        globalPositionMatrix = contextMatrix.mul(positionMatrix,new Matrix3x2f());

        transformMatrix = positionMatrix.scale(getScaleX(),getScaleY(),new Matrix3x2f()).rotate(getRotation());
        globalTransformMatrix = globalPositionMatrix.scale(getScaleX(),getScaleY(),new Matrix3x2f()).rotate(getRotation());

        cullRegion = positioningContext.getCullContext(element);
        childCullRegion = cullable ? CullRegion.of(globalTransformMatrix,getWidth(),getHeight()).intersect(cullRegion) : cullRegion;
        fullyCulled = cullRegion != null && getWidth() > 0 && getHeight() > 0
                && !cullRegion.overlaps(globalTransformMatrix,getWidth(),getHeight());

        int oldLayer = globalLayer;
        globalLayer = positioningContext.getLayerContext(element) + layer;
        return oldLayer != globalLayer;
    }
}
