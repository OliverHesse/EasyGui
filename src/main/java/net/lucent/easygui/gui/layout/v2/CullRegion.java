package net.lucent.easygui.gui.layout.v2;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

/**
 * The part of the screen that the elements inside a cullable element are limited to, in whole gui pixels.
 * Always an unrotated rectangle, because that is all minecraft's scissor supports
 */
public final class CullRegion {
    //overlaps smaller than this are rounding errors, not something that can be seen
    private static final float MIN_OVERLAP = 0.001f;

    private final int left;
    private final int top;
    private final int right;
    private final int bottom;

    public CullRegion(int left,int top,int right,int bottom){
        this.left = left;
        this.top = top;
        this.right = Math.max(left,right);
        this.bottom = Math.max(top,bottom);
    }

    /**
     * @return the region covered by a shape on screen. If it is rotated this is the box around all of its corners
     */
    public static CullRegion of(Matrix3x2fc globalTransform,int width,int height){
        Vector2f[] corners = getCorners(globalTransform,width,height);
        return new CullRegion(
                Math.round(min(corners,1,0)),Math.round(min(corners,0,1)),
                Math.round(max(corners,1,0)),Math.round(max(corners,0,1))
        );
    }

    //========================== GETTERS ==========================

    public int getLeft(){return left;}
    public int getTop(){return top;}
    public int getRight(){return right;}
    public int getBottom(){return bottom;}
    public boolean isEmpty(){return left == right || top == bottom;}

    /** @param other can be null, which is the same as no limit */
    public CullRegion intersect(CullRegion other){
        if(other == null) return this;
        return new CullRegion(
                Math.max(left,other.left),Math.max(top,other.top),
                Math.min(right,other.right),Math.min(bottom,other.bottom)
        );
    }

    public boolean contains(float x,float y){
        return x >= left && y >= top && x < right && y < bottom;
    }

    /**
     * @return true if any part of the shape is inside this region. Uses the actual shape, so not the box around it if it is rotated
     */
    public boolean overlaps(Matrix3x2fc globalTransform,int width,int height){
        if(isEmpty()) return false;
        Vector2f[] shape = getCorners(globalTransform,width,height);
        Vector2f[] region = {new Vector2f(left,top),new Vector2f(right,top),new Vector2f(right,bottom),new Vector2f(left,bottom)};

        //two convex shapes are apart if there is a gap between them seen along the normal of one of their sides
        return overlapsAlong(shape,region,1,0)
                && overlapsAlong(shape,region,0,1)
                && overlapsAlong(shape,region,-globalTransform.m01(),globalTransform.m00())
                && overlapsAlong(shape,region,-globalTransform.m11(),globalTransform.m10());
    }

    //========================== DRAWING ==========================

    /**
     * Limits everything that is drawn to this region until {@link #disable} is called.
     * Must be called before the transform of the element is applied to the pose, because the region already includes it
     */
    public void enable(GuiGraphicsExtractor graphics){
        graphics.enableScissor(left,top,right,bottom);
    }
    public void disable(GuiGraphicsExtractor graphics){
        graphics.disableScissor();
    }

    //========================== HELPERS ==========================

    private static Vector2f[] getCorners(Matrix3x2fc matrix,int width,int height){
        return new Vector2f[]{
                matrix.transformPosition(new Vector2f(0,0)),
                matrix.transformPosition(new Vector2f(width,0)),
                matrix.transformPosition(new Vector2f(width,height)),
                matrix.transformPosition(new Vector2f(0,height))
        };
    }

    private static boolean overlapsAlong(Vector2f[] shape,Vector2f[] region,float x,float y){
        float length = Vector2f.length(x,y);
        if(length == 0) return false; //scaled to nothing
        x /= length;
        y /= length;
        return max(shape,x,y) > min(region,x,y) + MIN_OVERLAP && max(region,x,y) > min(shape,x,y) + MIN_OVERLAP;
    }

    private static float min(Vector2f[] points,float x,float y){
        float min = Float.POSITIVE_INFINITY;
        for(Vector2f point : points) min = Math.min(min,point.x*x + point.y*y);
        return min;
    }
    private static float max(Vector2f[] points,float x,float y){
        float max = Float.NEGATIVE_INFINITY;
        for(Vector2f point : points) max = Math.max(max,point.x*x + point.y*y);
        return max;
    }

    @Override
    public String toString(){
        return "CullRegion["+left+","+top+" -> "+right+","+bottom+"]";
    }
}
