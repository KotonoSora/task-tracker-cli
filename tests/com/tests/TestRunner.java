package com.tests;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TestRunner {

    private static final List<Class<?>> SUITES = List.of(
            TaskManagerTest.class,
            TaskStorageTest.class,
            JsonLibraryTest.class,
            CliIntegrationTest.class);

    private TestRunner() {
    }

    public static void main(String[] args) throws Exception {
        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();

        for (Class<?> suite : SUITES) {
            List<Method> tests = new ArrayList<>();

            for (Method method : suite.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        && method.getName().startsWith("test")
                        && method.getParameterCount() == 0) {
                    tests.add(method);
                }
            }

            tests.sort(Comparator.comparing(Method::getName));

            for (Method test : tests) {
                String name = suite.getSimpleName() + "." + test.getName();

                try {
                    test.setAccessible(true);
                    test.invoke(null);
                    passed++;
                    System.out.println("PASS " + name);
                } catch (InvocationTargetException exception) {
                    failed++;
                    Throwable cause = exception.getCause();
                    failures.add(name + ": " + cause);
                    System.out.println("FAIL " + name + ": " + cause);
                    cause.printStackTrace(System.out);
                } catch (ReflectiveOperationException exception) {
                    failed++;
                    failures.add(name + ": " + exception);
                    System.out.println("FAIL " + name + ": " + exception);
                    exception.printStackTrace(System.out);
                }
            }
        }

        System.out.println(
                "Tests run: " + (passed + failed)
                        + ", passed: " + passed
                        + ", failed: " + failed);

        if (!failures.isEmpty()) {
            System.out.println("Failures:");
            failures.forEach(failure -> System.out.println(" - " + failure));
            System.exit(1);
        }
    }
}
