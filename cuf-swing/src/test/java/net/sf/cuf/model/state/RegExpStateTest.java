package net.sf.cuf.model.state;

import net.sf.cuf.model.CallbackTarget;
import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * tests {@link RegExpState}
 */
public class RegExpStateTest
{

    @Test
    public void testCreation()
    {
        ValueHolder<?> vh = new ValueHolder<>();
        RegExpState res = new RegExpState( vh, ".*");
        assertTrue( res.isInitialized(), "state must be initialized");
        assertFalse( res.isEnabled(), "state must be disabled for null value");
    }

    @Test
    public void testValues()
    {
        ValueHolder<String> vh = new ValueHolder<>();
        RegExpState res = new RegExpState( vh, "a|b");
        CallbackTarget callbackTarget = new CallbackTarget();
        res.addChangeListener( callbackTarget);
        assertTrue( res.isInitialized(), "state must be initialized");
        assertFalse( res.isEnabled(), "state must be disabled for null value");
        assertFalse(callbackTarget.isStateChangedCalled(), "listeners must not have been notified");

        vh.setValue( "a");
        assertTrue( res.isInitialized(), "state must be initialized");
        assertTrue( res.isEnabled(), "state must be enabled for matching value");
        assertTrue( callbackTarget.isStateChangedCalled(), "listeners must have been notified");
        callbackTarget.reset();

        vh.setValue( "b");
        assertTrue( res.isInitialized(), "state must be initialized");
        assertTrue( res.isEnabled(), "state must be enabled for matching value");
        assertFalse( callbackTarget.isStateChangedCalled(), "listeners must not have been notified");

        vh.setValue( null);
        assertTrue( res.isInitialized(), "state must be initialized");
        assertFalse( res.isEnabled(), "state must be disabled for null value");
        assertTrue(callbackTarget.isStateChangedCalled(), "listeners must have been notified");
        callbackTarget.reset();

        vh.setValue( "mismatch");
        assertTrue( res.isInitialized(), "state must be initialized");
        assertFalse( res.isEnabled(), "state must be disabled for not matching value");
        assertFalse( callbackTarget.isStateChangedCalled(), "listeners must not have been notified");
    }
}
