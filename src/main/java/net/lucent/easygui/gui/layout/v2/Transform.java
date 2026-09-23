package net.lucent.easygui.gui.layout.v2;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.type.EasyEvent;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3x2f;
import org.joml.Vector2i;

import java.util.Vector;

public class Transform {

    private final Vector2i position = new Vector2i();
    //TODO add some sort of shape class?
    private Vector2i shape = new Vector2i();

    private Vector2i scale = new Vector2i();

    private int layer;

    private float rotation; //radians

    private PositioningContext positioningContext;
    private PositioningRule xPositioningRule;
    private PositioningRule yPositioningRule;



    private Matrix3x2f positionMatrix = new Matrix3x2f();
    private Matrix3x2f transformMatrix = new Matrix3x2f();

    private Matrix3x2f globalPositionMatrix = new Matrix3x2f();
    private Matrix3x2f globalTransformMatrix = new Matrix3x2f();

    public Transform(PositioningContext context,PositioningRule xRule,PositioningRule yRule){

    }
    //========================== GETTERS AND SETTERS ==========================

    public void setX(int x){position.x = x;}
    public void setY(int y){position.y = y;}
    public void setPosition(int x,int y){position.x = x;position.y = y;}

    public int getX(){return position.x;}
    public int getY(){return position.y;}

    public Vector2i getPosition() {return new Vector2i(position);}

    public void setWidth(int width){shape.x = width;}
    public void setHeight(int height){shape.y = height;}
    public void setShape(int width,int height){shape.x = width;shape.y = height;}

    public int getWidth(){return shape.x;}
    public int getHeight(){return shape.y;}

    public Vector2i getShape(){return new Vector2i(shape);}


    public void setScaleX(int x){scale.x = x;}
    public void setScaleY(int y){scale.y = y;}
    public void setScale(int x,int y){scale.x = x;scale.y = y;}

    public int getScaleX(){return scale.x;}
    public int getScaleY(){return scale.y;}

    public Vector2i getScale() {return new Vector2i(scale);}

    public void setLayer(int layer){this.layer =layer;}
    public int getLayer(){return layer;}

    public void setRotation(float rotation){this.rotation = rotation;}
    public float getRotation(){return rotation;}

    //========================== METHODS ====================================

    public void calculate(RenderableElement element){
        int contextWidth = element.getParent() == null?element.getUiFrame().getWidth():element.getParent().getWidth();
        int contextHeight = element.getParent() == null?element.getUiFrame().getHeight():element.getParent().getHeight();

        int rawX =xPositioningRule.getRawValue(getX(),contextWidth);
        int rawY = yPositioningRule.getRawValue(getY(),contextHeight);
        float centerX = contextWidth / 2f;
        float centerY = contextHeight / 2f;

        Matrix3x2f contextMatrix = positioningContext.getContext(element);
        positionMatrix = contextMatrix.translate(rawX,rawY);
        globalPositionMatrix = element.getParent() == null ?
                new Matrix3x2f().translate(rawX,rawY):
                new Matrix3x2f();//TODO change to use parent globalPositionMatrix

        transformMatrix = positionMatrix.scale(getScaleX(),getScaleY()).rotateAbout(getRotation(),centerX,centerY);
        globalTransformMatrix = globalPositionMatrix.scale(getScaleX(),getScaleY()).rotateAbout(getRotation(),centerX,centerY);

    }

    public void triggerEvent(RenderableElement element){
        EasyEvent targetedEvent = new EasyEvent(element, EasyEvents.CHILD_TRANSFORM_CHANGED_EVENT);
        EasyEvent global = new EasyEvent(element, EasyEvents.ELEMENT_TRANSFORM_CHANGED_EVENT);
        EventHandler.runEvent(targetedEvent);
        EventHandler.runForAllChildren(global,element.getUiFrame());
    }
}
