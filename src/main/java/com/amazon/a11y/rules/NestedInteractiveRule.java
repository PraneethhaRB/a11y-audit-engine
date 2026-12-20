package com.amazon.a11y.rules;
import java.util.Optional;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;
public class NestedInteractiveRule implements AccessibilityRule {
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode parent)
    {
        if(!parent.interactive())
            return Optional.empty();
        Optional<AccessibilityNode> nestedChild = findInteractiveChild(parent);
        if(nestedChild.isPresent())
        {
            return Optional.of(new Violation(parent.id(),
            "NestedInteractiveRule",
            Severity.CRITICAL,
            "Interactive node '" + parent.id() + "' contains nested interactive element '"
                    + nestedChild.get().id() + "'"));
        }
        return Optional.empty();
    }
    private Optional<AccessibilityNode> findInteractiveChild(AccessibilityNode root)
    {
        for(AccessibilityNode child:root.children())
        {
            if(child.interactive())
            {
                return Optional.of(child);
            }
            Optional<AccessibilityNode> childofChild = findInteractiveChild(child);
            if(childofChild.isPresent())
            {
                return childofChild;
            }
        }
        return Optional.empty();
    }
}
