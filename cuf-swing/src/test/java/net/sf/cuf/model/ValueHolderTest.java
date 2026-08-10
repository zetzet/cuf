package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests {@link ValueHolder} and includes various tests of the converter methods of {@link AbstractValueModel}.
 */
public class ValueHolderTest
{

    /**
     * Tests the creation of a value holder.
     */
    @Test
    public void testCreateValueHolder()
    {
        ValueHolder<?> valueHolder = new ValueHolder<>();
        assertSame(null, valueHolder.getValue(), "Initial value must be null");
    }

    /**
     * Tests the storage of Object.
     */
    @Test
    public void testHolderFunctionObject()
    {
        ValueHolder<Object> valueHolder = new ValueHolder<>();
        Object obj = new Object();
        valueHolder.setValue(obj);
        assertSame(obj, valueHolder.getValue(), "getValue() after setValue(obj) must return obj");
        valueHolder.setValue(null);
        assertSame(null, valueHolder.getValue(), "getValue() after setValue(null) must return null");
    }

    /**
     * Tests the notification of listeners.
     */
    @Test
    public void testNotification()
    {
        ValueHolder<Object> valueHolder = new ValueHolder<>();
        CallbackTarget callbackTarget = new CallbackTarget();
        valueHolder.addChangeListener(callbackTarget);
        Object obj = new Object();
        assertFalse(callbackTarget.isStateChangedCalled(), "Initially, callbackTarget must not have been notified");
        valueHolder.setValue(obj);
        assertTrue(callbackTarget.isStateChangedCalled(), "callbackTarget must have been notified for setValue(obj)");
        callbackTarget.reset();
        valueHolder.setValue(obj);
        assertFalse(callbackTarget.isStateChangedCalled(), "callbackTarget must not have been notified for second call to setValue(obj)");
        callbackTarget.reset();
        valueHolder.setValueForced(obj);
        assertTrue(callbackTarget.isStateChangedCalled(), "callbackTarget must have been notified for call to setValueForced(obj)");
        callbackTarget.reset();
        valueHolder.setValue(null);
        assertTrue(callbackTarget.isStateChangedCalled(), "callbackTarget must habe been notified for call to setValue(null)");
        callbackTarget.reset();
        valueHolder.setValue(null);
        assertFalse(callbackTarget.isStateChangedCalled(), "callbackTarget must not have been notified for second call to setValue(null)");
        callbackTarget.reset();
        valueHolder.setValueForced(null);
        assertTrue(callbackTarget.isStateChangedCalled(), "callbackTarget must have been notified for call to setValueForced(null)");
    }

}
