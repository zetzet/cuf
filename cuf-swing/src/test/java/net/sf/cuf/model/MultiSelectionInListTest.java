package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * tests {@link MultiSelectionInList}
 */
public class MultiSelectionInListTest
{

    @Test
    public void testCreation()
    {
        {
            ValueModel<List<?>> baseListVM = new ValueHolder<>();
            MultiSelectionInList<?> multiSIL = new MultiSelectionInList<>(baseListVM);
            checkNoSelection(multiSIL);
        }

        {
            List<String> baseList = Arrays.asList("Some", "Values");
            ValueHolder<List<? extends String>> baseListVM = new ValueHolder<>(baseList);
            MultiSelectionInList<String> multiSIL = new MultiSelectionInList<>(baseListVM);
            checkNoSelection(multiSIL);
            multiSIL = new MultiSelectionInList<>(baseList);
            checkNoSelection(multiSIL);
        }
    }
    
    @Test
    public void testSelectionByIndex()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = Arrays.asList(obj0, obj1, obj2);
        baseListVM.setValue( baseList);
        
        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(0);
        checkSingleSelection( multiSIL, 0, obj0);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(1);
        checkSingleSelection( multiSIL, 1, obj1);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(2);
        checkSingleSelection( multiSIL, 2, obj2);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(1);
        checkSingleSelection( multiSIL, 1, obj1);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(0);
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        multiSIL.getSelectedIndexSetValueModel().getValue().add(2);
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
        multiSIL.getSelectedIndexSetValueModel().getValue().remove(1);
        checkDoubleSelection( multiSIL, 0, obj0, 2, obj2);
        multiSIL.getSelectedIndexSetValueModel().getValue().remove(0);
        checkSingleSelection( multiSIL, 2, obj2);
        multiSIL.getSelectedIndexSetValueModel().getValue().remove(2);
        checkNoSelection(multiSIL);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.setSelectedIndexes(Collections.singletonList(1));
        checkSingleSelection( multiSIL, 1, obj1);
        multiSIL.setSelectedIndexes(Collections.singletonList(2));
        checkSingleSelection( multiSIL, 2, obj2);
        multiSIL.setSelectedIndexes( Arrays.asList(0, 1));
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        multiSIL.setSelectedIndexes(Collections.emptyList());
        checkNoSelection( multiSIL);
        
    }
    
    @Test
    public void testSelectionByValue()
    {
        ValueModel<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = Arrays.asList(obj0, obj1, obj2);
        baseListVM.setValue( baseList);
        
        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkSingleSelection( multiSIL, 0, obj0);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj1);
        checkSingleSelection( multiSIL, 1, obj1);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj2);
        checkSingleSelection( multiSIL, 2, obj2);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        try
        {
            multiSIL.getSelectedValuesHolder().getValue().add(new NamedObject("obj2"));
            fail( "exception expected for unkown object");
        } 
        catch (RuntimeException expected)
        {
            // this is ok
        }
        checkNoSelection(multiSIL);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj1);
        checkSingleSelection( multiSIL, 1, obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(obj2);
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove( obj1);
        checkDoubleSelection( multiSIL, 0, obj0, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove(obj0);
        checkSingleSelection( multiSIL, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove( obj2);
        checkNoSelection(multiSIL);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        CallbackTarget selIndexCallbackTarget = new CallbackTarget();
        multiSIL.getSelectedIndexSetValueModel().addChangeListener( selIndexCallbackTarget);
        CallbackTarget selValueCallbackTarget = new CallbackTarget();
        multiSIL.getSelectedValuesHolder().addChangeListener( selValueCallbackTarget);
        checkNoSelection(multiSIL);
        assertFalse( selIndexCallbackTarget.isStateChangedCalled(), "no change notified");
        assertFalse( selValueCallbackTarget.isStateChangedCalled(), "no change notified");
        
        multiSIL.setSelectedElements(Collections.singletonList(obj1));
        checkSingleSelection( multiSIL, 1, obj1);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements(Collections.singletonList(obj2));
        checkSingleSelection( multiSIL, 2, obj2);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements( Arrays.asList(obj0, obj1));
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements(Collections.emptyList());
        checkNoSelection( multiSIL);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
    }
    
    @Test
    public void testSelectionByValueWithEquals()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = Arrays.asList(obj0, obj1, obj2);
        baseListVM.setValue( baseList);
        
        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add( new NamedObject( "obj0"));
        checkSingleSelection( multiSIL, 0, obj0);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add( new NamedObject( "obj1"));
        checkSingleSelection( multiSIL, 1, obj1);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add( new NamedObject( "obj2"));
        checkSingleSelection( multiSIL, 2, obj2);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        try
        {
            multiSIL.getSelectedValuesHolder().getValue().add( new NamedObject( "hugo"));
            fail( "exception expected for unkown object");
        } 
        catch (RuntimeException expected)
        {
            // this is ok
        }
        checkNoSelection(multiSIL);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(new NamedObject("obj1"));
        checkSingleSelection( multiSIL, 1, obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(new NamedObject("obj0"));
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(new NamedObject("obj2"));
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove(new NamedObject("obj1"));
        checkDoubleSelection( multiSIL, 0, obj0, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove(new NamedObject("obj0"));
        checkSingleSelection( multiSIL, 2, obj2);
        multiSIL.getSelectedValuesHolder().getValue().remove(new NamedObject("obj2"));
        checkNoSelection(multiSIL);
        
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        CallbackTarget selIndexCallbackTarget = new CallbackTarget();
        multiSIL.getSelectedIndexSetValueModel().addChangeListener( selIndexCallbackTarget);
        CallbackTarget selValueCallbackTarget = new CallbackTarget();
        multiSIL.getSelectedValuesHolder().addChangeListener( selValueCallbackTarget);
        checkNoSelection(multiSIL);
        assertFalse( selIndexCallbackTarget.isStateChangedCalled(), "no change notified");
        assertFalse( selValueCallbackTarget.isStateChangedCalled(), "no change notified");
        
        multiSIL.setSelectedElements(Collections.singletonList(new NamedObject("obj1")));
        checkSingleSelection( multiSIL, 1, obj1);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements(Collections.singletonList(new NamedObject("obj2")));
        checkSingleSelection( multiSIL, 2, obj2);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements( Arrays.asList(new NamedObject( "obj0"), new NamedObject( "obj1")));
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj1);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
        
        multiSIL.setSelectedElements(Collections.emptyList());
        checkNoSelection( multiSIL);
        assertTrue( selIndexCallbackTarget.isStateChangedCalled(), "change notified");
        assertTrue( selValueCallbackTarget.isStateChangedCalled(), "change notified");
        selIndexCallbackTarget.reset();
        selValueCallbackTarget.reset();
    }
    
    @Test
    public void testBaseListChange()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = new ArrayList<>( Arrays.asList(obj0, obj1, obj2));
        baseListVM.setValue( baseList);
        
        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkSingleSelection(multiSIL, 0, obj0);
        baseListVM.setValue(null);
        checkNoSelection(multiSIL);
        
        baseListVM.setValue( baseList);
        multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj2);
        multiSIL.getSelectedValuesHolder().getValue().add(obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
        baseList.remove( obj1);
        baseListVM.signalExternalUpdate();
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj2);
        Collections.reverse( baseList);
        baseListVM.signalExternalUpdate();
        checkDoubleSelection( multiSIL, 0, obj2, 1, obj0);
        baseList = Arrays.asList(obj1, obj0);
        baseListVM.setValue( baseList);
        checkSingleSelection( multiSIL, 1, obj0);
    }
    
    @Test
    public void testBaseListChangeWithEquals()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = new ArrayList<>( Arrays.asList(obj0, obj1, obj2));
        baseListVM.setValue( baseList);

        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator( MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkSingleSelection(multiSIL, 0, obj0);
        baseListVM.setValue(null);
        checkNoSelection(multiSIL);
        
        baseListVM.setValue( baseList);
        multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.setSelectionComparator(MultiSelectionInList.EQUALS_COMPARATOR);
        checkNoSelection(multiSIL);
        multiSIL.getSelectedValuesHolder().getValue().add(obj2);
        multiSIL.getSelectedValuesHolder().getValue().add(obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
        baseList.remove( obj1);
        baseListVM.signalExternalUpdate();
        checkDoubleSelection( multiSIL, 0, obj0, 1, obj2);
        Collections.reverse( baseList);
        baseListVM.signalExternalUpdate();
        checkDoubleSelection( multiSIL, 0, obj2, 1, obj0);
        NamedObject newObj0 = new NamedObject( "obj0");
        NamedObject newObj1 = new NamedObject( "obj1");
        baseList = Arrays.asList(newObj1, newObj0);
        baseListVM.setValue( baseList);
        checkSingleSelection( multiSIL, 1, newObj0);
    }
    
    @Test
    public void testSelectAll()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = new ArrayList<>( Arrays.asList(obj0, obj1, obj2));
        baseListVM.setValue( baseList);

        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        checkNoSelection(multiSIL);
        multiSIL.selectAll();
        checkTripleSelection( multiSIL, 0, obj0, 1, obj1, 2, obj2);
    }
    
    @Test
    public void testClearSelection()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject( "obj0");
        NamedObject obj1 = new NamedObject( "obj1");
        NamedObject obj2 = new NamedObject( "obj2");
        List<NamedObject> baseList = new ArrayList<>( Arrays.asList(obj0, obj1, obj2));
        baseListVM.setValue( baseList);

        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>( baseListVM);
        multiSIL.getSelectedValuesHolder().getValue().add( obj1);
        checkSingleSelection( multiSIL, 1, obj1);
        multiSIL.clearSelection();
        checkNoSelection(multiSIL);
    }
    
    @Test
    public void testMultipleIdenticalValuesInSelectedList()
    {
        // TODO
    }
    
    @Test
    public void testNullInList()
    {
        // TODO
    }
    
	/**
     * checks if the given selection is empty
     * @param pMultiSIL the selection VM
     */
    private void checkNoSelection( final MultiSelectionInList pMultiSIL)
    {
        SortedSet indexSet = (SortedSet) pMultiSIL.getSelectedIndexSetValueModel().getValue();
        List valueList = (List) pMultiSIL.getSelectedValuesHolder().getValue();
        assertTrue( indexSet.isEmpty(), "index set must be empty");
        assertTrue( valueList.isEmpty(), "list must be empty");
    }
    
    /**
     * checks if the selection contains correctly one element with
     * the given index and the given value
     * @param pMultiSIL the selection VM
     * @param pIndex the correct index
     * @param pObj the correct object
     */
    private void checkSingleSelection(final MultiSelectionInList pMultiSIL, final int pIndex, final Object pObj)
    {
        SortedSet indexSet = (SortedSet) pMultiSIL.getSelectedIndexSetValueModel().getValue();
        List valueList = (List) pMultiSIL.getSelectedValuesHolder().getValue();
        assertEquals( 1, indexSet.size(), "index set must be correct size");
        assertEquals( 1, valueList.size(), "list must be correct size");
        assertEquals( pIndex, ((Integer) indexSet.first()).intValue(), "index must be correct");
        assertSame( pObj, valueList.get(0), "list must have correct entry");
    }

    /**
     * checks if the selection contains correctly two element with
     * the given index and the given values
     * @param pMultiSIL the selection VM
     * @param pIndex0 the correct index for the first element
     * @param pObj0 the correct object for the first element
     * @param pIndex1 the correct index for the second element
     * @param pObj1 the correct object for the second element
     */
    private void checkDoubleSelection(final MultiSelectionInList<?> pMultiSIL, final int pIndex0, final Object pObj0, final int pIndex1, final Object pObj1)
    {
        SortedSet<Integer> indexSet = pMultiSIL.getSelectedIndexSetValueModel().getValue();
        List<Integer> indexAsList = new ArrayList<>( indexSet);
        List<?> valueList = pMultiSIL.getSelectedValuesHolder().getValue();
        assertEquals( 2, indexSet.size(), "index set must be correct size");
        assertEquals( 2, valueList.size(), "list must be correct size");
        assertEquals( pIndex0, indexAsList.get(0).intValue(), "index 0 must be correct");
        assertSame( pObj0, valueList.get(0), "list value 0 must be correct");
        assertEquals( pIndex1, indexAsList.get(1).intValue(), "index 1 must be correct");
        assertSame( pObj1, valueList.get(1), "list value 1 must be correct");
    }

    /**
     * checks if the selection contains correctly two element with
     * the given index and the given values
     * @param pMultiSIL the selection VM
     * @param pIndex0 the correct index for the first element
     * @param pObj0 the correct object for the first element
     * @param pIndex1 the correct index for the second element
     * @param pObj1 the correct object for the second element
     * @param pIndex2 the correct index for the third element
     * @param pObj2 the correct object for the third element
     */
    private void checkTripleSelection(final MultiSelectionInList<?> pMultiSIL, final int pIndex0, final Object pObj0, final int pIndex1, final Object pObj1, final int pIndex2, final Object pObj2)
    {
        SortedSet<Integer> indexSet = pMultiSIL.getSelectedIndexSetValueModel().getValue();
        List<Integer> indexAsList = new ArrayList<>( indexSet);
        List<?> valueList = pMultiSIL.getSelectedValuesHolder().getValue();
        assertEquals( 3, indexSet.size(), "index set must be correct size");
        assertEquals( 3, valueList.size(), "list must be correct size");
        assertEquals( pIndex0, indexAsList.get(0).intValue(), "index 0 must be correct");
        assertSame( pObj0, valueList.get(0), "list value 0 must be correct");
        assertEquals( pIndex1, indexAsList.get(1).intValue(), "index 1 must be correct");
        assertSame( pObj1, valueList.get(1), "list value 1 must be correct");
        assertEquals( pIndex2, indexAsList.get(2).intValue(), "index 2 must be correct");
        assertSame( pObj2, valueList.get(2), "list value 2 must be correct");
    }

    /**
     * tests if the selected values and indexes can be serialized
     */
    @Test
    public void testSerializationOfSelection()
    {
        ValueHolder<List<? extends NamedObject>> baseListVM = new ValueHolder<>();
        NamedObject obj0 = new NamedObject("obj0");
        NamedObject obj1 = new NamedObject("obj1");
        NamedObject obj2 = new NamedObject("obj2");
        List<NamedObject> baseList = new ArrayList<>(Arrays.asList(obj0, obj1, obj2));
        baseListVM.setValue(baseList);

        MultiSelectionInList<NamedObject> multiSIL = new MultiSelectionInList<>(baseListVM);
        multiSIL.getSelectedValuesHolder().getValue().add(obj0);
        multiSIL.getSelectedValuesHolder().getValue().add(obj1);
        multiSIL.getSelectedValuesHolder().getValue().add(obj2);

        List serializedValues = (List) attemptSerializationAndCheck(multiSIL
                .getSelectedValuesHolder().getValue());
        assertEquals(Arrays.asList(obj0, obj1, obj2), serializedValues);
        SortedSet serializedIndexes = (SortedSet) attemptSerializationAndCheck(multiSIL
                .getSelectedIndexSetValueModel().getValue());
        assertEquals(new TreeSet<>(Arrays.asList(0, 1, 2)), serializedIndexes);
    }

    /**
     * serializes and deserializes the given object
     * 
     * @param pValue the object to test 
     * @return the object after serialization and deserialization
     */
    private Object attemptSerializationAndCheck(Object pValue)
    {
        Object result;
        try
        {
            ByteArrayOutputStream bOut = new ByteArrayOutputStream();
            ObjectOutputStream oOut = new ObjectOutputStream(bOut);
            oOut.writeObject(pValue);
            oOut.close();
            ByteArrayInputStream bIn = new ByteArrayInputStream(bOut.toByteArray());
            ObjectInputStream oIn = new ObjectInputStream(bIn);
            result = oIn.readObject();
            oIn.close();
        }
        catch (ClassNotFoundException | IOException e)
        {
            throw new RuntimeException("Error in serialization: "+e,e);
        }
        return result;
    }

    private static class NamedObject implements Serializable 
    {
        private final String mName;
        public NamedObject( final String pName)
        {
            mName = pName;
        }
        public String toString()
        {
            return mName;
        }
        public int hashCode()
        {
            return mName.hashCode();
        }
        public boolean equals(final Object pObj)
        {
            return mName.equals( ((NamedObject)pObj).mName);
        }
    }
}
