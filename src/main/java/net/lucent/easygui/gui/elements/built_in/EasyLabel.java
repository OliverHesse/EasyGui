package net.lucent.easygui.gui.elements.built_in;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.frame.UIFrame;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.FormattedCharSequence;

import java.util.Collection;

/*
    split into 2 elements essentially, the container, and the text
    you can set the container to always match the text,
    OR you can set the container and then set up different positioning sand scale for the text
    TODO add a scale to fit for text scale
    if scale to fit is true everytime width,height, text or text scale is changed update
    for now this will only apply to "natural format" so font.split() will use INF width
    we then check if the max line length is larger than width, and calc the change needed to fit
    For now will only work for width not height
    for width it will work when auto wrapped lines go outside of width bounds
 */
public class EasyLabel extends RenderableElement {
    public enum TextPositionRule{
        START,
        CENTER,
        END
    }
    private TextPositionRule textPositioningX = TextPositionRule.START;
    private TextPositionRule textPositioningY = TextPositionRule.START;
    private float textScale = 1;

    private boolean fitWidth = true;
    private boolean fitHeight = true;

    //size to use when not fitting to the text
    private int fixedWidth;
    private int fixedHeight;

    private int maxHeight;
    private boolean useMaxHeight = false;
    private int maxWidth;
    private boolean useMaxWidth = false;

    private boolean scaleToFit = false;

    private Component text = Component.empty();

    private Font font = Minecraft.getInstance().font;

    private int color = 0xFF000000;
    public EasyLabel(UIFrame frame) {
        super(frame);
        updateScale();
    }


    public int getTextX(FormattedCharSequence charSequence){
        if(textPositioningX == TextPositionRule.START) return 0;
        else if(textPositioningX == TextPositionRule.CENTER){
            return getWidth()/2- getWidth(charSequence)/2;
        }
        else{
            return getWidth()-getWidth(charSequence);
        }
    }
    public int getTextStartHeight(int lines){
        if(textPositioningY == TextPositionRule.START) return 0;
        else if(textPositioningY == TextPositionRule.CENTER){
            return (int) (getHeight()/2- lines*getLineHeight()/2);
        }
        else{
            return (int) (getHeight()-lines*getLineHeight());
        }
    }

    public boolean isScaleToFit(){return scaleToFit;}
    public void setScaleToFit(boolean state){scaleToFit=state;}
    /**
     * recalculates the text scale and the size of the label.
     * must be called whenever anything that affects the size of the text changes
     */
    public void updateScale(){
        if(font == null) return; //too early, will be run once the font is set
        batchTransform(()->{
            updateLayout();
            updateTextScale();
            updateLayout();
        });
    }
    private void updateLayout(){
        int width = fitWidth ? getTextWidth() : fixedWidth;
        if(useMaxWidth) width = Math.min(width,maxWidth);
        int height = fitHeight ? font.split(text,(int)(width/textScale)).size()*getLineHeight() : fixedHeight;
        if(useMaxHeight) height = Math.min(height,maxHeight);
        applyShape(width,height);
    }
    private int getTextWidth(){
        int width = 0;
        for(FormattedCharSequence line : font.split(text,Integer.MAX_VALUE)){
            width = Math.max(width,getWidth(line));
        }
        return width;
    }
    private void updateTextScale(){
        if(!isScaleToFit())return;
        Collection<FormattedCharSequence> lines = font.split(text,Integer.MAX_VALUE);
        int maxWidth = 0;
        for(FormattedCharSequence line:lines){
            if(font.width(line) > maxWidth) maxWidth = font.width(line);
        }

        if(maxWidth > getWidth()){
            textScale = (float) getWidth()/maxWidth;
        }
        if(!fitHeight && getLineHeight()*lines.size() > getHeight()){
            textScale = Math.min(textScale * (float) getHeight()/(getLineHeight()*lines.size()),textScale);
        }
    }

    public void setTextPositioningX(TextPositionRule textPositioningX) {
        this.textPositioningX = textPositioningX;
    }
    public void setTextPositioningY(TextPositionRule textPositioningY){
        this.textPositioningY=textPositioningY;
    }

    public void setFont(Font font){
        this.font = font;
        updateScale();
    }
    public Font getFont(){
        return this.font;
    }

    public void renderCharSequence(GuiGraphicsExtractor guiGraphics, FormattedCharSequence charSequence){
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(getTextX(charSequence),0);
        guiGraphics.pose().scale(textScale,textScale);
        guiGraphics.text(font,charSequence,0,0,color,false);
        guiGraphics.pose().popMatrix();

    }

    @Override
    public void tick(int mouseX, int mouseY, float partialTick) {
        super.tick(mouseX, mouseY, partialTick);
        if(getFont() == null) setFont(Minecraft.getInstance().font);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.pose().pushMatrix();
        //move to first line render position
        guiGraphics.pose().translate(0,getTextStartHeight(getLines().size()));

        for (FormattedCharSequence charSequence : getLines()){
            renderCharSequence(guiGraphics,charSequence);
            guiGraphics.pose().translate(0,getLineHeight());
        }


        guiGraphics.pose().popMatrix();


    }

    //======================== GETTERS ===========================
    public int getLineHeight(){
        return (int) (font.lineHeight*textScale);
    }
    public int getWidth(FormattedCharSequence charSequence){
        return (int) (font.width(charSequence)*textScale);
    }
    public Collection<FormattedCharSequence> getLines(){
        return font.split(text,(int)(getWidth()/textScale));
    }
    public int getTextColor(){return color;}
    //======================= SETTERS =======================

    public void setTextColor(int color){this.color = color;}
    public void setTextColor(ColorRGBA color){this.color = color.rgba();}

    @Override
    public void setHeight(int height) {
        fixedHeight = height;
        fitHeight = false;
        updateScale();
    }

    @Override
    public void setWidth(int width) {
        fixedWidth = width;
        fitWidth = false;
        updateScale();
    }

    @Override
    public void setShape(int width, int height) {
        fixedWidth = width;
        fixedHeight = height;
        fitWidth = false;
        fitHeight = false;
        updateScale();
    }

    public void setMaxHeight(int maxHeight) {
        this.maxHeight = maxHeight;
        useMaxHeight = true;
        updateScale();
    }

    public void setMaxWidth(int maxWidth) {
        this.maxWidth = maxWidth;
        useMaxWidth = true;
        updateScale();
    }

    public void setUseMaxHeight(boolean use){
        useMaxHeight=use;
        updateScale();
    }
    public void setUseMaxWidth(boolean use){
        useMaxWidth=use;
        updateScale();
    }

    public void setFitWidth(boolean fit){
        this.fitWidth = fit;
        updateScale();
    }
    public void setFitHeight(boolean fit){
        this.fitHeight =fit;
        updateScale();
    }
    public void setTextScale(float scale) {
        this.textScale = scale;
        updateScale();
    }

    public void setText(Component text) {
        this.text = text;
        updateScale();
    }
}
