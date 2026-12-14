package com.api.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/**
 * Attaches RetryAnalyzer to every @Test automatically.
 *
 * Without it, each test would need @Test(retryAnalyzer = RetryAnalyzer.class).
 * TestNG calls this transformer for every test method when it reads the suite (testng.xml).
 */
public class RetryTransformer implements IAnnotationTransformer {

	@Override
	@SuppressWarnings("rawtypes")
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setRetryAnalyzer(RetryAnalyzer.class);
	}
}
