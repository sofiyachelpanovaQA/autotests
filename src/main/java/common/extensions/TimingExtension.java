package common.extensions;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(TimingExtension.class);

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private String now() {
        return LocalTime.now().format(FORMATTER);
    }

    private static final AtomicInteger ACTIVE_TESTS = new AtomicInteger();
    private static final AtomicInteger MAX_ACTIVE_TESTS = new AtomicInteger();

    @Override
    public void beforeTestExecution(ExtensionContext extensionContext) throws Exception {
        String testName = extensionContext.getRequiredTestClass().getPackageName() + "." + extensionContext.getDisplayName();
        int active = ACTIVE_TESTS.incrementAndGet();

        MAX_ACTIVE_TESTS.updateAndGet(
                max -> Math.max(max, active)
        );

        System.out.println(
                "START " + testName +
                        " | active tests = " + active
        );
        extensionContext.getStore(NAMESPACE).put("startTime", System.currentTimeMillis());
        System.out.println(
                "[" + now() + "] " +
                "Thread: " + Thread.currentThread().getName() +
                ". Test started: " + testName);
    }

    @Override
    public void afterTestExecution(ExtensionContext extensionContext) throws Exception {
        String testName = extensionContext.getRequiredTestClass().getPackageName() + "." + extensionContext.getDisplayName();
        int active = ACTIVE_TESTS.decrementAndGet();

        System.out.println(
                "FINISH " + testName +
                        " | active tests = " + active
        );
        Long startTime = extensionContext.getStore(NAMESPACE).remove("startTime", Long.class);
        long testDuration = System.currentTimeMillis() - startTime;
        System.out.println(
                "[" + now() + "] " +
                "Thread: " + Thread.currentThread().getName() +
                 ". Test finished: " + testName + ", test duration: " +
                 testDuration + " ms");
    }
}
