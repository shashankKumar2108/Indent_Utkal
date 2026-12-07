package runners;

import java.util.Collections;
import org.testng.TestNG;

/**
 * Single Java entry point to execute the TestNG suite (testng.xml).
 * Add new independent flow classes in testng.xml as later stages are built.
 */
public class AllSuitesRunner {

    public static void main(String[] args) {
        TestNG testng = new TestNG();
        testng.setTestSuites(Collections.singletonList("testng.xml"));
        testng.run();
        if (testng.hasFailure()) {
            System.exit(1);
        }
    }
}
