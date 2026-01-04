package com.bankingsystem;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Test Suite that runs all tests in the Banking System
 * 
 * Run with: mvn test
 * Or run specific test types:
 *   - Unit tests: mvn test -Dtest="com.bankingsystem.unit.*"
 *   - Black-box tests: mvn test -Dtest="com.bankingsystem.blackbox.*"
 *   - White-box tests: mvn test -Dtest="com.bankingsystem.whitebox.*"
 *   - Integration tests: mvn test -Dtest="com.bankingsystem.integration.*"
 *   - GUI tests: mvn test -Dtest="com.bankingsystem.gui.*"
 * 
 * Generate coverage report: mvn verify
 * View report at: target/site/jacoco/index.html
 */
@Suite
@SuiteDisplayName("Banking System Complete Test Suite")
@SelectPackages({
    "com.bankingsystem.unit",
    "com.bankingsystem.blackbox",
    "com.bankingsystem.whitebox",
    "com.bankingsystem.integration"
})
public class AllTestsSuite {
    // This class serves as a test suite runner
}
