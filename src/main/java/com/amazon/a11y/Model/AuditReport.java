package com.amazon.a11y.Model;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
public record AuditReport(
    int totalNodesAudited,
    List<Violation> violations,
    Map<Severity,Long> severityCounts,
    Map<String,Long> ruleCounts,
    Boolean passed
) {
public AuditReport
{
    if(totalNodesAudited<0)
    {
        throw new IllegalArgumentException("totalNodesAudited cannot be negative");
    }
    violations = violations == null ? List.of() : List.copyOf(violations);
    severityCounts = severityCounts == null? Map.of() : Map.copyOf(severityCounts);
    ruleCounts = ruleCounts ==null ? Map.of(): Map.copyOf(ruleCounts);
}

public static AuditReport from(int totalNodesAudited,List<Violation> violations,QualityGatePolicy policy) //it is just a naming convention Java developers use for static factory methods that build an object from other data.
{
List<Violation> safeViolations = violations==null ? List.of():List.copyOf(violations);
QualityGatePolicy activePolicy= policy==null? QualityGatePolicy.defaultPolicy():policy;
Map<Severity,Long> bySeverity = safeViolations.stream().collect(Collectors.groupingBy(v->v.severity(),Collectors.counting()));                       //.colllect basically is used to pack into single container,Collectors.counting() states that he downstream collector that processes everything that lands inside that bucket—here, reducing the bucket's items down to a single Long count.
Map<String,Long> byRule = safeViolations.stream().collect(Collectors.groupingBy(v->v.ruleName(),Collectors.counting()));
long critical = bySeverity.getOrDefault(Severity.CRITICAL, 0L);
long warning = bySeverity.getOrDefault(Severity.WARNING, 0L);
boolean passed = activePolicy.evaluate(critical, warning);
return new AuditReport(totalNodesAudited, safeViolations, bySeverity, byRule, passed);
}
public long criticalCount()
{
    // return violations.stream().filter(x->x.severity()==Severity.CRITICAL).count(); //previous method
    return severityCounts.getOrDefault(Severity.CRITICAL, 0L);
}
public long warningCount()
{
    // return violations.stream().filter(y->y.severity()==Severity.WARNING).count(); //previous method
    return severityCounts.getOrDefault(Severity.WARNING, 0L);
}

}
