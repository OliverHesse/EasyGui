package net.lucent.easygui.gui.elements.built_in;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.frame.UIFrame;
import net.lucent.easygui.gui.layout.PositioningContext;
import net.lucent.easygui.gui.layout.PositioningRule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Text inside a container. The container is the element itself, so it has the position and the size.
 * The text is placed inside of it using the text positioning rules.
 * <p>
 * By default the container is as large as the text. A hard width or height is always used as it is,
 * a min or max only while the text is smaller or larger than that.
 * Text that is wider than the container is wrapped, or scaled to fit if that is turned on.
 * <p>
 * Everything that can be set in the builder can also be changed later
 */
public class EasyLabel extends RenderableElement {

    private Component text;
    private Font font; //null = Minecraft's font
    private int color;
    private float textScale;
    private boolean scaleToFit;
    private PositioningRule textPositioningX;
    private PositioningRule textPositioningY;
    private SizeRule widthRule;
    private SizeRule heightRule;

    //results of layout()
    private List<FormattedCharSequence> lines = List.of();
    private float fittedTextScale;

    public EasyLabel(UIFrame frame) {
        this(builder(frame));
    }

    protected EasyLabel(Builder builder) {
        super(builder.frame);
        text = builder.text;
        font = builder.font;
        color = builder.color;
        textScale = builder.textScale;
        fittedTextScale = builder.textScale;
        scaleToFit = builder.scaleToFit;
        textPositioningX = builder.textPositioningX;
        textPositioningY = builder.textPositioningY;
        widthRule = builder.width;
        heightRule = builder.height;
        batchTransform(()->{
            setPositioningContext(builder.positioningContext);
            setPositioningRules(builder.positioningRuleX,builder.positioningRuleY,false);
            setPosition(builder.x,builder.y);
            layout();
        });
    }

    public static Builder builder(UIFrame frame){
        return new Builder(frame);
    }

    //======================== LAYOUT ===========================

    /**
     * How the container gets its size on one axis
     * @param fixed the hard size, or null if it depends on the text
     */
    private record SizeRule(Integer fixed,int min,int max){
        private static final int NO_MIN = 0;
        private static final int NO_MAX = Integer.MAX_VALUE;
        private static final SizeRule AUTO = new SizeRule(null,NO_MIN,NO_MAX);

        private SizeRule withFixed(Integer fixed){return new SizeRule(fixed,min,max);}
        private SizeRule withMin(int min){return new SizeRule(fixed,min,max);}
        private SizeRule withMax(int max){return new SizeRule(fixed,min,max);}

        private int resolve(int textSize){
            return fixed != null ? fixed : Math.max(min,Math.min(max,textSize));
        }
        /** @return false if the container just follows the size of the text */
        private boolean isSet(int textSize){
            return fixed != null || resolve(textSize) != textSize;
        }
    }

    /**
     * works out the lines, the scale and the size of the container. Must be called after anything that affects them changes
     */
    private void layout(){
        Font font = getFont();
        if(font == null) return; //too early, the next tick tries again

        lines = font.split(text,Integer.MAX_VALUE);
        fittedTextScale = textScale;
        int textWidth = getWidest(font,lines);
        int scaledWidth = toPixels(textWidth*textScale);
        int width = widthRule.resolve(scaledWidth);

        boolean fit = scaleToFit && textWidth > 0 && widthRule.isSet(scaledWidth);
        if(fit) fittedTextScale = (float) width/textWidth;
        //only split again if it is needed, so rounding can't wrap text that fits exactly
        else if(scaledWidth > width) lines = font.split(text,(int) (width/textScale));

        int textHeight = lines.size()*font.lineHeight;
        int scaledHeight = toPixels(textHeight*fittedTextScale);
        int height = heightRule.resolve(scaledHeight);
        if(fit && scaledHeight > height) fittedTextScale = (float) height/textHeight;

        applyShape(width,height);
    }

    private static int getWidest(Font font,List<FormattedCharSequence> lines){
        int width = 0;
        for(FormattedCharSequence line : lines) width = Math.max(width,font.width(line));
        return width;
    }

    //rounds up, unless it is only above a whole pixel because of float errors
    private static int toPixels(float size){
        return (int) Math.ceil(size-0.001f);
    }

    //the text can depend on things that change without a setter being called, e.g. the language or a keybind
    @Override
    public void tick(int mouseX, int mouseY, float partialTick) {
        super.tick(mouseX, mouseY, partialTick);
        layout();
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        Font font = getFont();
        if(font == null) return;

        int y = textPositioningY.getRawValue(0,getHeight()-toPixels(lines.size()*getLineHeight()));
        for(int i = 0;i < lines.size();i++){
            FormattedCharSequence line = lines.get(i);
            int x = textPositioningX.getRawValue(0,getWidth()-toPixels(font.width(line)*fittedTextScale));
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x,y+i*getLineHeight());
            guiGraphics.pose().scale(fittedTextScale,fittedTextScale);
            guiGraphics.text(font,line,0,0,color,false);
            guiGraphics.pose().popMatrix();
        }
    }

    //======================== GETTERS ===========================

    public Component getText(){return text;}
    /** @return can be null if minecraft's font is used, and it is not loaded yet */
    public Font getFont(){return font == null ? Minecraft.getInstance().font : font;}
    public int getTextColor(){return color;}
    public float getTextScale(){return textScale;}
    /** @return the scale the text is drawn with. Only different from getTextScale while it is scaled to fit */
    public float getFittedTextScale(){return fittedTextScale;}
    public boolean isScaleToFit(){return scaleToFit;}
    public PositioningRule getTextPositioningX(){return textPositioningX;}
    public PositioningRule getTextPositioningY(){return textPositioningY;}

    /** @return the lines as they are drawn, so after wrapping */
    public List<FormattedCharSequence> getLines(){return lines;}
    /** @return the height of one line as it is drawn, so including the text scale */
    public float getLineHeight(){
        Font font = getFont();
        return font == null ? 0 : font.lineHeight*fittedTextScale;
    }

    //======================= TEXT =======================

    public void setText(Component text) {
        this.text = text;
        layout();
    }
    /** @param font null = minecraft's font */
    public void setFont(Font font){
        this.font = font;
        layout();
    }
    public void setTextColor(int color){this.color = color;}
    public void setTextColor(ColorRGBA color){this.color = color.rgba();}

    public void setTextScale(float scale) {
        this.textScale = scale;
        layout();
    }
    /**
     * Grows or shrinks the text so it fills the width, instead of wrapping it. If the height is set too it fits both.
     * Does nothing unless the width is set, by a hard width or by a min or max that is in effect
     */
    public void setScaleToFit(boolean scaleToFit){
        this.scaleToFit = scaleToFit;
        layout();
    }

    /** where the text is inside the container */
    public void setTextPositioning(PositioningRule xRule,PositioningRule yRule){
        setTextPositioningX(xRule);
        setTextPositioningY(yRule);
    }
    public void setTextPositioningX(PositioningRule rule){this.textPositioningX = rule;}
    public void setTextPositioningY(PositioningRule rule){this.textPositioningY = rule;}

    //======================= CONTAINER =======================

    private void setSizeRules(SizeRule width,SizeRule height){
        this.widthRule = width;
        this.heightRule = height;
        layout();
    }

    /** sets a hard width, which ignores the min and max */
    @Override
    public void setWidth(int width) {setSizeRules(widthRule.withFixed(width),heightRule);}
    /** sets a hard height, which ignores the min and max */
    @Override
    public void setHeight(int height) {setSizeRules(widthRule,heightRule.withFixed(height));}
    @Override
    public void setShape(int width, int height) {setSizeRules(widthRule.withFixed(width),heightRule.withFixed(height));}
    /** removes the hard width, so it depends on the text again */
    public void setAutoWidth(){setSizeRules(widthRule.withFixed(null),heightRule);}
    /** removes the hard height, so it depends on the text again */
    public void setAutoHeight(){setSizeRules(widthRule,heightRule.withFixed(null));}

    public void setMinWidth(int width){setSizeRules(widthRule.withMin(width),heightRule);}
    public void setMinHeight(int height){setSizeRules(widthRule,heightRule.withMin(height));}
    public void setMaxWidth(int width){setSizeRules(widthRule.withMax(width),heightRule);}
    public void setMaxHeight(int height){setSizeRules(widthRule,heightRule.withMax(height));}

    public void clearMinWidth(){setMinWidth(SizeRule.NO_MIN);}
    public void clearMinHeight(){setMinHeight(SizeRule.NO_MIN);}
    public void clearMaxWidth(){setMaxWidth(SizeRule.NO_MAX);}
    public void clearMaxHeight(){setMaxHeight(SizeRule.NO_MAX);}

    //======================= BUILDER =======================

    /**
     * The order of the calls does not matter. Can be used again to make more labels with the same settings
     */
    public static class Builder {
        private final UIFrame frame;

        private int x = 0;
        private int y = 0;
        private PositioningRule positioningRuleX = PositioningRule.START;
        private PositioningRule positioningRuleY = PositioningRule.START;
        private PositioningContext positioningContext = PositioningContext.ABSOLUTE;
        private SizeRule width = SizeRule.AUTO;
        private SizeRule height = SizeRule.AUTO;

        private Component text = Component.empty();
        private Font font;
        private int color = 0xFF000000;
        private float textScale = 1;
        private boolean scaleToFit = false;
        private PositioningRule textPositioningX = PositioningRule.START;
        private PositioningRule textPositioningY = PositioningRule.START;

        protected Builder(UIFrame frame){
            this.frame = frame;
        }

        //where the label is

        public Builder position(int x,int y){
            this.x = x;
            this.y = y;
            return this;
        }
        public Builder positioningRule(PositioningRule rule){return positioningRules(rule,rule);}
        public Builder positioningRules(PositioningRule xRule,PositioningRule yRule){
            this.positioningRuleX = xRule;
            this.positioningRuleY = yRule;
            return this;
        }
        public Builder positioningContext(PositioningContext context){
            this.positioningContext = context;
            return this;
        }

        //how large the label is

        /** a hard width, which ignores the min and max */
        public Builder width(int width){
            this.width = this.width.withFixed(width);
            return this;
        }
        /** a hard height, which ignores the min and max */
        public Builder height(int height){
            this.height = this.height.withFixed(height);
            return this;
        }
        public Builder size(int width,int height){return width(width).height(height);}
        public Builder minWidth(int width){
            this.width = this.width.withMin(width);
            return this;
        }
        public Builder minHeight(int height){
            this.height = this.height.withMin(height);
            return this;
        }
        public Builder maxWidth(int width){
            this.width = this.width.withMax(width);
            return this;
        }
        public Builder maxHeight(int height){
            this.height = this.height.withMax(height);
            return this;
        }

        //the text inside the label

        public Builder text(Component text){
            this.text = text;
            return this;
        }
        /** @param font null = minecraft's font */
        public Builder font(Font font){
            this.font = font;
            return this;
        }
        public Builder color(int color){
            this.color = color;
            return this;
        }
        public Builder color(ColorRGBA color){return color(color.rgba());}
        public Builder textScale(float scale){
            this.textScale = scale;
            return this;
        }
        /** see {@link EasyLabel#setScaleToFit} */
        public Builder scaleToFit(boolean scaleToFit){
            this.scaleToFit = scaleToFit;
            return this;
        }
        /** where the text is inside the label */
        public Builder textPositioning(PositioningRule xRule,PositioningRule yRule){
            this.textPositioningX = xRule;
            this.textPositioningY = yRule;
            return this;
        }

        public EasyLabel build(){
            return new EasyLabel(this);
        }
    }
}
