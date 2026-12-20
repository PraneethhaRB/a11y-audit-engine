package com.amazon.a11y.rules;

import java.util.Optional;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Platform;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;

public class VegaDpadFocusRule implements AccessibilityRule{
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node)
    {
        if(node.platform()!=Platform.VEGA_RN)
        {
           return Optional.empty();
        }
        if(("true".equalsIgnoreCase(node.props().get("focusTrap")))&&!"true".equalsIgnoreCase(node.props().get("hasEscapeAction")))
        {
            return Optional.of(new Violation(node.id(), "VegaDpadFocusRule",
                    Severity.CRITICAL,
                    "Vega OS component '" + node.id() + "' creates a D-Pad focus trap without an escape action"));
        }
        if(!node.interactive())
        {
return Optional.empty();
        }
        if("false".equalsIgnoreCase(node.props().get("focusable")))
        {
            return Optional.of(new Violation(node.id(),
            "VegaDpadFocusRule",
            Severity.CRITICAL,
            "Interactive Vega OS control '" + node.id() + "' has focusable=false and cannot be reached via D-Pad"));
        }
        if(!"true".equalsIgnoreCase(node.props().get("hasFocusRing")))
        {
            return Optional.of(new Violation(
                node.id(),
                "VegaDpadFocusRule",
                Severity.WARNING,
                "Interactive Vega OS control '" + node.id() + "' lacks a visible focus ring (hasFocusRing=true)"
        ));
        }
        return Optional.empty();
    }
}
