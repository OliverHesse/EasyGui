package net.lucent.easygui.gui.layout.v2;

/**
 * What changed in a transform update. Several can be reported at once, see {@link Transformable#batchTransform}
 */
public enum TransformChange {
    /** x, y, a positioning rule or the positioning context */
    POSITION,
    SHAPE,
    SCALE,
    ROTATION,
    LAYER,
    /** if the element culls what is inside it */
    CULLING
}
