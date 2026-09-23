package net.lucent.easygui.gui.layout.v2;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.type.EasyEvent;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import org.joml.Vector2i;

public class Transform {
    private final RenderableElement element;
    private final Vector2i position = new Vector2i();
    //TODO add some sort of shape class?
    private Vector2i shape = new Vector2i();

    private Vector2f scale = new Vector2f();

    private int layer = 0;

    private float rotation = 0; //radians

    private PositioningContext positioningContext;
    private PositioningRule positioningRuleX;
    private PositioningRule positioningRuleY;



    private Matrix3x2f positionMatrix = new Matrix3x2f();
    private Matrix3x2f transformMatrix = new Matrix3x2f();

    private Matrix3x2f globalPositionMatrix = new Matrix3x2f();
    private Matrix3x2f globalTransformMatrix = new Matrix3x2f();

    private boolean canBuild = true;

    public Transform( RenderableElement element,PositioningContext context, PositioningRule xRule, PositioningRule yRule){

        this.element = element;
        this.positioningContext = context;
        this.positioningRuleX = xRule;
        this.positioningRuleY = yRule;
    }
    //========================== GETTERS AND SETTERS ==========================

    public void setPositioningContext(PositioningContext context){
        this.positioningContext = context;
        buildMatrices();
    }
    public void setPositioningRuleX(PositioningRule rule){
        setPositioningRuleX(rule,false);
    }
    public void setPositioningRuleX(PositioningRule rule,boolean maintainRawPosition){
        PositioningRule oldRule = positioningRuleX;
        positioningRuleX = rule;
        if(maintainRawPosition){
            //since the "true" x value is maintained we do not need to rebuild a matrix
            int rawX = oldRule.getRawValue(getX(),getWidthContext());
            position.x = positioningRuleX.getValue(rawX,getWidthContext());
        }else buildMatrices();

    }
    public void setPositioningRuleY(PositioningRule rule){
        setPositioningRuleY(rule,false);
    }
    public void setPositioningRuleY(PositioningRule rule,boolean maintainRawPosition){
        PositioningRule oldRule = positioningRuleY;
        positioningRuleY = rule;
        if(maintainRawPosition){
            //since the "true" x value is maintained we do not need to rebuild a matrix
            int rawY = oldRule.getRawValue(getY(),getHeightContext());
            position.y = positioningRuleY.getValue(rawY,getHeightContext());
        }else buildMatrices();
    }

    private int getWidthContext(){
        return element.getParent() == null ? element.getUiFrame().getWidth() : element.getParent().getTransform().getWidth();
    }
    private int getHeightContext(){
        return element.getParent() == null ? element.getUiFrame().getHeight() : element.getParent().getTransform().getHeight();
    }

    public void setX(int x){position.x = x;buildMatrices();}
    public void setY(int y){position.y = y;buildMatrices();}
    public void setPosition(int x,int y){position.x = x;position.y = y;buildMatrices();}

    public int getX(){return position.x;}
    public int getY(){return position.y;}

    public Vector2i getPosition() {return new Vector2i(position);}

    public void setWidth(int width){shape.x = width;buildMatrices();}
    public void setHeight(int height){shape.y = height;buildMatrices();}
    public void setShape(int width,int height){shape.x = width;shape.y = height;buildMatrices();}

    public int getWidth(){return shape.x;}
    public int getHeight(){return shape.y;}

    public Vector2i getShape(){return new Vector2i(shape);}


    public void setScaleX(float x){scale.x = x;buildMatrices();}
    public void setScaleY(float y){scale.y = y;buildMatrices();}
    public void setScale(float x,float y){scale.x = x;scale.y = y;buildMatrices();}
    public void setScale(float scale){this.scale.x = scale;this.scale.y=scale;buildMatrices();}
    public float getScaleX(){return scale.x;}
    public float getScaleY(){return scale.y;}

    public Vector2f getScale() {return new Vector2f(scale);}

    public void setLayer(int layer){this.layer =layer;}
    public int getLayer(){return layer;}

    public void setRotation(float rotation){this.rotation = rotation;buildMatrices();}
    public float getRotation(){return rotation;}

    public void blockBuild(){canBuild = false;}
    public void build(){
        canBuild = true;
        buildMatrices();
    }


    public Matrix3x2f getPositionMatrix(){return positionMatrix;}
    public Matrix3x2f getTransformMatrix(){return transformMatrix;}

    public Matrix3x2f getGlobalPositionMatrix(){return globalPositionMatrix;}
    public Matrix3x2f getGlobalTransformMatrix(){return globalTransformMatrix;}

    public Vector2i globalPosition(){
        Vector2f fl =  getGlobalPositionMatrix().transformPosition(new Vector2f());
        return new Vector2i((int) fl.x, (int) fl.y);
    }

    public Vector2i globalCorner(){
        Vector2f fl = getGlobalTransformMatrix().transformPosition(new Vector2f(getWidth(),getHeight()));
        return new Vector2i((int) fl.x, (int) fl.y);
    }

    public Vector2i localPoint(Vector2i globalPoint){
        Vector2f fl =  getGlobalPositionMatrix().invert(new Matrix3x2f()).transformPosition(new Vector2f(globalPoint.x,globalPoint.y));
        return new Vector2i((int) fl.x, (int) fl.y);
    }

    //========================== METHODS ====================================

    private void buildMatrices(){
        if(!canBuild) return;

        int contextWidth = getWidthContext();
        int contextHeight = getHeightContext();
        int rawX = positioningRuleX.getRawValue(getX(),contextWidth);
        int rawY = positioningRuleY.getRawValue(getY(),contextHeight);

        Matrix3x2f contextMatrix = positioningContext.getContext(element);
        positionMatrix = new Matrix3x2f().translate(rawX,rawY);
        globalPositionMatrix = contextMatrix.mul(positionMatrix,new Matrix3x2f());

        transformMatrix = positionMatrix.scale(getScaleX(),getScaleY(),new Matrix3x2f()).rotate(getRotation());
        globalTransformMatrix = globalPositionMatrix.scale(getScaleX(),getScaleY(),new Matrix3x2f()).rotate(getRotation());

        triggerEvent();
    }

    private void triggerEvent(){
        EasyEvent targetedEvent = new EasyEvent(element, EasyEvents.CHILD_TRANSFORM_CHANGED_EVENT);
        EasyEvent global = new EasyEvent(element, EasyEvents.ELEMENT_TRANSFORM_CHANGED_EVENT);
        EventHandler.runEvent(targetedEvent);
        EventHandler.runForAllChildren(global,element.getUiFrame());
    }
}
