package net.lucent.easygui.gui.events;

import net.lucent.easygui.gui.RenderableElement;

import java.util.ArrayList;
import java.util.List;

public class EventHelper {

    //creates a direct path from target element too root;
    public static List<RenderableElement> createEventPath(RenderableElement element){
        List<RenderableElement> path = new ArrayList<>();
        RenderableElement currentElement = element;
        while (currentElement != null) {
            path.addFirst(currentElement);
            currentElement = currentElement.getParent();
        }
        return path;
    }

    /**
     * @return the element itself or its closest ancestor that listens to this event, or null if there is none
     */
    public static RenderableElement getClosestListener(RenderableElement element,String event){
        RenderableElement currentElement = element;
        while(currentElement != null){
            if(!currentElement.getCaptureListeners(event).isEmpty() || !currentElement.getBubbleListeners(event).isEmpty()) return currentElement;
            currentElement = currentElement.getParent();
        }
        return null;
    }

    public static List<RenderableElement> getAllElements(RenderableElement startElement){
        if(startElement == null) return List.of();

        ArrayList<RenderableElement> finalList = new ArrayList<>();
        ArrayList<RenderableElement> notExplored = new ArrayList<>();
        notExplored.add(startElement);

        while(!notExplored.isEmpty()){
            RenderableElement element = notExplored.removeFirst();
            notExplored.addAll(element.getChildren());
            finalList.add(element);
        }
        return finalList;

    }
}
