package net.lucent.easygui.gui.layout.v2;

import net.lucent.easygui.gui.RenderableElement;
import org.joml.Matrix3x2f;

public interface PositioningContext {
    /**
     * @return the transformation Matrix to be used as the main context
     * e.g in an absolute context we construct a pose using all parent element transform
     * but in a fixed context we return nothing(positioned relative to the viewport)
     */
    Matrix3x2f getContext(RenderableElement element);
    PositioningContext ABSOLUTE = element -> element.getParent() == null ?
                new Matrix3x2f(element.getUiFrame().getBaseTransform()):
                new Matrix3x2f(element.getParent().getTransform().getGlobalTransformMatrix());

    PositioningContext FIXED = element->new Matrix3x2f(element.getUiFrame().getBaseTransform());


}
