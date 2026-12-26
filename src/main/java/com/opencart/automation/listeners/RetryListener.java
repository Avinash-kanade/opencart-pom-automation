package com.opencart.automation.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
import org.testng.internal.annotations.DisabledRetryAnalyzer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Automatically attaches {@link RetryAnalyzer} to all {@code @Test} methods unless one is explicitly declared.
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        Class<?> current = annotation.getRetryAnalyzerClass();
        if (current == null || current.equals(DisabledRetryAnalyzer.class)) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
