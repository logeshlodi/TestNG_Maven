package io.github.logeshlodi.testng.basics;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.annotations.ITestAnnotation;
import org.testng.IAnnotationTransformer;

public class RetryAnnotationTransformer implements IAnnotationTransformer {

	// IAnnotationTransformer now lives in the public org.testng package (the internal one is gone).
	// It is applied to every @Test, so a single listener gives all tests a retry analyzer.
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {

		annotation.setRetryAnalyzer(RetryAnalyzer.class);

	}

}
