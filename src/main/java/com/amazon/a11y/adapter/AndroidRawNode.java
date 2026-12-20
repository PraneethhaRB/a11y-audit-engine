package com.amazon.a11y.adapter;

import java.util.List;
//represent raw node parsed from ui 
public record AndroidRawNode(    String resourceId,
    String className,
    String contentDescription,
    boolean clickable,
    int widthPx,
    int heightPx,
    float density,
    List<AndroidRawNode> children) {

public AndroidRawNode
{
    children= children ==null? List.of():List.copyOf(children);
}
}
