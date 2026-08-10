package net.sf.cuf.model.converter;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the {@link ListFilterConverter}
 */
public class ListFilterConverterTest
{

    /**
     * tests a converter with no filter
     */
    @Test
    public void testNoFilter()
    {
        ValueHolder valueHolder = new ValueHolder<>();
        ListFilterConverter listFilterConverter = new ListFilterConverter( valueHolder);
        // null value
        assertNull( listFilterConverter.getValue(), "null must be passed through");
        // empty list
        valueHolder.setValue(new ArrayList());
        assertTrue( ((List)listFilterConverter.getValue()).isEmpty(), "empty list must be passed through");
        // list with values
        List baseList = Arrays.asList("Hugo Boss", "Sony Entertainment", "sd&m");
        valueHolder.setValue( baseList);
        assertEquals( baseList, listFilterConverter.getValue(), "list must be passed through");
    }

    /**
     * tests a converter with a filter
     */
    @Test
    public void testWithFilter()
    {
        ValueHolder valueHolder = new ValueHolder();
        ListFilterConverter listFilterConverter = new ListFilterConverter( valueHolder);
        listFilterConverter.setFilter(pEntry -> ((String)pEntry).length() > 4);
        // null value
        assertNull( listFilterConverter.getValue(), "null must be passed through");
        // empty list
        valueHolder.setValue(new ArrayList());
        assertTrue( ((List)listFilterConverter.getValue()).isEmpty(), "empty list must be passed through");
        // list with values
        List baseList = Arrays.asList("Hugo Boss", "Sony Entertainment", "sd&m");
        valueHolder.setValue( baseList);
        List targetList = Arrays.asList("Hugo Boss", "Sony Entertainment");
        assertEquals( targetList, listFilterConverter.getValue(), "list must be filtered");
    }

}
