package com.revision.base;

import org.openqa.selenium.WebDriver;

/** ThreadLocal holder so listeners (and parallel runs) can reach the current thread's driver. */
public final class DriverHolder {
    private static final ThreadLocal<WebDriver> TL = new ThreadLocal<>();

    private DriverHolder() {}

    public static void set(WebDriver driver) { TL.set(driver); }

    public static WebDriver get() { return TL.get(); }

    public static void remove() { TL.remove(); }
}
