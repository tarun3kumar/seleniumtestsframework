package com.seleniumtests.driver;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.decorators.Decorated;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.openqa.selenium.support.events.WebDriverListener;
import org.openqa.selenium.support.events.WebDriverListenerException;

/**
 * EventFiringDecorator that hands a listener's exception to the caller unchanged, for listeners whose
 * throwsExceptions() returns true.
 *
 * <p>Selenium wraps such an exception in WebDriverListenerException for before and after events, and only logs
 * it for onError events. Here the wrapper is removed, and an exception thrown from onError replaces the driver's
 * exception.</p>
 */
class ListenerPropagatingDecorator extends EventFiringDecorator<WebDriver> {

    private static final Logger LOG = Logger.getLogger(ListenerPropagatingDecorator.class.getName());

    private final List<WebDriverListener> listeners;

    ListenerPropagatingDecorator(final List<WebDriverListener> listeners) {
        super(listeners.toArray(new WebDriverListener[0]));
        this.listeners = List.copyOf(listeners);
    }

    @Override
    public void beforeCall(final Decorated<?> target, final Method method, final Object[] args) {
        try {
            super.beforeCall(target, method, args);
        } catch (WebDriverListenerException e) {
            throw ListenerPropagatingDecorator.<RuntimeException>rethrow(unwrap(e));
        }
    }

    @Override
    public void afterCall(final Decorated<?> target, final Method method, final Object[] args, final Object result) {
        try {
            super.afterCall(target, method, args, result);
        } catch (WebDriverListenerException e) {
            throw ListenerPropagatingDecorator.<RuntimeException>rethrow(unwrap(e));
        }
    }

    // does not call super.onError, which would notify the listeners again and discard what they throw
    @Override
    public Object onError(final Decorated<?> target, final Method method, final Object[] args,
            final InvocationTargetException e) throws Throwable {
        Throwable error = e.getTargetException();
        for (WebDriverListener listener : listeners) {
            try {
                listener.onError(target.getOriginal(), method, args, new InvocationTargetException(error));
            } catch (Throwable thrown) {
                if (listener.throwsExceptions()) {
                    error = thrown;
                } else {
                    LOG.log(Level.WARNING, thrown.getMessage(), thrown);
                }
            }
        }

        throw error;
    }

    private static Throwable unwrap(final WebDriverListenerException e) {
        Throwable cause = e.getCause();
        if (cause instanceof InvocationTargetException) {
            cause = cause.getCause();
        }

        return cause == null ? e : cause;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T rethrow(final Throwable t) throws T {
        throw (T) t;
    }
}
