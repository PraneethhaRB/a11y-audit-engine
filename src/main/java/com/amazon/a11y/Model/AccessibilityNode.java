package com.amazon.a11y.Model;

import java.util.List;
import java.util.Map;

public record AccessibilityNode(
    String id,
    Platform platform,
    String role,
    String label,
    boolean interactive,
    int widthDp,
    int heightDp,
    List<AccessibilityNode> children,
    Map<String,String> props
) { //for ones with all 9 parameter
    public AccessibilityNode {
    if(id== null || id.isBlank())
    {
        throw new IllegalArgumentException("id cannot be null");
    }
    if(platform==null)
    {
        throw new IllegalArgumentException("platform cannot be null");
    }
    children = children == null ? List.of(): List.copyOf(children); //this is actually an added change which is that when we use this on a realistic application the elements are gonna be nested that is a accessibilitynode might contain several nested children nodes 
   props= props == null? Map.of(): Map.copyOf(props);

}
public AccessibilityNode(String id, Platform platform, String role, String label, boolean interactive, int widthDp, int heightDp,List<AccessibilityNode> children) { //for ones with children but no props
    this(id, platform, role, label, interactive, widthDp, heightDp, children,Map.of());
}
    public AccessibilityNode(String id, Platform platform, String role, String label, boolean interactive, int widthDp, int heightDp) { //only 7 parameters no children and props
        this(id, platform, role, label, interactive, widthDp, heightDp, List.of(),Map.of());
    }
} 
