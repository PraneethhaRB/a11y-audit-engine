package com.amazon.a11y.adapter;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Platform;

import java.util.*;
public class AndroidNodeAdapter implements NodeAdapter<AndroidRawNode> {
    @Override 
    public AccessibilityNode adapt(AndroidRawNode raw)
    {
        if(raw==null)
        {
            throw new IllegalArgumentException("rawNode cannot be null");
        }
        float effectiveDensity = raw.density() <= 0 ? 1.0f : raw.density(); //1.0f means float because default 1.0 is taken as double 
        int widthDp = Math.round(raw.widthPx() / effectiveDensity);
        int heightDp = Math.round(raw.heightPx() / effectiveDensity);
        List<AccessibilityNode> adapted = raw.children().stream().map(this::adapt).toList(); //.map basically helps in function calling of each ui element
        return new AccessibilityNode(raw.resourceId(), Platform.ANDROID, mapClassNameToRole(raw.className()), raw.contentDescription(), raw.clickable(), widthDp, heightDp,adapted,Map.of());
     }
     public String mapClassNameToRole(String classname)
     {
        if(classname==null || classname.isBlank())
        {
            return "container";
        }
        //the classname contains package name and all that so we can use .cotnains;
        String classLower = classname.toLowerCase();
        if(classLower.contains("imageview")) return "image";
        if (classLower.contains("switch")) return "switch";
        if (classLower.contains("textview")) return "header";
        if(classLower.contains("button")) return "button";
        return "container";
     }
}
