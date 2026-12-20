package com.amazon.a11y.adapter;

import java.util.List;

public record IosRawNode(String identifier,
        String accessibilityTrait,
        String accessibilityLabel,
        boolean isInteractive,
        int widthPt,
        int heightPt,
        List<IosRawNode> subviews) {
    public IosRawNode
    {
        subviews = subviews ==null ? List.of(): List.copyOf(subviews);
    }
}
