package com.amazon.a11y.rules;

import java.util.Optional;

import com.amazon.a11y.Model.Violation;
import com.amazon.a11y.Model.*;

public class TouchTargetSizeRule implements AccessibilityRule{
    private final int minSizeDp;
    public TouchTargetSizeRule(int passedMinSizedp)
    {
        if(passedMinSizedp<=0)
        {
            throw new IllegalArgumentException("null or negative minSizeDp is not allowed");

        }
        this.minSizeDp=passedMinSizedp;
    }
    @Override 
    public Optional<Violation> evaluate(AccessibilityNode node)
    {
       
        
        if(node.interactive() && ( node.heightDp() < minSizeDp || node.widthDp()< minSizeDp ))
        {
            return Optional.of(new Violation(
                node.id(),
                "Touch Target Size Rule",
                Severity.WARNING,
                "Interactive element must have a minimum size of"+ minSizeDp
            ));
        }
        return Optional.empty();
    }

}
