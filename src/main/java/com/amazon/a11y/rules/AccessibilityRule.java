package com.amazon.a11y.rules;
import com.amazon.a11y.Model.*;
import java.util.Optional;
public interface AccessibilityRule {
    public Optional<Violation> evaluate(AccessibilityNode node); //every class implememtning must run this
    default public Optional<Violation> evaluate(AccessibilityNode node,AuditContext context) //this is optional can run or cannot run
    {
        return evaluate(node);
    }
}
