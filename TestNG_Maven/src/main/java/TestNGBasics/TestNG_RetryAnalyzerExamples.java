package TestNGBasics;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class TestNG_RetryAnalyzerExamples implements IRetryAnalyzer {

	int failCount = 0;
	int limit = 4;
	
	@Override
	public boolean retry(ITestResult result) {
		// TODO Auto-generated method stub
		if(failCount<limit) {
			failCount++;
			return true;
		}
		
		return false;
	}

}
