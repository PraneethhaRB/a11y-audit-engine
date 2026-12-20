package com.amazon.a11y.adapter;
import com.amazon.a11y.Model.AccessibilityNode;
public interface NodeAdapter<T> { //here T(Generic Type Parameter) is a placeholder for any raw input type. Whoever implements this interface gets to decide what T
AccessibilityNode adapt(T rawNode);
    
} 
