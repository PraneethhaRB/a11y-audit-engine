package com.amazon.a11y.formatter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.amazon.a11y.Model.AuditReport;
import com.amazon.a11y.Model.Severity;
import com.amazon.a11y.Model.Violation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

//A SARIF log is a standard JSON file that stores bug, style, and security findings from code-checking tools in one shared format
public class SarifReportFormatter implements ReportFormatter {
    private static final String SARIF_VERSION = "2.1.0";
    private static final String SARIF_SCHEMA =
            "https://raw.githubusercontent.com/oasis-tcs/sarif-spec/main/sarif-2.1/schema/sarif-schema-2.1.0.json";

    private final ObjectMapper objectMapper; //ObjectMapper is a translator that converts back and forth between Java objects and JSON text.
    public SarifReportFormatter()
    {
        this.objectMapper = new ObjectMapper();
    }
    @Override 
    public String format(AuditReport report)
    {
        List<Map<String, Object>> results = report.violations().stream().map(v->toSarifResult(v)).toList(); //Object is parent class of all classes;
        Map<String, Object> driver = new LinkedHashMap<>();
        driver.put("name", "a11y-audit-engine");
        driver.put("version", "1.0.0");
        Map<String, Object> run = new LinkedHashMap<>();
        run.put("tool", Map.of("driver", driver));
        run.put("results", results);
        Map<String, Object> sarifLog = new LinkedHashMap<>();
        sarifLog.put("$schema", SARIF_SCHEMA);
        sarifLog.put("version", SARIF_VERSION);
        sarifLog.put("runs", List.of(run));
        try{
return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(sarifLog);
        }
        catch(JsonProcessingException e)
        {
            throw new IllegalStateException("Failed to serialize SARIF report", e);
        }
    }
    private Map<String,Object> toSarifResult(Violation v)
    {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("ruleId",v.ruleName());
        result.put("level",mapSeverityToSarifLevel(v.severity()));
        result.put("message", Map.of("text", "[" + v.nodeId() + "] " + v.message()));
        return result;
    }
    private String mapSeverityToSarifLevel(Severity severity)
    {
        return switch (severity){
        case CRITICAL -> "error";
        case WARNING -> "warning";
        default ->"note";};
    }

}
