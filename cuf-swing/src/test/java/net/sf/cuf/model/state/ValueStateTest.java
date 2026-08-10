package net.sf.cuf.model.state;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * tests {@link ValueState}
 */
public class ValueStateTest
{

    @Test
    public void testCreation()
    {
        ValueHolder<?> vm = new ValueHolder<>();
        ValueState valueState = new ValueState( vm);
        assertFalse( valueState.isInitialized(), "null value must result in not initialized");
        assertFalse( valueState.isEnabled(), "null value must result in not enabled");
    }

    @Test
    public void testTrue()
    {
        ValueHolder<String> vm = new ValueHolder<>();
        ValueState valueState = new ValueState( vm);
        vm.setValue( true);
        assertTrue( valueState.isInitialized(), "true value must result in initialized");
        assertTrue( valueState.isEnabled(), "true value must result in enabled");
        vm.setValue( "true");
        assertTrue( valueState.isInitialized(), "\"true\" value must result in initialized");
        assertTrue( valueState.isEnabled(), "\"true\" value must result in enabled");
    }

    @Test
    public void testFalse()
    {
        ValueHolder<String> vm = new ValueHolder<>();
        ValueState valueState = new ValueState( vm);
        vm.setValue( false);
        assertTrue( valueState.isInitialized(), "false value must result in initialized");
        assertFalse( valueState.isEnabled(), "false value must result in enabled");
        vm.setValue( "false");
        assertTrue( valueState.isInitialized(), "\"false\" value must result in initialized");
        assertFalse( valueState.isEnabled(), "\"false\" value must result in enabled");
    }

    @Test
    public void testNull()
    {
        ValueHolder<?> vm = new ValueHolder<>();
        ValueState valueState = new ValueState( vm);
        valueState.setMeaningOfNull( null);
        assertFalse( valueState.isInitialized(), "null value must result in not initialized");
        assertFalse( valueState.isEnabled(), "null value must result in not enabled");
        valueState.setMeaningOfNull( Boolean.FALSE);
        assertTrue( valueState.isInitialized(), "null value must result in initialized");
        assertFalse( valueState.isEnabled(), "null value must result in not enabled");
        valueState.setMeaningOfNull( Boolean.TRUE);
        assertTrue( valueState.isInitialized(), "null value must result in initialized");
        assertTrue( valueState.isEnabled(), "null value must result in enabled");
    }

}
