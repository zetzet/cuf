package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import javax.swing.event.ChangeEvent;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Tests the {@link AbstractValueModel}.
 */
public class AbstractValueModelTest
{

    /**
     * Tests notification registration.
     */
    @Test
    public void testOnChangeSend()
    {
        AVMTestImpl avm = new AVMTestImpl();
        try
        {
            avm.onChangeSend(null, "");
            fail("Calling onChangeSend with a not null object must result in IllegalArgumentException");
        }
        catch (IllegalArgumentException ex)
        {
            // correct
        }
        try
        {
            avm.onChangeSend(this, "THIS METHOD DOES NOT EXIST");
            fail("Calling onChangeSend with a not existing method must result in IllegalArgumentException");
        }
        catch (IllegalArgumentException ex)
        {
            // correct
        }
        try
        {
            avm.onChangeSend(this, "testOnChangeSend");
            fail("Calling onChangeSend with an illegal method signature must result in IllegalArgumentException");
        }
        catch (IllegalArgumentException ex)
        {
            // correct
        }
        CallbackTarget callbackTarget = new CallbackTarget();
        avm.onChangeSend(callbackTarget, "stateChanged");
        assertFalse(callbackTarget.isStateChangedCalled(), "Initial value of callbackTarget.wasCalledChange() must be false");
        assertNull(callbackTarget.getStateChangedEvent(), "Initial value of callbackTarget.getChangeEvent() must be null");
        avm.fireStateChanged();
        assertTrue(callbackTarget.isStateChangedCalled(), "While fireStateChange the callback method must be called.");
        assertNotNull(callbackTarget.getStateChangedEvent(), "While fireStateChange the callback method must be called with a ChangeEvent");
        assertSame(avm,
                   callbackTarget.getStateChangedEvent().getSource(),
                   "While fireStateChange the callback method must be called with a ChangeEvent that refers to the model");
        callbackTarget.reset();
        RowColumnChangeEvent changeEvent= new RowColumnChangeEvent(this);
        avm.fireStateChanged(changeEvent);
        assertTrue(callbackTarget.isStateChangedCalled(), "While fireStateChange the callback method must be called.");
        assertSame(changeEvent, callbackTarget.getStateChangedEvent(), "If we provide fireStateChange with an event, we want exactly that event");
        callbackTarget.reset();
        avm.retractInterestsFor(callbackTarget);
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "Initial value of callbackTarget.wasCalledChange() must be false");
        assertNull(
                callbackTarget.getStateChangedEvent(),
                "Initial value of callbackTarget.getChangeEvent() must be null");
        avm.fireStateChanged();
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "After retractInterestsFor events callbackTarget must no longer be notified");
    }

    /**
     * Tests the retracting of interests
     */
    @Test
    public void testRetractInterestsFor()
    {
        AVMTestImpl avm = new AVMTestImpl();
        CallbackTarget callbackTarget = new CallbackTarget();
        avm.addChangeListener(callbackTarget);
        avm.onChangeSend(callbackTarget, "stateChanged");
        avm.retractInterestsFor(callbackTarget);
        avm.fireStateChanged();
        assertTrue(
                callbackTarget.isStateChangedCalled(),
                "Even after retracting the interests a registered change listener must be called.");
    }

    /**
     * Tests listener registration.
     */
    @Test
    public void testAddChangeListener()
    {
        AVMTestImpl avm = new AVMTestImpl();
        try
        {
            avm.addChangeListener(null);
            fail("Calling addChangeListener with a not null object must result in IllegalArgumentException");
        }
        catch (IllegalArgumentException ex)
        {
            // correct
        }
        CallbackTarget callbackTarget = new CallbackTarget();
        avm.addChangeListener(callbackTarget);
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "Initial value of callbackTarget.isStateChangedCalled() must be false");
        assertNull(
                callbackTarget.getStateChangedEvent(),
                "Initial value of callbackTarget.getStateChangedEvent() must be null");
        avm.fireStateChanged();
        assertTrue(callbackTarget.isStateChangedCalled(), "While fireStateChange the callback method must be called.");
        assertNotNull(callbackTarget.getStateChangedEvent(), "While fireStateChange the callback method must be called with a ChangeEvent");
        assertSame(
                avm,
                callbackTarget.getStateChangedEvent().getSource(),
                "While fireStateChange the callback method must be called with a ChangeEvent that refers to the model");
        callbackTarget.reset();
        avm.removeChangeListener(callbackTarget);
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "Initial value of callbackTarget.isStateChangedCalled() must be false");
        assertNull(
                callbackTarget.getStateChangedEvent(),
                "Initial value of callbackTarget.getStateChangedEvent() must be null");
        avm.fireStateChanged();
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "After retractInterestsFor events callbackTarget must no longer be notified");
    }

    /**
     * Tests the removal of listeners
     */
    @Test
    public void testRemoveChangeListener()
    {
        AVMTestImpl avm = new AVMTestImpl();
        CallbackTarget callbackTarget = new CallbackTarget();
        avm.addChangeListener(callbackTarget);
        avm.onChangeSend(callbackTarget, "stateChanged");
        avm.removeChangeListener(callbackTarget);
        avm.fireStateChanged();
        assertTrue(
                callbackTarget.isStateChangedCalled(),
                "Even after removing a ChangeListener the registered methods must be called.");
    }

    /**
     * Test for dispose.
     */
    @Test
    public void testDispose()
    {
        AVMTestImpl avm = new AVMTestImpl();
        CallbackTarget callbackTarget = new CallbackTarget();
        avm.addChangeListener(callbackTarget);
        avm.onChangeSend(callbackTarget, "stateChanged");
        avm.dispose();
        avm.fireStateChanged();
        assertFalse(
                callbackTarget.isStateChangedCalled(),
                "After disposing, no events should come to registered listeners.");
    }

    /**
     * Test for setValue with null
     */
    @Test
    public void testSetValueNull()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue(null);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(null, avm.mValue, "setValue(o,f) must have been called with o==null");
        assertFalse(avm.mWasSetForced, "setValue(o,f) must have been called with f==false");
    }

    /**
     * Test for setValue with an object
     */
    @Test
    public void testSetValueNotNull()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        Object obj = new Object();
        avm.setValue(obj);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(obj, avm.mValue, "setValue(o,f) must have been called with o==obj");
        assertFalse(avm.mWasSetForced, "setValue(o,f) must have been called with f==false");
    }

    /**
     * Test for setValueForced with null
     */
    @Test
    public void testSetValueForcedNull()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValueForced(null);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(null, avm.mValue, "setValue(o,f) must have been called with o==null");
        assertTrue(avm.mWasSetForced, "setValue(o,f) must have been called with f==true");
    }

    /**
     * Test for setValueForced with an object
     */
    @Test
    public void testSetValueForcedNotNull()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        Object obj = new Object();
        avm.setValueForced(obj);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(obj, avm.mValue, "setValue(o,f) must have been called with o==obj");
        assertTrue(avm.mWasSetForced, "setValue(o,f) must have been called with f==true");
    }

    /**
     * Test for signalExternalUpdate
     */
    @Test
    public void testSignalExternalUpdate()
    {
        final AVMTestImpl avm1 = new AVMTestImpl();
        avm1.addChangeListener(e -> {
            assertSame(avm1, e.getSource(), "Event must come from the avm");
            assertFalse(avm1.isInSetValue(), "avm must not be in setValue");
            assertTrue(avm1.isSetForced(), "avm must be in forced mode");
        });
        avm1.signalExternalUpdate();

        final AVMTestImpl avm2 = new AVMTestImpl();
        ChangeEvent myEvent= new ChangeEvent(this);
        avm2.addChangeListener(e -> {
            assertSame(myEvent, e, "Event must be ours");
            assertSame(this, e.getSource(), "Event must come from us");
            assertFalse(avm2.isInSetValue(), "avm must not be in setValue");
            assertTrue(avm2.isSetForced(), "avm must be in forced mode");
        });
        avm2.signalExternalUpdate(myEvent);
    }

    /**
     * Tests setInSetValue, getInSetValue, and isSetForced
     */
    @Test
    public void testSetInSetValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.isInSetValue(), "Initially inSetValue must be false");
        assertFalse(avm.isSetForced(), "Initially isSetForced must be false");
        avm.setInSetValue(true, false);
        assertTrue(avm.isInSetValue(), "inSetValue must be true");
        assertFalse(avm.isSetForced(), "isSetForced must be false");
        avm.setInSetValue(false, true);
        assertFalse(avm.isInSetValue(), "inSetValue must be false");
        assertTrue(avm.isSetForced(), "isSetForced must be true");
        avm.setInSetValue(true, true);
        assertTrue(avm.isInSetValue(), "inSetValue must be true");
        assertTrue(avm.isSetForced(), "isSetForced must be true");
        avm.setInSetValue(false, false);
        assertFalse(avm.isInSetValue(), "inSetValue must be false");
        assertFalse(avm.isSetForced(), "isSetForced must be false");
    }

    /**
     * Tests {@link AbstractValueModel#setValue(boolean)}
     */
    @Test
    public void testSetValueBoolean()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue(true);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(Boolean.TRUE, avm.mValue, "setValue(o,f) must have been called with o==Boolean.TRUE");
        avm.reset();
        avm.setValue(false);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertSame(Boolean.FALSE, avm.mValue, "setValue(o,f) must have been called with o==Boolean.FALSE");
    }

    /**
     * Tests {@link AbstractValueModel#booleanValue()}.
     */
    @Test
    public void testBooleanValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = Boolean.TRUE;
        assertTrue(avm.booleanValue(), "booleanValue() must return true for value Boolean.TRUE");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = Boolean.FALSE;
        assertFalse(avm.booleanValue(), "booleanValue() must return false for value Boolean.FALSE");
        avm.mValue = "true";
        assertTrue(avm.booleanValue(), "booleanValue() must return true for value 'true'");
        avm.mValue = "false";
        assertFalse(avm.booleanValue(), "booleanValue() must return false for value 'false'");
        avm.mValue = "no value";
        assertFalse(avm.booleanValue(), "booleanValue() must return false for value 'no value'");
        try
        {
            avm.booleanValue();
        }
        catch (Exception ex)
        {
            fail("booleanValue() must not throw an Exception for non-null value");
        }
        avm.mValue = null;
        boolean avmBoolean= avm.booleanValue();
        assertFalse(avmBoolean, "booleanValue() must return false for value null");
    }

    /**
     * Tests {@link AbstractValueModel#setValue(int)}
     */
    @Test
    public void testSetValueInteger()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue(0);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(0, avm.mValue, "setValue(o,f) must have been called with o==Integer(0)");
        avm.reset();
        avm.setValue(Integer.MAX_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Integer.MAX_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Integer(Integer.MAX_VALUE)");
        avm.reset();
        avm.setValue(Integer.MIN_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Integer.MIN_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Integer(Integer.MIN_VALUE)");
    }

    /**
     * Tests {@link AbstractValueModel#intValue()}.
     */
    @Test
    public void testIntValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = 0;
        assertEquals(0, avm.intValue(), "intValue() must return 0 for value Integer(0)");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = Integer.MAX_VALUE;
        assertEquals(
                Integer.MAX_VALUE,
                avm.intValue(),
                "intValue() must return Integer.MAX_VALUE for value Integer(Integer.MAX_VALUE)");
        avm.mValue = Integer.MIN_VALUE;
        assertEquals(
                Integer.MIN_VALUE,
                avm.intValue(),
                "intValue() must return Integer.MIN_VALUE for value Integer(Integer.MIN_VALUE)");
        avm.mValue = "17";
        assertEquals(17, avm.intValue(), "intValue() must return 17 for value '17'");
        avm.mValue = "-1829371";
        assertEquals(-1829371, avm.intValue(), "intValue() must return -1829371 for value '-1829371'");
        avm.mValue = String.valueOf((long) Integer.MAX_VALUE + 1);
        try
        {
            avm.intValue();
            fail("intValue() must throw NumberFormatException for value '" + ((long) Integer.MAX_VALUE + 1) + '\'');
        }
        catch (NumberFormatException ex)
        {
            // correct
        }
        avm.mValue = "no value";
        try
        {
            avm.intValue();
            fail("intValue() must throw NumberFormatException for value 'no value'");
        }
        catch (NumberFormatException ex)
        {
            // correct
        }
        avm.mValue = null;
        int avmInt= avm.intValue();
        assertEquals(0, avmInt, "intValue() must return 0 for value null");
    }

    /**
     * Tests {@link AbstractValueModel#setValue(long)}
     */
    @Test
    public void testSetValueLong()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue((long) 0);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals((long) 0, avm.mValue, "setValue(o,f) must have been called with o==Long(0)");
        avm.reset();
        avm.setValue(Long.MAX_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Long.MAX_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Long(Long.MAX_VALUE)");
        avm.reset();
        avm.setValue(Long.MIN_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Long.MIN_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Long(Long.MIN_VALUE)");
    }

    /**
     * Tests {@link AbstractValueModel#longValue()}.
     */
    @Test
    public void testLongValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = (long) 0;
        assertEquals(0, avm.longValue(), "longValue() must return 0 for value Long(0)");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = Long.MAX_VALUE;
        assertEquals(
                Long.MAX_VALUE,
                avm.longValue(),
                "longValue() must return Long.MAX_VALUE for value Long(Long.MAX_VALUE)");
        avm.mValue = Long.MIN_VALUE;
        assertEquals(
                Long.MIN_VALUE,
                avm.longValue(),
                "longValue() must return Long.MIN_VALUE for value Long(Long.MIN_VALUE)");
        avm.mValue = "17";
        assertEquals(17, avm.longValue(), "longValue() must return 17 for value '17'");
        avm.mValue = "-1829371801";
        assertEquals(-1829371801, avm.longValue(), "longValue() must return -1829371801 for value '-1829371801'");
        avm.mValue = "no value";
        try
        {
            avm.longValue();
            fail("longValue() must throw NumberFormatException for value 'no value'");
        }
        catch (NumberFormatException ex)
        {
            // correct
        }
        avm.mValue = null;
        long avmLong= avm.longValue();
        assertEquals(0, avmLong, "longValue() must return 0 for value null");
    }

    /**
     * Tests {@link AbstractValueModel#setValue(float)}
     */
    @Test
    public void testSetValueFloat()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue((float) 0);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals((float) 0, avm.mValue, "setValue(o,f) must have been called with o==Float(0)");
        avm.reset();
        avm.setValue(Float.MAX_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Float.MAX_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Float(Float.MAX_VALUE)");
        avm.reset();
        avm.setValue(Float.MIN_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Float.MIN_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Float(Float.MIN_VALUE)");
    }

    /**
     * Tests {@link AbstractValueModel#floatValue()}.
     */
    @Test
    public void testFloatValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = (float) 0;
        assertEquals(0, avm.floatValue(), 0, "floatValue() must return 0 for value Float(0)");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = Float.MAX_VALUE;
        assertEquals(
                Float.MAX_VALUE,
                avm.floatValue(),
                0,
                "floatValue() must return Float.MAX_VALUE for value Float(Float.MAX_VALUE)");
        avm.mValue = Float.MIN_VALUE;
        assertEquals(
                Float.MIN_VALUE,
                avm.floatValue(),
                0,
                "floatValue() must return Float.MIN_VALUE for value Float(Float.MIN_VALUE)");
        avm.mValue = "17.75";
        assertEquals(17.75, avm.floatValue(), 0, "floatValue() must return 17.75 for value '17.75'");
        avm.mValue = String.valueOf(-5.15e-17);
        assertEquals(
                Float.parseFloat((String) avm.mValue),
                avm.floatValue(),
                0,
                "floatValue() must return " + -5.15e-17 + " for value '" + avm.mValue + '\'');
        avm.mValue = "no value";
        try
        {
            avm.floatValue();
            fail("floatValue() must throw NumberFormatException for value 'no value'");
        }
        catch (NumberFormatException ex)
        {
            // correct
        }
        avm.mValue = null;
        float avmFloat= avm.floatValue();
        assertEquals((float)0, avmFloat, "floatValue() must return 0 for value null");
    }

    /**
     * Tests {@link AbstractValueModel#setValue(double)}
     */
    @Test
    public void testSetValueDouble()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mSetValueCalled, "Initially, setValueCalled must be false");
        avm.setValue((double) 0);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals((double) 0, avm.mValue, "setValue(o,f) must have been called with o==Double(0)");
        avm.reset();
        avm.setValue(Double.MAX_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Double.MAX_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Double(Double.MAX_VALUE)");
        avm.reset();
        avm.setValue(Double.MIN_VALUE);
        assertTrue(avm.mSetValueCalled, "setValue(o,f) must have been called");
        assertEquals(
                Double.MIN_VALUE,
                avm.mValue,
                "setValue(o,f) must have been called with o==Double(Double.MIN_VALUE)");
    }

    /**
     * Tests {@link AbstractValueModel#doubleValue()}.
     */
    @Test
    public void testDoubleValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = (double) 0;
        assertEquals(0, avm.doubleValue(), 0, "floatValue() must return 0 for value Double(0)");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = Double.MAX_VALUE;
        assertEquals(
                Double.MAX_VALUE,
                avm.doubleValue(),
                0,
                "doubleValue() must return Double.MAX_VALUE for value Double(Double.MAX_VALUE)");
        avm.mValue = Double.MIN_VALUE;
        assertEquals(
                Double.MIN_VALUE,
                avm.doubleValue(),
                0,
                "doubleValue() must return Double.MIN_VALUE for value Double(Double.MIN_VALUE)");
        avm.mValue = "17.75";
        assertEquals(17.75, avm.doubleValue(), 0, "doubleValue() must return 17.75 for value '17.75'");
        avm.mValue = String.valueOf(-5.15e-17);
        assertEquals(
                Double.parseDouble((String) avm.mValue),
                avm.doubleValue(),
                0,
                "doubleValue() must return " + -5.15e-17 + " for value '" + avm.mValue + '\'');
        avm.mValue = "no value";
        try
        {
            avm.doubleValue();
            fail("doubleValue() must throw NumberFormatException for value 'no value'");
        }
        catch (NumberFormatException ex)
        {
            // correct
        }
        avm.mValue = null;
        double avmDouble= avm.doubleValue();
        assertEquals((double)0, avmDouble, "doubleValue() must return 0 for value null");
    }

    /**
     * Tests {@link AbstractValueModel#stringValue()}.
     */
    @Test
    public void testStringValue()
    {
        AVMTestImpl avm = new AVMTestImpl();
        assertFalse(avm.mGetValueCalled, "Initially, getValueCalled must be false");
        avm.mValue = "TestString";
        assertSame(avm.mValue, avm.stringValue(), "stringValue() must return reference of value");
        assertTrue(avm.mGetValueCalled, "getValue() must have been called");
        avm.mValue = 112358;
        assertEquals("112358", avm.stringValue(), "stringValue() must return '112358' for Integer(112358)");
        avm.mValue = null;
        avm.stringValue();
    }
}
