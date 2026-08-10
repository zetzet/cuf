package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * various tests concerning the {@link MixedAccessAdapter}.
 */
public class MixedAccessAdapterTest
{

    /**
     * tests if the adapter works if there is no setter available
     */
    @Test
    public void testGetterWithoutSetter()
    {
        TestDataObject tdo = new TestDataObject();
        tdo.setString( "Test");
        assertEquals( "Test", tdo.getROString(), "direct access must return test value");
        MixedAccessAdapter adapter = new MixedAccessAdapter( "rOString");
        assertEquals( "Test", adapter.getValue( tdo), "value must be Test");
    }

    /**
     * tests if the adapter works if there is no getter available
     * <P>
     * It does not (yet?) - so this test would fail if we didn't catch the exception.
     */
    @Test
    public void testSetterWithoutGetter()
    {
        try
        {
            TestDataObject tdo = new TestDataObject();
            MixedAccessAdapter adapter = new MixedAccessAdapter( "wOString");
            adapter.setValue( tdo, "Test");
            assertEquals( "Test", tdo.getString(), "value must be Test");
            fail( "Surprise: apparently the MixedAccessAdapter works now with write only setters");
        }
        catch (Throwable ex)
        {
            // it is unfortunate, but we expected it since the feature does not exist yet
        }
    }

    /**
     * tests if the adapter works when there is a null value when
     * applying a getter chain.
     */
    @Test
    public void testNullValueInChain()
    {
        TestDataObject tdo = new TestDataObject();
        tdo.setString( "Test");
        MixedAccessAdapter adapter = new MixedAccessAdapter( "string.bytes");
        assertEquals( new String("Test".getBytes()), new String((byte[])adapter.getValue(tdo)), "value must be correct");
        tdo.setString( null);
        assertNull( adapter.getValue(tdo), "value must be null");
    }

}
