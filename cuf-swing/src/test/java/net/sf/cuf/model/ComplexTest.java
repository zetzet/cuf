package net.sf.cuf.model;

import net.sf.cuf.model.converter.IntegerStringConverter;
import net.sf.cuf.model.converter.RegExpConverter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * some complex tests concerning the combination of various elements
 */
public class ComplexTest
{

    /**
     * tests the combination of the behavior of an
     * {@link RegExpConverter} based on a {@link IntegerStringConverter} based on an {@link AspectAdapter}
     * for an int attribute.
     */
    @Test
    public void testIntegerAndRegExp()
    {
        ValueHolder<TestDataObject> valueHolder = new ValueHolder<>();
        AspectAdapter<Integer, TestDataObject> intAspect = new AspectAdapter<>( valueHolder, TestDataObject.class, "int");
        IntegerStringConverter integerStringConverter = new IntegerStringConverter( intAspect, true);
        integerStringConverter.setNullSubstitute(0);
        RegExpConverter regExpConverter = new RegExpConverter( integerStringConverter, "[0-9]{1,2}", false);
        TestDataObject data = new TestDataObject();
        data.setInt( 17);
        valueHolder.setValue( data);
        assertEquals( "17", regExpConverter.getValue(), "value must be correct");
        assertTrue( integerStringConverter.getSyncState().booleanValue(), "integer must be in sync");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "regExp must be in sync");
        data = new TestDataObject();
        data.setInt( 100);
        valueHolder.setValue( data);
        assertEquals( "100", regExpConverter.getValue(), "value must be correct");
        assertTrue( integerStringConverter.getSyncState().booleanValue(), "integer must be in sync");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "regExp must be out of sync");
        regExpConverter.setValue( "25");
        assertEquals( 25, data.getInt(), "value must be correct");
        assertTrue( integerStringConverter.getSyncState().booleanValue(), "integer must be in sync");
        assertTrue( regExpConverter.getSyncState().booleanValue(), "regExp must be in sync");
        regExpConverter.setValue( "101");
        assertEquals( 101, data.getInt(), "value must be correct");
        assertTrue( integerStringConverter.getSyncState().booleanValue(), "integer must be in sync");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "regExp must be out of sync");
        regExpConverter.setValue( "Murks");
        assertEquals( 0, data.getInt(), "value must be reset to 0");
        assertFalse( integerStringConverter.getSyncState().booleanValue(), "integer must be out of sync");
        assertFalse( regExpConverter.getSyncState().booleanValue(), "regExp must be out of sync");
    }
    
}
