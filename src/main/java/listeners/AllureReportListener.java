package listeners;

import utilities.AllureReportGenerator;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.nio.file.Path;

public class AllureReportListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        AllureReportGenerator.clearPreviousResults();
    }

    @Override
    public void onFinish(ISuite suite) {
        try {
            Path report = AllureReportGenerator.generate();
            System.out.println("Allure report: " + report.toAbsolutePath());
        } catch (RuntimeException exception) {
            System.out.println("Allure report was not created: " + exception.getMessage());
        }
    }
}
