package TestNGBasics;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TestNG_RerunFailedTestCasesExamples {
	
	@Test(retryAnalyzer = TestNG_RetryAnalyzerExamples.class)  //Rerun directly based on RetryAnalyzer interface without AnnotationTransformer
	public void testcase1() {
		Assert.assertTrue(false);
	}
	
	@Test() //It will rerun based on AnnotationTransformer interface
	public void testcase2() {
		Assert.assertTrue(false);
	}

}
