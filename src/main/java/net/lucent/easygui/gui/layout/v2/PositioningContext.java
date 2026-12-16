package net.lucent.easygui.gui.layout.v2;

import org.joml.Matrix3x2f;

public interface PositioningContext {
    /**
     * @return the transformation Matrix to be used as the main context
     * e.g in an absolute context we construct a pose using all parent element transform
     * but in a fixed context we return nothing(positioned relative to the viewport)
     */
    Matrix3x2f getContext(Transformable element);

    /**
     * @return the global layer that the element's own layer is relative to
     */
    int getLayerContext(Transformable element);

    /**
     * @return the size that is passed to the PositioningRules, in the same units as getContext
     */
    int getContextWidth(Transformable element);
    int getContextHeight(Transformable element);

    /**
     * @return the region the element is limited to, or null if there is no limit
     */
    default CullRegion getCullContext(Transformable element){
        return element.getParent() == null ? null : element.getParent().getTransform().getChildCullRegion();
    }

    /** positioned and layered relative to the parent (or the frame if there is no parent) */
    PositioningContext ABSOLUTE = new PositioningContext() {
        @Override
        public Matrix3x2f getContext(Transformable element) {
            return element.getParent() == null ?
                    new Matrix3x2f(element.getUiFrame().getBaseTransform()) :
                    new Matrix3x2f(element.getParent().getTransform().getGlobalTransformMatrix());
        }

        @Override
        public int getLayerContext(Transformable element) {
            return element.getParent() == null ? 0 : element.getParent().getGlobalLayer();
        }

        @Override
        public int getContextWidth(Transformable element) {
            return element.getParent() == null ? element.getUiFrame().getWidth() : element.getParent().getWidth();
        }

        @Override
        public int getContextHeight(Transformable element) {
            return element.getParent() == null ? element.getUiFrame().getHeight() : element.getParent().getHeight();
        }
    };

    /** positioned and layered relative to the frame, and not culled by any parent */
    PositioningContext FIXED = new PositioningContext() {
        @Override
        public Matrix3x2f getContext(Transformable element) {
            return new Matrix3x2f(element.getUiFrame().getBaseTransform());
        }

        @Override
        public int getLayerContext(Transformable element) {
            return 0;
        }

        @Override
        public int getContextWidth(Transformable element) {
            return element.getUiFrame().getWidth();
        }

        @Override
        public int getContextHeight(Transformable element) {
            return element.getUiFrame().getHeight();
        }

        @Override
        public CullRegion getCullContext(Transformable element) {
            return null;
        }
    };
}
