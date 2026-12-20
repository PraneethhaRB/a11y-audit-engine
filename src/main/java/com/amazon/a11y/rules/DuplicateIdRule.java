package com.amazon.a11y.rules;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.AuditContext;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;

public class DuplicateIdRule implements AccessibilityRule{
   
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node)
    {
        return Optional.empty();
    }
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node,AuditContext context)
    {
        if(!context.registerNodeId(node.id()))
        {
            return Optional.of(new Violation(node.id(),
                    "DuplicateIdRule",
                    Severity.CRITICAL,
                    "Duplicate node id '" + node.id() + "' found on the same screen"));
        }
        return Optional.empty();
    }
}
