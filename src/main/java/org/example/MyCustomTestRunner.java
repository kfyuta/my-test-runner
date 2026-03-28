package org.example;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class MyCustomTestRunner {

    public static void main(String[] args) {
        Path path = Paths.get("");
        try(Stream<String> lines = Files.lines(path)) {
            List<String> testClasses =
                    lines.map(String::trim)
                         .filter(line -> !line.isEmpty())
                         .filter(line -> !line.startsWith("#"))
                         .toList();
            testClasses.forEach(MyCustomTestRunner::runTest);
        } catch (Exception e) {
            System.err.println("Failed to load config file.: " + e.getMessage());
        }
    }

    private static void runTest(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            Object testInstance = clazz.getDeclaredConstructor().newInstance();

            Method[] methods = clazz.getDeclaredMethods();

            List<Method> testMethods = Arrays.stream(methods).filter(m -> m.getName().startsWith("test_")).toList();

            System.out.println("---- Starting Tests: " + testMethods.size() +
                    " cases ---");

            for(Method method : testMethods) {
                try {
                    System.out.println("Running: " + method.getName() + "...");
                    method.invoke(testInstance);
                    System.out.println("Success [OK]");
                } catch(InvocationTargetException e) {
                    System.err.println("FAILED [NG]");
                    System.err.println("Cause: " + e.getCause().getMessage());
                }

            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
