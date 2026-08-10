package net.sf.cuf.model.converter;

import net.sf.cuf.model.CallbackTarget;
import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests {@link RegExpConverter}
 */
public class RexExpConverterTest
{

    /**
     * Tests the creation of a RegExpConverter.
     */
    @Test
    public void testCreate()
    {
        ValueHolder<String> valueHolder = new ValueHolder<>();
        RegExpConverter regExpConverter = new RegExpConverter( valueHolder, "");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for null");
        assertNull(regExpConverter.getValue(), "null must be passed through");
    }

    /**
     * tests the correct 'conversion'
     */
    @Test
    public void testCorrectConversion()
    {
        ValueHolder<String> valueHolder = new ValueHolder<>();
        RegExpConverter regExpConverter = new RegExpConverter( valueHolder, "[ABC]*");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for null");
        assertNull(regExpConverter.getValue(), "null must be passed through");
        valueHolder.setValue( "AA");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for correct value");
        assertEquals( "AA", regExpConverter.getValue(), "value must be passed through");
        regExpConverter.setValue( "BB");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for correct value");
        assertEquals( "BB", valueHolder.getValue(), "value must be passed through");
    }
    
    /**
     * tests the incorrect 'conversion' with a default setting
     */
    @Test
    public void testIncorrectConversionDefault()
    {
        ValueHolder<String> valueHolder = new ValueHolder<>();
        RegExpConverter regExpConverter = new RegExpConverter( valueHolder, "[ABC]*");
        checkIncorrectConversionBlocked(valueHolder, regExpConverter);
    }
    
    /**
     * tests the incorrect 'conversion' with block setting
     */
    @Test
    public void testIncorrectConversionBlock()
    {
        ValueHolder<String> valueHolder = new ValueHolder<>();
        RegExpConverter regExpConverter = new RegExpConverter( valueHolder, "[ABC]*", true);
        checkIncorrectConversionBlocked(valueHolder, regExpConverter);
    }
    
    /**
     * tests the incorrect 'conversion' with unblocked setting
     */
    @Test
    public void testIncorrectConversionUnblocked()
    {
        ValueHolder<String> valueHolder = new ValueHolder<>();
        RegExpConverter regExpConverter = new RegExpConverter( valueHolder, "[ABC]*", false);
        CallbackTarget regExpConverterCallbackTarget = new CallbackTarget();
        regExpConverter.addChangeListener( regExpConverterCallbackTarget);
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for null");
        regExpConverterCallbackTarget.reset();
        valueHolder.setValue( "wrong");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "must be out of sync for wrong value");
        assertEquals( "wrong", regExpConverter.getValue(), "wrong value must be passed through");
        assertTrue(regExpConverterCallbackTarget.isStateChangedCalled(), "callbackTarget must have been notified for value change");
        regExpConverterCallbackTarget.reset();
        regExpConverter.setValue( "wrong, too");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "must be out of sync for wrong value");
        assertEquals( "wrong, too", valueHolder.getValue(), "value must be passed through");
    }
    
    /**
     * check if the given converter and value model perform correctly
     * for blocked conversions.
     */
    public void checkIncorrectConversionBlocked( final ValueHolder<String> valueHolder, final RegExpConverter regExpConverter)
    {
        CallbackTarget regExpConverterCallbackTarget = new CallbackTarget();
        regExpConverter.addChangeListener( regExpConverterCallbackTarget);
        assertTrue( regExpConverter.getSyncState().booleanValue(), "must be in sync for null");
        regExpConverterCallbackTarget.reset();
        valueHolder.setValue( "wrong");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "must be out of sync for wrong value");
        try 
        {
            assertNull( regExpConverter.getValue(), "failed conversion should result in null since RegExpConverter ignores failures by default");
        }
        catch (IllegalStateException ex)
        {
            fail( "getValue should not fail on get value");
        }
        assertFalse(regExpConverterCallbackTarget.isStateChangedCalled(), "callbackTarget must not have been notified for value change");
        regExpConverterCallbackTarget.reset();
        regExpConverter.setValue( "wrong, too");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "must be out of sync for wrong value");
        assertEquals( "wrong", valueHolder.getValue(), "value must not be passed through");
    }
    
}
