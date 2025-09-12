package core.logging;

import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ITestContext;

public class TestExecutionListener implements ITestListener {
    
    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestName(result);
        TestLogger.logTestStart(testName);
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getTestName(result);
        TestLogger.logTestEnd(testName, true);
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result);
        TestLogger.logTestEnd(testName, false);
        TestLogger.logError("Test failed: " + testName, result.getThrowable());
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = getTestName(result);
        TestLogger.logWarning("Test skipped: " + testName);
    }
    
    @Override
    public void onStart(ITestContext context) {
        TestLogger.logInfo("Test Suite Started: " + context.getName());
    }
    
    @Override
    public void onFinish(ITestContext context) {
        TestLogger.logInfo("Test Suite Finished: " + context.getName());
        TestLogger.logInfo("Total Tests: " + context.getAllTestMethods().length);
        TestLogger.logInfo("Passed: " + context.getPassedTests().size());
        TestLogger.logInfo("Failed: " + context.getFailedTests().size());
        TestLogger.logInfo("Skipped: " + context.getSkippedTests().size());
    }
    
    private String getTestName(ITestResult result) {
        String className = result.getTestClass().getName();
        String methodName = result.getMethod().getMethodName();
        return className + "." + methodName;
    }
}
