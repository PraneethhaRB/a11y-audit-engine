package com.amazon.a11y.service;
import com.amazon.a11y.Model.*;
import com.amazon.a11y.exception.RuleExecutionException;
import com.amazon.a11y.rules.AccessibilityRule;
import java.util.*;
import java.util.stream.Collectors;

import javax.management.RuntimeErrorException;
public class AccessibilityAuditService {
private final List<AccessibilityRule> rules;
public AccessibilityAuditService(List<AccessibilityRule> passedRules) //whenever called with parameter of rules autocheck to throw exception if rules empty else it stores in rules private method
{
    if(passedRules==null || passedRules.isEmpty())
    {
        throw new IllegalArgumentException("Rules cannot be null", null);
    }
    rules = List.copyOf(passedRules);
}
public List<Violation> audit(List<AccessibilityNode> node)
{
    if(node == null)
    {
        throw new IllegalArgumentException("Node cannot be null");
    }
    AuditContext context= new AuditContext();
    return node.stream() // takes each UI element
    .flatMap(nodeSingle->rules.stream() //opens rule stream from nodeSingle :: current holds:node
    .map(rule->evaluateSafely(rule,nodeSingle,context,true)))//current holds:rule // evaluate each rule and put into optional box, here another thing r,context is gonna call evalue default inaccessibility rule and it is again calling normal evaluate(context) only
    .flatMap(Optional::stream) // unwrap the optional box and put into stream
    .toList();// put it all in list and return it
    
}
public Map<Severity, List<Violation>> auditBySeverity(List<AccessibilityNode> nodes)
{
    return audit(nodes).stream().collect(Collectors.groupingBy(Violation::severity));
}
public AuditReport generateReport(List<AccessibilityNode> nodes)
{
    if(nodes==null)
    {
        throw new IllegalArgumentException("Nodes cannot be null");
    }
    return generateReport(nodes,QualityGatePolicy.defaultPolicy());
}
public AuditReport generateReport(List<AccessibilityNode> nodes,QualityGatePolicy policy)
{
    if(nodes==null)
    {
        throw new IllegalArgumentException("Nodes cannot be null");
    }
    List<Violation> finalReport = audit(nodes);
    return AuditReport.from(nodes.size(), finalReport,policy); //for "return new AuditReport()" The new keyword tells Java: "Allocate memory and build a brand-new AuditReport object right now by calling its constructor directly."
}
public List<Violation> auditTree(AccessibilityNode root)
{
    if(root==null)
    {
        throw new IllegalArgumentException("Root node cannot be null");
    }
    return audit(flattenTree(root));
}
public AuditReport generateTreeReport(AccessibilityNode node)
{
    if(node==null)
    {
        throw new IllegalArgumentException("Root node cannot be null");
    }
    return generateReport(flattenTree(node),QualityGatePolicy.defaultPolicy());
}
public AuditReport generateTreeReport(AccessibilityNode node,QualityGatePolicy policy)
{
    if(node==null)
    {
        throw new IllegalArgumentException("Root node cannot be null");
    }
    List<AccessibilityNode> nodes = flattenTree(node);
    List<Violation> v = auditTree(node);
    return AuditReport.from(nodes.size(), v, policy);
}
private List<AccessibilityNode> flattenTree(AccessibilityNode root)
{
    List<AccessibilityNode> flattendNodes = new ArrayList<>();
    collectNode(root,flattendNodes);
    return flattendNodes;
}
private void collectNode(AccessibilityNode node,List<AccessibilityNode> flattendNodes) //this os dfs
{
flattendNodes.add(node);
for(AccessibilityNode everyChild : node.children())
{
    collectNode(everyChild, flattendNodes);
}
}
private Optional<Violation> evaluateSafely(AccessibilityRule rule,AccessibilityNode node,AuditContext context,boolean failFast )
{
    try{
        return rule.evaluate(node,context);
    }
    catch(RuntimeException e)
    {
        String ruleName = rule.getClass().getSimpleName();
        if(failFast)
        {
        throw new RuleExecutionException(ruleName, node.id(), e);
        }
        return Optional.of(new Violation(node.id(), ruleName, Severity.CRITICAL, "Rule execution error: " + e.getMessage()));

    }
}
public List<Violation> auditResilient(List<AccessibilityNode> nodes)
{
    if(nodes==null)
    {
        throw new IllegalArgumentException("Nodes cannot be null");
    }
    AuditContext context= new AuditContext();
    return nodes.stream().flatMap(node->rules.stream().map(rule->evaluateSafely(rule,node,context,false))).flatMap(Optional::stream).toList();
}

}
