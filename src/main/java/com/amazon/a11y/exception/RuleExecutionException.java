package com.amazon.a11y.exception;



public class RuleExecutionException extends RuntimeException{
    private final String ruleName;
    private final String nodeId;
    public RuleExecutionException(String ruleName, String nodeId,Throwable cause)
{
    super("Rule: '"+ruleName+"' failed while evaluating node '"+"'"+nodeId, cause); // it passes these details to runtimeexception's fields which are these (message,cause) 
    this.ruleName=ruleName;
    this.nodeId=nodeId;

}
public String getRuleName()
{
    return ruleName;
}
public String getNodeId()
{
    return nodeId;
}
}
