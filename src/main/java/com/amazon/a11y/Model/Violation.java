package com.amazon.a11y.Model;

public record Violation(
    String nodeId,
    String ruleName,
    Severity severity,
    String message)
    {
        public Violation { //compact constructor do not need to pass the parameters...if you use parameters tp pass then inside constructor you have to write this.nodeId=nodeId
           if(severity==null)
           {
            throw new IllegalArgumentException("Severity cannot be null");
           }
        }
}
