package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * tests a few aspects of the {@link SelectionInList}
 */
public class SelectionInListTest
{

    @Test
    public void testSetValue()
    {
        ValueHolder<List<Object>> vh = new ValueHolder<>();
        SelectionInList<Object> sil = new SelectionInList( vh);
        List<Object> list = new ArrayList<>();
        assertNull( sil.getValue(), "value must be null");
        assertNull( vh.getValue(), "base value must be null");
        sil.setValue( list);
        assertSame( list, sil.getValue(), "value must be out list");
        assertSame( list, vh.getValue(), "base value must be our list");
    }

    @Test
    public void testSetIndex()
    {
        ValueHolder<List<Object>> vh = new ValueHolder();
        SelectionInList<Object> sil = new SelectionInList( vh);
        ValueModel<Integer> sh = sil.selectionHolder();
        CallbackTarget silChange = new CallbackTarget();
        sil.addChangeListener( silChange);
        CallbackTarget selectionChange = new CallbackTarget();
        sh.addChangeListener( selectionChange);
        assertEquals( -1, sh.intValue(), "no selection");
        try
        {
            sh.setValue( 0);
            fail( "illegal index must produce IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        List<Object> list = new ArrayList<>();
        vh.setValue( list);
        assertEquals( -1, sh.intValue(), "no selection");
        try
        {
            sh.setValue( 0);
            fail( "illegal index must produce IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        list.add( "Test");
        vh.signalExternalUpdate();
        assertEquals( -1, sh.intValue(), "no selection");
        sh.setValue( 0);
        assertEquals( 0, sh.intValue(), "selection correct");
        try
        {
            sh.setValue( 1);
            fail( "illegal index must produce IllegalArgumentException");
        }
        catch (IllegalArgumentException e)
        {
            // expected
        }
        vh.setValue(null);
        assertEquals( -1, sh.intValue(), "no selection");
    }

    @Test
    public void testSetValueEventsDefault()
    {
        ValueHolder<List<String>> vh = new ValueHolder();
        SelectionInList<String> sil = new SelectionInList( vh);
        ValueModel<Integer> sh = sil.selectionHolder();
        CallbackTarget silChange = new CallbackTarget();
        sil.addChangeListener( silChange);
        CallbackTarget selectionChange = new CallbackTarget();
        sh.addChangeListener( selectionChange);

        vh.setValue(new ArrayList<>());
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue(new ArrayList<>());
        assertEquals( -1, sh.intValue(), "no selection");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue(new ArrayList<>(), true);
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sil.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"), true);
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sil.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( new ArrayList());
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();
    }

    @Test
    public void testSetValueEventsKeepSelection()
    {
        ValueHolder<List<String>> vh = new ValueHolder();
        SelectionInList<String> sil = new SelectionInList( vh);
        sil.setKeepSelection(true);
        ValueModel<Integer> sh = sil.selectionHolder();
        CallbackTarget silChange = new CallbackTarget();
        sil.addChangeListener( silChange);
        CallbackTarget selectionChange = new CallbackTarget();
        sh.addChangeListener( selectionChange);

        vh.setValue( new ArrayList());
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue(new ArrayList<>());
        assertEquals( -1, sh.intValue(), "no selection");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue(new ArrayList<>(), true);
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sil.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sh.setValue( 1);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( 1, sh.intValue(), "selection correct");
        assertFalse( silChange.isStateChangedCalled(), "no notification for value change must have happened");
        assertFalse( selectionChange.isStateChangedCalled(), "no selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value1", "Value2"), true);
        assertEquals( 1, sh.intValue(), "selection correct");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( Arrays.asList("Value2", "Value1"), true);
        assertEquals( 0, sh.intValue(), "selection correct");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        sil.setValue( Arrays.asList("Value1", "Value2"));
        assertEquals( 1, sh.intValue(), "selection correct");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();

        vh.setValue( new ArrayList());
        assertEquals( -1, sh.intValue(), "no selection");
        assertTrue( silChange.isStateChangedCalled(), "notification for value change must have happened");
        assertTrue( selectionChange.isStateChangedCalled(), "selection change must have happened");
        silChange.reset(); selectionChange.reset();
    }

}
