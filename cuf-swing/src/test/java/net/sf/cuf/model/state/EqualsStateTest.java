package net.sf.cuf.model.state;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * tests {@link EqualsState}
 */
public class EqualsStateTest
{

    @Test
    public void testCreation()
    {
        ValueHolder<?> vm1 = new ValueHolder<>();
        ValueHolder<?> vm2 = new ValueHolder<>();
        EqualsState equalsState = new EqualsState( vm1, vm2);
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertTrue( equalsState.isEnabled(), "null values must be equal");
    }

    @Test
    public void testEqual()
    {
        ValueHolder<String> vm1 = new ValueHolder<>();
        ValueHolder<String> vm2 = new ValueHolder<>();
        EqualsState equalsState = new EqualsState( vm1, vm2);
        vm1.setValue( "Test");
        vm2.setValue( "Test");
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertTrue( equalsState.isEnabled(), "equals values must result in state enabled");
    }

    @Test
    public void testNotEqual()
    {
        ValueHolder<String> vm1 = new ValueHolder<>();
        ValueHolder<String> vm2 = new ValueHolder<>();
        EqualsState equalsState = new EqualsState( vm1, vm2);
        vm1.setValue( "Not");
        vm2.setValue( "Equal");
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertFalse( equalsState.isEnabled(), "not equals values must result in state disabled");
    }

    @Test
    public void testExplicitValue()
    {
        ValueHolder<String> vm = new ValueHolder<>();
        EqualsState equalsState = new EqualsState( vm, "Test");
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertFalse( equalsState.isEnabled(), "not equals values must result in state disabled");
        vm.setValue( "Test");
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertTrue( equalsState.isEnabled(), "equals values must result in state enabled");
        vm.setValue( "NotEqual");
        assertTrue( equalsState.isInitialized(), "state must be initialized");
        assertFalse( equalsState.isEnabled(), "not equals values must result in state disabled");
    }
}
