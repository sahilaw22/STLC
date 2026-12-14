package com.contactlist.context;

import com.contactlist.models.ContactData;
import io.cucumber.java.Scenario;

import java.util.UUID;

/**
 * Thread-scoped scenario state container holding runtime-isolated contact data,
 * generated credentials, and the active Cucumber {@link Scenario} reference.
 */
public class TestContext {

    private static final ThreadLocal<TestContext> CONTEXT_THREAD_LOCAL = new ThreadLocal<>();

    private final String uniqueSuffix;
    private Scenario scenario;
    private ContactData activeContact;
    private String generatedEmail;

    private TestContext() {
        this.uniqueSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }

    /**
     * Initializes a fresh {@link TestContext} bound to the current worker thread.
     *
     * @param scenario active Cucumber scenario
     */
    public static void init(Scenario scenario) {
        TestContext ctx = new TestContext();
        ctx.scenario = scenario;
        CONTEXT_THREAD_LOCAL.set(ctx);
    }

    /**
     * Returns the {@link TestContext} associated with the current worker thread.
     *
     * @return current scenario context
     */
    public static TestContext get() {
        TestContext ctx = CONTEXT_THREAD_LOCAL.get();
        if (ctx == null) {
            throw new IllegalStateException("TestContext is not initialized for thread " + Thread.currentThread().getName());
        }
        return ctx;
    }

    /**
     * Removes the thread-bound context after scenario teardown.
     */
    public static void clear() {
        CONTEXT_THREAD_LOCAL.remove();
    }

    public String getUniqueSuffix() {
        return uniqueSuffix;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public ContactData getActiveContact() {
        return activeContact;
    }

    public void setActiveContact(ContactData activeContact) {
        this.activeContact = activeContact;
    }

    public String getGeneratedEmail() {
        return generatedEmail;
    }

    public void setGeneratedEmail(String generatedEmail) {
        this.generatedEmail = generatedEmail;
    }
}
