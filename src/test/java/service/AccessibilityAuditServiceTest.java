package service;
import com.amazon.a11y.Model.*;
import com.amazon.a11y.adapter.AndroidNodeAdapter;
import com.amazon.a11y.adapter.AndroidRawNode;
import com.amazon.a11y.adapter.IosNodeAdapter;
import com.amazon.a11y.adapter.IosRawNode;
import com.amazon.a11y.rules.*;
import com.amazon.a11y.service.AccessibilityAuditService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.amazon.a11y.exception.RuleExecutionException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.platform.engine.reporting.ReportEntry;

import com.amazon.a11y.exception.TreeParseException;
import com.amazon.a11y.formatter.ConsoleSummaryFormatter;
import com.amazon.a11y.formatter.ReportFormatter;
import com.amazon.a11y.formatter.SarifReportFormatter;
import com.amazon.a11y.parser.JsonTreeParser;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
public class AccessibilityAuditServiceTest {
    private AccessibilityAuditService obj; 
    @BeforeEach 
    void setUp(
    )
    {
        obj = new AccessibilityAuditService(List.of(new MissingLabelRule(),new PlatformTouchTargetRule(),new ValidRoleRule(Set.of("button", "image", "link", "header","container","switch","modal")),new DuplicateIdRule(),new NestedInteractiveRule(),new ReactNativePropsRule(),new VegaDpadFocusRule()));
    }
@Test 
void validButtonHasNoViolations( )
{

AccessibilityNode button = new AccessibilityNode("btn-1", Platform.ANDROID, "button", "play", true, 64, 48);
List<Violation> report = obj.audit(List.of(button));
assertTrue(report.isEmpty());
}

@Test 
void interactiveButtonWithMissingLabelHasViolation()
{
AccessibilityNode unlabelledButton = new AccessibilityNode("btn-2", Platform.ANDROID, "button", " ", true, 56, 56);
List<Violation> report = obj.audit(List.of(unlabelledButton));
assertEquals(1, report.size());
assertEquals("Missing Label Rule", report.get(0).ruleName());
}
@Test 
void decorativeWithNoLabelHasNoViolations()
{
    AccessibilityNode decorative = new AccessibilityNode("img-1", Platform.IOS, "image", null, false, 24, 24);
    List<Violation> report = obj.audit(List.of(decorative));
    assertTrue(report.isEmpty());
}
@Test 
void smallElementTouchTargetViolation()
{
    AccessibilityNode small = new AccessibilityNode("icon-1", Platform.ANDROID, "button", "Settings", true, 32, 32);
    List<Violation> report = obj.audit(List.of(small));
    assertEquals(1,report.size());
    assertEquals("PlatformTouchTargetRule", report.get(0).ruleName());
}
@Test 
void blankNodeIdThrowsIllegalArgumentException()
{
assertThrows(IllegalArgumentException.class, ()-> new AccessibilityNode("", Platform.VEGA_RN, "button", "OK", true, 48, 48));  //.class is a metaobject because you cant pass illegalarguemt as parameter because it is like data type so we add.class tp it and ()-> is lamba expression because we need the test to execute if we dont pass it like this iside paramreter it will already fail before coming to test itself
}
@Test 
void SeverityCheck()
{
AccessibilityNode buttonMissingLabel = new AccessibilityNode("button-Severity1", Platform.IOS, "button", null, true, 88, 88);
AccessibilityNode buttonSmall = new AccessibilityNode("button-Severity2", Platform.ANDROID, "button", "submit", true, 32, 32);
Map<Severity,List<Violation>> resultSeverity = obj.auditBySeverity(List.of(buttonMissingLabel,buttonSmall));
assertEquals(1,resultSeverity.get(Severity.CRITICAL).size());
assertEquals(1,resultSeverity.get(Severity.WARNING).size());
}
@Test
void PlatformTouchTargetRuleTest()
{
    AccessibilityNode buttonPlatform1 = new AccessibilityNode("ios-btn", Platform.IOS, "button", "Play", true, 45, 45);
    AccessibilityNode buttonPlatform2 =new AccessibilityNode("and-btn", Platform.ANDROID, "button", "Play", true, 45, 45);
    AuditReport report = obj.generateReport(List.of(buttonPlatform1,buttonPlatform2));
    assertEquals(2, report.totalNodesAudited());
    assertEquals(1, report.warningCount());
    assertEquals(0, report.criticalCount());
    assertTrue(report.passed());
    assertEquals("and-btn",report.violations().get(0).nodeId()); //we are getting the violation from the model auditReport and then the index 0 and its id because that will give the id
}
@Test 
void treeTest()
{
    AccessibilityNode validButton = new AccessibilityNode("btn-valid", Platform.ANDROID, "button", "Submit", true, 48, 48, List.of());
    AccessibilityNode smallAndroidButton = new AccessibilityNode("btn-small", Platform.ANDROID, "button", "Edit", true, 32, 32, List.of());
    AccessibilityNode parent = new AccessibilityNode("screen-root", Platform.ANDROID, "container", "", false, 360, 800,List.of(validButton,smallAndroidButton));
    AuditReport TreeReport= obj.generateTreeReport(parent);
    assertEquals(3, TreeReport.totalNodesAudited());
    assertEquals(1, TreeReport.warningCount());

}
@Test 
void nestedInteractiveButtonInsideClickableCardFails()
{
    AccessibilityNode playBtn = new AccessibilityNode("play-btn", Platform.VEGA_RN, "button", "Play", true, 64, 64,List.of(),Map.of("hasFocusRing", "true"));
    AccessibilityNode movieCard = new AccessibilityNode("movie-card", Platform.VEGA_RN, "button", "Inception", true, 300, 200,List.of(playBtn),Map.of("hasFocusRing", "true"));
    List<Violation> violations = obj.auditTree(movieCard); 
    assertEquals(1,violations.size());
    assertEquals("NestedInteractiveRule", (violations.get(0)).ruleName());
    assertEquals("movie-card", violations.get(0).nodeId());
    assertEquals(Severity.CRITICAL,violations.get(0).severity());

}
@Test 
void deeplyNestedInteractiveGrandchildInsideClickableCardFails()
{
    AccessibilityNode playBtn = new AccessibilityNode("play-btn", Platform.ANDROID, "button", "Play", true, 48, 48);
    AccessibilityNode wrapper = new AccessibilityNode(
        "wrapper-box", Platform.ANDROID, "container", "interactiveChildren", false, 200, 150, List.of(playBtn)
);
AccessibilityNode movieCard = new AccessibilityNode(
        "movie-card", Platform.ANDROID, "button", "Inception", true, 300, 200, List.of(wrapper)
);
List<Violation> violations = obj.auditTree(movieCard);
assertEquals(1,violations.size());
assertEquals("NestedInteractiveRule", violations.get(0).ruleName());
assertEquals("movie-card", violations.get(0).nodeId());
}
@Test 
void duplicateIdsOnSameScreenTriggersCriticalViolation()
{
    AccessibilityNode card1 = new AccessibilityNode("movie-card", Platform.VEGA_RN, "button", "Movie A", true, 80, 80,List.of(),Map.of("hasFocusRing", "true"));
    AccessibilityNode card2 = new AccessibilityNode("movie-card", Platform.VEGA_RN, "button", "Movie B", true, 80, 80,List.of(),Map.of("hasFocusRing", "true"));
    AccessibilityNode screen = new AccessibilityNode(
            "home-screen", Platform.VEGA_RN, "container", "screen", false, 1920, 1080, List.of(card1, card2)
    );

    List<Violation> violations = obj.auditTree(screen);
    assertEquals(1, violations.size());
    assertEquals("DuplicateIdRule",violations.get(0).ruleName());
    assertEquals("movie-card",violations.get(0).nodeId());
    assertEquals(Severity.CRITICAL, violations.get(0).severity());
    

}

@Test
void sameIdAcrossTwoSeparateScreenAuditsDoesNotLeakState() {
    AccessibilityNode screenA = new AccessibilityNode("movie-card", Platform.IOS, "button", "Movie A", true, 60, 60);
    AccessibilityNode screenB = new AccessibilityNode("movie-card", Platform.IOS, "button", "Movie B", true, 60, 60);
    assertTrue(obj.auditTree(screenA).isEmpty());
    assertTrue(obj.auditTree(screenB).isEmpty());
}
@Test 
void reactNativeInteractiveElementWithAccessibleFalseFails() {
AccessibilityNode hiddenButton = new AccessibilityNode(
    "rn-btn-1",
    Platform.REACT_NATIVE,
    "button",
    "Checkout",
    true,
    64,
    48,
    List.of(),
    Map.of("accessible", "false")
);
List<Violation> violations = obj.audit(List.of(hiddenButton));
assertEquals(1, violations.size());
assertEquals("ReactNativePropsRule", violations.get(0).ruleName());
assertEquals(Severity.CRITICAL, violations.get(0).severity());
}
@Test 
void reactNativeSwitchRequiresAccessibilityState() {
    AccessibilityNode brokenSwitch = new AccessibilityNode(
            "rn-switch-1",
            Platform.VEGA_RN,
            "switch",
            "Autoplay",
            true,
            64,
            64,
            List.of(),
            Map.of("hasFocusRing", "true")
    );
    List<Violation> violations= obj.audit(List.of(brokenSwitch));
    assertEquals(1, violations.size());
    assertEquals("ReactNativePropsRule", violations.get(0).ruleName());
    assertEquals(Severity.WARNING, violations.get(0).severity());
    AccessibilityNode validSwitch = new AccessibilityNode(
        "rn-switch-2",
        Platform.VEGA_RN,
        "switch",
        "Autoplay",
        true,
        64,
        64,
        List.of(),
        Map.of("accessibilityState", "checked:true","hasFocusRing", "true")
);
assertTrue(obj.audit(List.of(validSwitch)).isEmpty());
}
@Test 
void reactNativeHintDuplicatingLabelTriggersWarning() {
    AccessibilityNode parrotingButton = new AccessibilityNode(
            "rn-btn-2",
            Platform.REACT_NATIVE,
            "button",
            "Play",
            true,
            64,
            48,
            List.of(),
            Map.of("accessibilityHint", "  play ")
    );
    List<Violation> violations = obj.audit(List.of(parrotingButton));
    assertEquals(1, violations.size());
    assertEquals("ReactNativePropsRule", violations.get(0).ruleName());
    assertEquals(Severity.WARNING, violations.get(0).severity());
}
@ParameterizedTest 
@CsvSource ({
    "ANDROID, 48, 48, true",
    "ANDROID, 47, 48, false",
    "IOS, 44, 44, true",
    "IOS, 43, 44, false",
    "VEGA_RN, 64, 64, true",
    "VEGA_RN, 63, 64, false"
})
void platformTouchTargetThresholdsParameterized(Platform platform,int width,int height,boolean expectedValid)
{
    AccessibilityNode button = new AccessibilityNode("btn-param", platform, "button", "Confirm", true, width, height,List.of(),Map.of("hasFocusRing", "true"));
    List<Violation> violations = obj.audit(List.of(button));
    assertEquals(expectedValid, violations.isEmpty());
}
@Test
void brokenRuleThrowsRuleExecutionExceptionInStrictMode()
{
    AccessibilityRule crashingRule = node-> {
        throw new NullPointerException("Simulated rule bug");
    };
    AccessibilityAuditService strictService= new AccessibilityAuditService(List.of(crashingRule));
    AccessibilityNode button = new AccessibilityNode("btn-crash", Platform.ANDROID, "button", "Play", true, 48, 48);
    RuleExecutionException ex = assertThrows(RuleExecutionException.class,()-> strictService.audit(List.of(button))); //()-> this one is used so that after assertThrows is read by java only the audit method works else audit will work first and throw error
    assertEquals("btn-crash",ex.getNodeId());
}
@Test
void resilientAuditIsolatesBrokenRuleAndStillRunsHealthyRules()
{
    AccessibilityRule wantedCrash = node->{
        throw new RuntimeException("blastRah");
    };
    AccessibilityAuditService object = new AccessibilityAuditService(List.of(wantedCrash,new MissingLabelRule()));
    AccessibilityNode unlabelledBtn = new AccessibilityNode("btn-broken", Platform.ANDROID, "button", null, true, 48, 48);
    List<Violation> res = object.auditResilient(List.of(unlabelledBtn));
    assertEquals(2, res.size()); // Both the crashed rule error AND the MissingLabelRule violation are captured!
}
@Test 
void vegaInteractiveControlWithFocusableFalseFails()
{
    AccessibilityNode vegaButton = new AccessibilityNode(
        "vega-btn-1",
        Platform.VEGA_RN,
        "button",
        "Play",
        true,
        64,
        64,
        List.of(),
      Map.of("focusable", "false", "hasFocusRing", "true")
    );
    List<Violation> report = obj.audit(List.of(vegaButton));
    assertEquals(1,report.size());
    assertEquals(Severity.CRITICAL,report.get(0).severity());
    assertEquals("VegaDpadFocusRule", report.get(0).ruleName());
}
@Test 
void vegaInteractiveControlMissingFocusRingWarns()
{
AccessibilityNode activeButtonVega = new AccessibilityNode("vega-btn-2", Platform.VEGA_RN, "button", "skip", true, 72, 72,List.of(),Map.of("focusable", "true"));
List<Violation> report = obj.audit(List.of(activeButtonVega));
assertEquals(1,report.size());
assertEquals(Severity.WARNING,report.get(0).severity());
assertEquals("VegaDpadFocusRule", report.get(0).ruleName());
AccessibilityNode activeButtonVega2 = new AccessibilityNode("vega-btn-2", Platform.VEGA_RN, "button", "skip", true, 72, 72,List.of(),Map.of("focusable", "true","hasFocusRing", "true"));
List<Violation> report2 = obj.audit(List.of(activeButtonVega2));
assertTrue(report2.isEmpty());
}
@Test 
void vegaFocusTrapWithoutEscapeActionFails()
{
    AccessibilityNode node = new AccessibilityNode("vega-modal-1",
            Platform.VEGA_RN,
            "container",
            "Promo Popup",
            false,
            600,
            400,
            List.of(),
            Map.of("focusTrap", "true"));
            List<Violation> report = obj.audit(List.of(node));
    assertEquals(1, report.size());
    assertEquals("VegaDpadFocusRule",report.get(0).ruleName());
    assertEquals(Severity.CRITICAL, report.get(0).severity());

}
@Test 
void AndroidNodeAdapterCheck()
{
    AndroidRawNode androidRawNode= new AndroidRawNode("com.amazon.app:id/share_btn",
            "android.widget.ImageButton",
            "Share",
            true,
            96,
            96,
            3.0f,
            List.of());
        AndroidNodeAdapter adapter = new AndroidNodeAdapter();
        AccessibilityNode android=adapter.adapt(androidRawNode);
        List<Violation> rep = obj.audit(List.of(android));
        assertEquals(1, rep.size());
        assertEquals("PlatformTouchTargetRule", rep.get(0).ruleName());
        assertEquals("com.amazon.app:id/share_btn", rep.get(0).nodeId());


}
@Test 
void iosAdapterNormalizesTreeAndPassesValidScreen()
{
    IosRawNode checkoutBtn = new IosRawNode(
        "ios-checkout-btn",
        "button",
        "Proceed to Checkout",
        true,
        44,
        44,
        List.of()
);
IosRawNode rootView = new IosRawNode(
        "ios-cart-screen",
        "container",
        "Cart Screen",
        false,
        390,
        844,
        List.of(checkoutBtn)
);
            IosNodeAdapter adapter= new IosNodeAdapter();
          AccessibilityNode node=  adapter.adapt(rootView);
          List<Violation> report = obj.auditTree(node);
          assertTrue(report.isEmpty());

}
@Test 
void validNestedVegaJsonSnapshotAuditsCleanly() {
    String json = """
            {
              "id": "vega-home",
              "platform": "VEGA_RN",
              "role": "container",
              "label": "Home Screen",
              "interactive": false,
              "widthDp": 1920,
              "heightDp": 1080,
              "children": [
                {
                  "id": "play-btn",
                  "platform": "VEGA_RN",
                  "role": "button",
                  "label": "Play Movie",
                  "interactive": true,
                  "widthDp": 80,
                  "heightDp": 80,
                  "props": {
                    "focusable": "true",
                    "hasFocusRing": "true"
                  }
                },
                {
                  "id": "settings-btn",
                  "platform": "VEGA_RN",
                  "role": "button",
                  "label": "Settings",
                  "interactive": true,
                  "widthDp": 80,
                  "heightDp": 80,
                  "props": {
                    "focusable": "true"
                  }
                }
              ]
            }
            """;
            JsonTreeParser parser = new JsonTreeParser();
            AccessibilityNode root = parser.parse(json);
            List<Violation> rep = obj.auditTree(root);
            assertEquals(1, rep.size());
    assertEquals("settings-btn", rep.get(0).nodeId());
    assertEquals("VegaDpadFocusRule", rep.get(0).ruleName());
}
@Test 
void jsonSnapshotWithUnknownDebugFieldsParsesSuccessfully() {
    String json = """
            {
              "id": "android-ok-btn",
              "platform": "ANDROID",
              "role": "button",
              "label": "Confirm",
              "interactive": true,
              "widthDp": 48,
              "heightDp": 48,
              "unknownDeviceField": "ignore-me",
              "bounds": [0, 0, 144, 144]
            }
            """;
    JsonTreeParser parser = new JsonTreeParser();
    AccessibilityNode node = parser.parse(json);
    List<Violation> report = obj.auditTree(node);
    assertTrue(report.isEmpty());
}
@Test
void malformedJsonThrowsTreeParseException() {
    JsonTreeParser parser = new JsonTreeParser();
    assertThrows(TreeParseException.class, ()->parser.parse("{ invalid json"));//cant pass TreeParseException we need .cclass // ()-> this is a bpx where we put the reesult
    assertThrows(TreeParseException.class, ()->parser.parse("   "));
    assertThrows(TreeParseException.class, () -> parser.parse(null));
    
}
@Test 
void validJsonFileParsesAndAuditsCleanly(@TempDir Path file) throws IOException //there are chances so if in case ioexception test auto fails, tempdir creartes temporary files right before test
{
    Path firsPath= file.resolve("screen_snapshot.json");
    String json = """
            {
              "id": "ios-file-btn",
              "platform": "IOS",
              "role": "button",
              "label": "Continue",
              "interactive": true,
              "widthDp": 44,
              "heightDp": 44
            }
            """;
    Files.writeString(firsPath, json);
    JsonTreeParser parser= new JsonTreeParser();
    AccessibilityNode node=parser.parseFile(firsPath);
    assertTrue(obj.auditTree(node).isEmpty());
}
@Test
void missingJsonFileThrowsTreeParseException(@TempDir Path missing)
{
    Path miss = missing.resolve("does_not_exist.json");
    JsonTreeParser parser = new JsonTreeParser();
    assertThrows(TreeParseException.class,()->parser.parseFile(miss));
    assertThrows(TreeParseException.class, () -> parser.parseFile(null));
}
@Test
void reportAggregatesViolationCountsByRuleAndSeverity() {
    AccessibilityNode smallBtn1 = new AccessibilityNode("s1", Platform.ANDROID, "button", "Save", true, 32, 32);
    AccessibilityNode smallBtn2 = new AccessibilityNode("s2", Platform.ANDROID, "button", "Cancel", true, 32, 32);
    AccessibilityNode unlabeledBtn = new AccessibilityNode("u1", Platform.ANDROID, "button", null, true, 48, 48);
    AuditReport report = obj.generateReport(List.of(smallBtn1, smallBtn2, unlabeledBtn));
    assertEquals(3, report.totalNodesAudited());
    assertEquals(2L, report.ruleCounts().get("PlatformTouchTargetRule")); 
    assertEquals(1L, report.ruleCounts().get("Missing Label Rule"));
    assertEquals(1, report.criticalCount());
    assertEquals(2, report.warningCount());
    assertFalse(report.passed());
    
}
@Test
void qualityGatePolicyBlocksBuildWhenWarningsExceedThreshold() {
    AccessibilityNode smallBtn = new AccessibilityNode("s1", Platform.ANDROID, "button", "Help", true, 32, 32);
    AuditReport reportDefault = obj.generateReport(List.of(smallBtn),QualityGatePolicy.defaultPolicy());
    AuditReport reportStrict= obj.generateReport(List.of(smallBtn),QualityGatePolicy.strictPolicy());
    assertTrue(reportDefault.passed());
    assertFalse(reportStrict.passed());
}
@Test
void negativeQualityGateThresholdThrowsIllegalArgumentException() {
    assertThrows(IllegalArgumentException.class, ()->new QualityGatePolicy(-1, 0)); //Without () -> (Runs RIGHT NOW and crashes too early)
    assertThrows(IllegalArgumentException.class, ()->new QualityGatePolicy(0, -1));
}
@Test
void consoleFormatterRendersPassedAndFailedSummaries() {
    ReportFormatter formatter = new ConsoleSummaryFormatter(); //Suppose later you write one variable in your app that needs to switch between formats based on user input we can change the formmatter to hold consolesummary or sansarif
    AuditReport cleanReport = obj.generateReport(List.of(new AccessibilityNode("ok-btn", Platform.ANDROID, "button", "Play", true, 48, 48)));
    String cleanOutput= formatter.format(cleanReport);
    assertTrue(cleanOutput.contains("PASSED"));
    assertTrue(cleanOutput.contains("No violations found."));

    AuditReport failingReport = obj.generateReport(List.of(
            new AccessibilityNode("bad-btn", Platform.ANDROID, "button", null, true, 48, 48)
    ));
    String failOutput = formatter.format(failingReport);
    assertTrue(failOutput.contains("FAILED"));
    assertTrue(failOutput.contains("bad-btn"));
    assertTrue(failOutput.contains("CRITICAL"));
}
@Test 
void sarifFormatterProducesValidSarif210Json() throws Exception //Jackson's readTree(...) method declares a checked exception (JsonProcessingException) in case sarifJson contains invalid/broken JSON.
{
    ReportFormatter formatter =new SarifReportFormatter();
    AccessibilityNode missingLabel = new AccessibilityNode("u1", Platform.ANDROID, "button", null, true, 48, 48);
    AccessibilityNode smallButton = new AccessibilityNode("s1", Platform.ANDROID, "button", "Help", true, 32, 32);
    AuditReport report = obj.generateReport(List.of(missingLabel,smallButton));
    String sarifJson = formatter.format(report);
    JsonNode root = new ObjectMapper().readTree(sarifJson); //JsonNode is Jackson's universal container for representing any piece of JSON—whether it's a whole object, an array, a string, a number, or a boolean.
    assertEquals("2.1.0",root.get("version").asText());
    assertEquals("a11y-audit-engine", root.at("/runs/0/tool/driver/name").asText());
    assertEquals(2, root.at("/runs/0/results").size());
    assertEquals("error", root.at("/runs/0/results/0/level").asText());
    assertEquals("warning", root.at("/runs/0/results/1/level").asText()); //.at moves in depth
}
}