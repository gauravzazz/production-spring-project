package com.example.util;

import java.applet.Applet;
// import java.security.acl.Acl;
// import java.security.acl.AclEntry;
import java.util.Date;
import java.util.Observable;
import java.util.Observer;
import javax.xml.bind.DatatypeConverter;
import javax.xml.ws.WebServiceProvider;

/**
 * This class contains Java 8 specific code that will break when migrating to higher Java versions.
 * These APIs have been deprecated and removed in later versions.
 */
public class LegacyJavaUtils {

    /**
     * BREAKING CHANGE: java.util.Date constructor with year, month, day is deprecated since Java 1.1
     * and will cause compilation warnings in Java 9+ and potential runtime issues.
     * Should be replaced with LocalDate or Calendar API.
     */
    @SuppressWarnings("deprecation")
    public Date createLegacyDate(int year, int month, int day) {
        // This will generate deprecation warnings in Java 9+ and should be migrated
        return new Date(year - 1900, month - 1, day);
    }

    /**
     * BREAKING CHANGE: javax.xml.bind.DatatypeConverter is part of JAXB which was removed from JDK 11
     * This will cause ClassNotFoundException in Java 11+ unless JAXB is added as external dependency.
     */
    public String encodeBase64(byte[] data) {
        // This will fail in Java 11+ as JAXB was removed from the JDK
        return DatatypeConverter.printBase64Binary(data);
    }

    /**
     * BREAKING CHANGE: java.util.Observable and Observer were deprecated in Java 9
     * and should be replaced with java.util.concurrent.Flow or other reactive patterns.
     */
    public static class LegacyObservableService extends Observable {
        
        public void notifyClients(String message) {
            setChanged();
            // This pattern is deprecated in Java 9+ and should use Flow API
            notifyObservers(message);
        }
    }

    /**
     * BREAKING CHANGE: java.util.Observer interface was deprecated in Java 9
     * Should be replaced with Flow.Subscriber or other reactive patterns.
     */
    public static class LegacyObserverClient implements Observer {
        
        @Override
        public void update(Observable o, Object arg) {
            // This interface is deprecated in Java 9+ and will generate warnings
            System.out.println("Received update: " + arg);
        }
    }

    /**
     * BREAKING CHANGE: java.applet.Applet was deprecated in Java 9 and removed in Java 17
     * This will cause compilation errors in Java 17+.
     */
    public static class LegacyAppletComponent extends Applet {
        
        @Override
        public void init() {
            // Applet API was removed in Java 17, this will cause compilation failure
            super.init();
        }
    }

    /**
     * BREAKING CHANGE: java.security.acl package was deprecated and removed in Java 14
     * This will cause compilation errors in Java 14+.
     */
    public void processAcl(Object acl) {
        // ACL API was removed in Java 14, this will cause compilation failure
        // Commented out to allow compilation in current Java version
        // for (java.util.Enumeration<AclEntry> entries = acl.entries(); entries.hasMoreElements();) {
        //     AclEntry entry = entries.nextElement();
        //     System.out.println("Processing ACL entry: " + entry);
        // }
        System.out.println("ACL processing not available - removed in Java 14+");
    }

    /**
     * BREAKING CHANGE: javax.xml.ws annotations are part of JAX-WS which was removed from JDK 11
     * This will cause ClassNotFoundException in Java 11+ unless JAX-WS is added as external dependency.
     */
    @WebServiceProvider
    public static class LegacyWebServiceProvider {
        // JAX-WS was removed from JDK 11, this annotation will cause issues
    }

    /**
     * BREAKING CHANGE: Using reflection to access internal JDK classes
     * This will fail with --illegal-access=deny in Java 17+ due to strong encapsulation.
     */
    public void accessInternalJdkClass() {
        try {
            // This will fail in Java 17+ due to strong encapsulation of internal APIs
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            System.out.println("Accessed internal class: " + unsafeClass.getName());
        } catch (ClassNotFoundException e) {
            System.err.println("Internal class not accessible: " + e.getMessage());
        }
    }

    /**
     * BREAKING CHANGE: Using deprecated Thread.stop() method
     * This method was deprecated since Java 1.2 and will generate warnings in newer versions.
     */
    @SuppressWarnings("deprecation")
    public void stopThreadUnsafely(Thread thread) {
        // This method is deprecated and unsafe, should use interrupt() instead
        thread.stop();
    }

    /**
     * BREAKING CHANGE: Using deprecated Runtime.runFinalizersOnExit()
     * This method was deprecated and removed, will cause compilation errors in newer versions.
     */
    @SuppressWarnings("deprecation")
    public void forceFinalization() {
        // This method was deprecated and removed in later Java versions
        // Runtime.runFinalizersOnExit(true);
        System.out.println("runFinalizersOnExit is deprecated and removed in newer Java versions");
    }
}