package com.amazon.a11y.rules;
import java.util.Map;
import java.util.Optional;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Platform;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;
public class PlatformTouchTargetRule implements AccessibilityRule {
private Map<Platform,Integer> requiredMinimum;
public PlatformTouchTargetRule()
{
    // here this() does something very good which is that basically it allows us to call the other constructor with a default map of required minimum sizes for each platform. This is a good design because it allows us to have a default behavior while still allowing for customization if needed, if in case i have to add another private variable i need not initialize it here ill just initialise it on constructor B
   this(Map.of(Platform.ANDROID,48,
        Platform.IOS,44,
        Platform.VEGA_RN,64
    ));
}
public PlatformTouchTargetRule(Map<Platform,Integer> passedReqMin)
{
    if(passedReqMin == null || passedReqMin.isEmpty())
    {
        throw new IllegalArgumentException("null or empty requiredMinimum is not allowed");
    }
    requiredMinimum = Map.copyOf(passedReqMin);
}
@Override 
public Optional<Violation> evaluate(AccessibilityNode node)
{
    if(!node.interactive())
    {
        return Optional.empty();
    }
 int reqMin = requiredMinimum.getOrDefault(node.platform(),48);
    if(node.heightDp() < reqMin || node.widthDp()<reqMin)
    {
        return Optional.of(new Violation(node.id(), "PlatformTouchTargetRule", Severity.WARNING, "The required min for the platform:" + node.platform() + " is "+ reqMin + "but the height of this node is "+node.heightDp()+" and the width is "+node.widthDp()));
    }
    return Optional.empty();
}
}
