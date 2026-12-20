package com.amazon.a11y.formatter;

import com.amazon.a11y.Model.AuditReport;

public interface ReportFormatter {
    String format(AuditReport report);
}
