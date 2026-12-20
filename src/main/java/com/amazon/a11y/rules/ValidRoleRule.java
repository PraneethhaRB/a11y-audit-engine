package com.amazon.a11y.rules;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.print.attribute.standard.Severity;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.Model.*;

public class ValidRoleRule implements AccessibilityRule{
    private Set<String> validRules;

    public ValidRoleRule(Set<String> passedRuleParameters)
    {
        if(passedRuleParameters==null || passedRuleParameters.isEmpty())
        {
            throw new IllegalArgumentException("null or empty valid roles are not allowed");
        }
       validRules = passedRuleParameters.stream().map(role->role.trim().toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());
    }
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node)
    {
        if(node.role()==null || node.role().isBlank())
        {
            return Optional.of(new Violation(node.id(), "ValidRoleRule", com.amazon.a11y.Model.Severity.CRITICAL, "Accessibility node must specify a non-blank semantic role"));

        }
        String normalisedRule = node.role().trim().toLowerCase(Locale.ROOT);
        if(!validRules.contains(normalisedRule))
        {
            return Optional.of(new Violation(node.id(), "ValidRoleRule", com.amazon.a11y.Model.Severity.CRITICAL, "Accessibility node must specify a valid semantic role"));
        }
        return Optional.empty();
    }
    
}
