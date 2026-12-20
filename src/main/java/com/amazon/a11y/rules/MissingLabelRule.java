package com.amazon.a11y.rules;

import java.util.Optional;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;

public class MissingLabelRule implements AccessibilityRule {
    @Override
    public Optional<Violation>  evaluate(AccessibilityNode node) {
        if(node.interactive() && (node.label() ==null || node.label().isBlank()) )
        {
            return Optional.of(new Violation(
                node.id(),
                "Missing Label Rule",
                Severity.CRITICAL,
                "Interactive element must have a non-blank accessibility label"

            ));
        }
        return Optional.empty();
        // Implementation of the rule logic
    }
}
