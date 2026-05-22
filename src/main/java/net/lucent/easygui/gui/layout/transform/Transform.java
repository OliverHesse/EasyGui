package net.lucent.easygui.gui.layout.transform;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.events.EasyEvents;
import net.lucent.easygui.gui.events.EventHandler;
import net.lucent.easygui.gui.events.type.EasyEvent;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

//Handles the scaling of elements and the rotation of elements
public class Transform {

    private float scale = 1f;
    private boolean useScale = false;


    private double zRotation;

    private Matrix3x2f transformMatrix = new Matrix3x2f();

    private RenderableElement element;

    public Transform(RenderableElement element){
        this.element = element;
    }

    public void initiateEvent(){
        EasyEvent targetedEvent = new EasyEvent(element, EasyEvents.CHILD_TRANSFORM_CHANGED_EVENT);
        EasyEvent global = new EasyEvent(element, EasyEvents.ELEMENT_TRANSFORM_CHANGED_EVENT);
        EventHandler.runEvent(targetedEvent);
        EventHandler.runForAllChildren(global,element.getUiFrame());
    }
    //========================== TRANSFORM ====================================
    //TODO let user manually chose rotation pivot
    public void updateTransformMatrix(){

        float width = element.getWidth();
        float height = element.getHeight();

        float centerX = width / 2f;
        float centerY = height / 2f;

        float radians = (float) Math.toRadians(getZRotation());

        Matrix3x2f transform = new Matrix3x2f()
                .translate(centerX, centerY)
                .rotate(radians)
                .translate(-centerX, -centerY);
        //apply scale
        if(useScale) transformMatrix.scale(scale);


        this.transformMatrix = transform;
        initiateEvent();
    }

    //========================== GETTERS AND SETTERS ==========================
    public void setElement(RenderableElement element){
        this.element = element;
    }
    public float getScale(){return scale;}
    public void setScale(float scale){
        this.scale = scale;
        updateTransformMatrix();
    }

    public boolean IsUsingScale(){return useScale;}
    public void setUseScale(boolean useScale){
        this.useScale = useScale;
        updateTransformMatrix();
    }

    public double getZRotation(){return zRotation;}


    public void setZRotation(double rotation){
        this.zRotation = rotation;
        updateTransformMatrix();
    }

    public Matrix3x2f getTransformMatrix(){return transformMatrix;}
    public double getTotalScaleFactor(){
        RenderableElement currentElement = element;
        float scale = 1;
        while(currentElement != null){
            scale *= element.getTransform().getScale();
            currentElement = element.getParent();
        }
        return scale;
    }
}
