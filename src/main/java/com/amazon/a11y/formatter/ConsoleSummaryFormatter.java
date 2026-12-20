package com.amazon.a11y.formatter;

import com.amazon.a11y.Model.AuditReport;
import com.amazon.a11y.Model.Violation;

public class ConsoleSummaryFormatter implements ReportFormatter {
    @Override 
   public String format(AuditReport report)
    {
        if(report==null)
        {
            throw new IllegalArgumentException("AuditReport cannot be null");
        }
        StringBuilder forAppend = new StringBuilder();//When you modify a regular String (e.g., str = str + "a"), Java creates a brand-new String object in memory and discards the old one. so we use string buildren instead of creating multiple objects
        forAppend.append("=== Accessibility Audit Summary ===\n");
        forAppend.append("Status: ").append(report.passed() ? "PASSED":"FAILED").append("\n");
        forAppend.append("Nodes Audited: ").append(report.totalNodesAudited()).append("\n");
        forAppend.append("Critical: ").append(report.criticalCount()).append(" | Warnings: ").append(report.warningCount()).append("\n");
        if(report.violations().isEmpty())
        {
            forAppend.append("No violations found.\n");
            return forAppend.toString(); //toString • Converts the final StringBuilder back into a standard String.

        }
        forAppend.append("Violations:\n");
        for(Violation v:report.violations())
        {
            forAppend.append(String.format("  [%s] %s on node '%s' - %s%n",v.severity(),v.ruleName(),v.nodeId(),v.message())); //the %s all of those are template String.format() Works like a fill-in-the-blanks template wherever %s is there over ther the variables are filled
        }
        return forAppend.toString();
    }
}
