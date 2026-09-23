package net.lucent.easygui.gui.layout.v2;

import net.lucent.easygui.gui.RenderableElement;
import net.lucent.easygui.gui.layout.positioning.rules.IPositioningRule;

public interface PositioningRule {
    /**
     *
     * @param rawValue  value transformed using PositioningRule.START
     * @param contextSize the width/height or some size of the context for this rule
     * @return the value after being transformed by PositioningRule
     */
    default int getValue(int rawValue, int contextSize){
        return rawValue;
    }

    /**
     *
     * @param value an int that has already been transformed according to the Positioning rule
     * @param contextSize the width/height or some size of the context for this rule
     * @return the raw value needed for the transform
     */
    default int getRawValue(int value, int contextSize){
        return value;
    }

    PositioningRule START = new PositioningRule() {};
    //center assumes positive -> and negative <- from center. aka same direction as start
    PositioningRule CENTER = new PositioningRule() {

        @Override
        public int getValue(int rawValue, int contextSize) {
            return rawValue-contextSize/2;
        }

        @Override
        public int getRawValue(int value, int contextSize) {
            return contextSize/2+value;
        }
    };
    //assumes positive is <- and negative is ->. aka opposite direction of start
    PositioningRule END = new PositioningRule() {
        @Override
        public int getValue(int rawValue, int contextSize) {
            return contextSize-rawValue;
        }

        @Override
        public int getRawValue(int value, int contextSize) {
            return contextSize-value;
        }
    };


}
