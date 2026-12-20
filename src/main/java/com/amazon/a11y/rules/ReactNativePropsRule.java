package com.amazon.a11y.rules;

import java.util.Optional;
import java.util.Set;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.Platform;
import com.amazon.a11y.Model.Violation;
import com.amazon.a11y.Model.Severity;

public class ReactNativePropsRule implements AccessibilityRule{
    private static final Set<String> STATEFUL = Set.of("switch","checkbox","radio"); //one shared copy for whole class if we use private final it creates new copies for every object of this class
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node)
    {
        if(node.platform()!=Platform.REACT_NATIVE && node.platform()!=Platform.VEGA_RN)
        {
            return Optional.empty();
        }
        if("false".equalsIgnoreCase(node.props().get("accessible")) && node.interactive())
        {
            return Optional.of(new Violation(node.id(), "ReactNativePropsRule", Severity.CRITICAL, "Interactive React Native element '" + node.id() + "' has accessible=false"));
        }
        //toggle possible roles require accessibilityState
        String normalizedRole = node.role() == null ? "":node.role().trim().toLowerCase();
        if(STATEFUL.contains(normalizedRole) && !node.props().containsKey("accessibilityState"))
        {
            return Optional.of(new Violation(node.id(),
            "ReactNativePropsRule",
            Severity.WARNING,
            "Role '" + normalizedRole + "' on '" + node.id() + "' requires accessibilityState"));
        }
        //accessability hint and label should not be same
        if(node.props().containsKey("accessibilityHint"))
        {
        String hint = node.props().get("accessibilityHint");
        if(hint.trim()!=null && node.label()!=null && hint.trim().equalsIgnoreCase(node.label().trim()))
        {
            return Optional.of(new Violation(
                node.id(),
                "ReactNativePropsRule",
                Severity.WARNING,
                "accessibilityHint on '" + node.id() + "' duplicates label '" + node.label() + "'"
        ));
        }
    }
        return Optional.empty();
    }
}
