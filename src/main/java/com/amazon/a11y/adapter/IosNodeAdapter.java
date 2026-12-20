package com.amazon.a11y.adapter;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Platform;

import java.util.List;
import java.util.Map;
public class IosNodeAdapter implements NodeAdapter<IosRawNode> {
    @Override 
    public AccessibilityNode adapt(IosRawNode raw)
    {
        if(raw==null)
        {
            throw new IllegalArgumentException("Raw node cannot be null");
        }
        List<AccessibilityNode> adaptedSubviews = raw.subviews().stream().map(this::adapt).toList();
        return new AccessibilityNode(raw.identifier(), Platform.IOS, mapTraitToRole(raw.accessibilityTrait()), raw.accessibilityLabel(), raw.isInteractive(), raw.widthPt(), raw.heightPt(),adaptedSubviews,Map.of());
    }
    private String mapTraitToRole(String trait)
    {
        if(trait==null||trait.isBlank())
        {
            return "container";
        }
        String low = trait.trim().toLowerCase();
        if(low.equals("togglebutton")) //no package name is included in the trait unlike android
            return "switch";
        if(low.equals("statictext"))
            return "header";
        return low;

    }
}
