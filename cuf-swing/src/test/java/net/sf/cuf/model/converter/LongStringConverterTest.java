package net.sf.cuf.model.converter;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the {@link LongStringConverter}
 */
public class LongStringConverterTest
{

    /**
     * Tests the conversion for the default settings which are
     * <UL>
     * <LI>null valid without substitute
     * <LI>propagate exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNullAndEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        assertNull(converter.getValue(), "value must be correct");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect a true here, since null is valid)
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "invalid");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "9223372036854775808");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( null);
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
    /**
     * Tests the conversion for 
     * <UL>
     * <LI>null valid with substitute
     * <LI>propagate exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNullSubstAndEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder);
        converter.setNullSubstitute((long) -12345);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        assertNull(converter.getValue(), "value must be correct");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect a true here, since null is valid)
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "invalid");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "9223372036854775808");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( "");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect an exception here)
        converter.setValue( null);
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
    /**
     * Tests the conversion for 
     * <UL>
     * <LI>null invalid
     * <LI>propagate exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNotNullAndEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder, false);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (IllegalStateException ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (Exception ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        try 
        {
            converter.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        }
        catch (IllegalStateException ex)
        {
            // correct
        }
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            converter.setValue( "9223372036854775808");
            fail( "converter must throw exception for invalid value");
        }
        catch (IllegalStateException ex)
        {
            // correct
        }
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            converter.setValue( "");
            fail( "converter must throw exception for invalid value");
        }
        catch (IllegalStateException ex)
        {
            // correct
        }
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            converter.setValue( null);
            fail( "converter must throw exception for invalid value");
        }
        catch (IllegalStateException ex)
        {
            // correct
        }
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
    /**
     * Tests the conversion for
     * <UL>
     * <LI>null valid without substitute
     * <LI>ignore exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNullAndNoEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder);
        converter.setPropagateFailedConversions( false);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        assertNull(converter.getValue(), "value must be correct");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect a true here, since null is valid)
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "invalid");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "9223372036854775808");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "");
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( null);
        assertNull(valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
    /**
     * Tests the conversion for
     * <UL>
     * <LI>null valid with substitute
     * <LI>ignore exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNullSubstAndNoEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder);
        converter.setNullSubstitute((long) -12345);
        converter.setPropagateFailedConversions( false);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        assertNull(converter.getValue(), "value must be correct");
        // the following is not intuitive, 
        // but it is the current behaviour, 
        // so we keep it for backwards compatibility
        // (I would expect a true here, since null is valid)
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "invalid");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "9223372036854775808");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "");
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( null);
        assertEquals( (long) -12345, valueHolder.getValue(), "value must be substitute");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
    /**
     * Tests the conversion for 
     * <UL>
     * <LI>null invalid
     * <LI>ignore exceptions
     * </UL>
     */
    @Test
    public void testConversionWithNotNullAndNoEx()
    {
        ValueHolder valueHolder = new ValueHolder();
        LongStringConverter converter = new LongStringConverter( valueHolder, false);
        converter.setPropagateFailedConversions( false);
        // get
        valueHolder.setValue(Long.valueOf(17));
        assertEquals( "17", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( Long.MAX_VALUE);
        assertEquals( "9223372036854775807", converter.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        valueHolder.setValue( null);
        assertNull( converter.getValue(), "value must be null for invalid value");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        try 
        {
            valueHolder.setValue( "invalid");
            fail( "converter must throw exception for invalid value");
        } 
        catch (ClassCastException ex)
        {
            // correct
        }
        try 
        {
            converter.getValue();
            fail( "converter must throw exception for invalid value");
        } 
        catch (Exception ex)
        {
            // correct
        }
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        // set
        converter.setValue( "42");
        assertEquals( (long) 42, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "9223372036854775807");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be correct");
        assertTrue( converter.getSyncState().booleanValue(), "converter must be in sync");
        converter.setValue( "invalid");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "9223372036854775808");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( "");
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
        converter.setValue( null);
        assertEquals( Long.MAX_VALUE, valueHolder.getValue(), "value must be unchanged");
        assertFalse( converter.getSyncState().booleanValue(), "converter must be out of sync");
    }
    
}
