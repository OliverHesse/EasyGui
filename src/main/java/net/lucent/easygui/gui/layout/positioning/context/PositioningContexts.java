package net.lucent.easygui.gui.layout.positioning.context;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.UIFrame;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public class PositioningContexts {
    public static final IPositioningContext FIXED = new IPositioningContext(){
        @Override
        public Matrix3x2f getPositioningContextMatrix(RenderableElement element) {
            UIFrame uiFrame = element.getUiFrame();

            Matrix3x2f currentPositioningContext = element.getParent() == null ? new Matrix3x2f(element.getUiFrame().getBaseTransform()) : new Matrix3x2f(element.getTransformMatrix());
            return new Matrix3x2f(uiFrame.getBaseTransform()).mul(currentPositioningContext.invert()); // should get transform matrix
        }
    };
    public static final IPositioningContext ABSOLUTE = new IPositioningContext() {};




}
