package net.sf.cuf.model.state;

import net.sf.cuf.model.ValueHolder;
import net.sf.cuf.state.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * tests {@link MinMaxState}
 */
public class MinMaxStateTest
{
    @Test
    public void testCreation()
    {
        ValueHolder<?> vh = new ValueHolder<>();
        State state= new MinMaxState( vh, null, 5, false);
        assertTrue( state.isInitialized(), "state must be initialized");
        assertTrue(state.isEnabled(), "state must be enabled for null value");
    }

    @Test
    public void testInvert()
    {
        ValueHolder<?> vh = new ValueHolder<>();
        State state= new MinMaxState( vh, 7, 10, false);
        State invertedState= new MinMaxState( vh, 7, 10, true);
        assertTrue( state.isInitialized(), "state must be initialized");
        assertTrue( invertedState.isInitialized(), "invertedState must be initialized");
        assertFalse(state.isEnabled(), "state must be disabled for null value");
        assertTrue(invertedState.isEnabled(), "invertedState must be enabled for null value");

        vh.setValue(6);
        assertFalse(state.isEnabled(), "state must be disabled for wrong value");
        assertTrue(invertedState.isEnabled(), "invertedState must be enabled for right value");
        vh.setValue(8);
        assertTrue(state.isEnabled(), "state must be enabled for right value");
        assertFalse(invertedState.isEnabled(), "invertedState must be disabled for wrong value");
        vh.setValue(11);
        assertFalse(state.isEnabled(), "state must be disabled for wrong value");
        assertTrue(invertedState.isEnabled(), "invertedState must be enabled for right value");
    }

    @Test
    public void testMaxStringValues()
    {
        ValueHolder<String> vh = new ValueHolder<>();
        MinMaxState minMaxState = new MinMaxState( vh, null, 10, false);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for null value");

        vh.setValue("a");
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");

        vh.setValue("01234567891");
        assertFalse(minMaxState.isEnabled(), "state must be disabled for out of range value");

        vh.setValue(null);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for null value");

        vh.setValue("in range");
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");
    }

    @Test
    public void testMinMaxStringValues()
    {
        ValueHolder<String> vh = new ValueHolder<>();
        MinMaxState minMaxState = new MinMaxState( vh, 1, 10, false);
        assertFalse(minMaxState.isEnabled(), "state must be disabled for null value");

        vh.setValue("a");
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");

        vh.setValue("01234567891");
        assertFalse(minMaxState.isEnabled(), "state must be disabled for out of range value");

        vh.setValue(null);
        assertFalse(minMaxState.isEnabled(), "state must be disabled for null value");

        vh.setValue("in range");
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");
    }

    @Test
    public void testMaxIntValues()
    {
        ValueHolder<Integer> vh = new ValueHolder<>();
        MinMaxState minMaxState = new MinMaxState( vh, null, 10, false);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for null value");

        vh.setValue(1);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");

        vh.setValue(11);
        assertFalse(minMaxState.isEnabled(), "state must be disabled for out of range value");

        vh.setValue(null);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for null value");

        vh.setValue(7);
        assertTrue(minMaxState.isEnabled(), "state must be enabled for matching value");
    }
}
