package net.sf.cuf.model.state;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * tests {@link CollectionFilledState}
 */
public class CollectionFilledStateTest
{

    @Test
    public void testCreation()
    {
        ValueHolder<Collection<?>> vm = new ValueHolder<>();
        CollectionFilledState state = new CollectionFilledState( vm);
        assertFalse( state.isEnabled(), "null value must lead to disabled");
    }

    @Test
    public void testNoCollection()
    {
        //noinspection rawtypes
        ValueHolder vm = new ValueHolder();
        //noinspection unchecked
        CollectionFilledState state = new CollectionFilledState( vm);
        //noinspection unchecked
        vm.setValue( "Test");
        assertFalse( state.isEnabled(), "String value must lead to disabled");
    }

    @Test
    public void testEmptyCollection()
    {
        ValueHolder<Collection<?>> vm = new ValueHolder<>();
        CollectionFilledState state = new CollectionFilledState( vm);
        vm.setValue( new ArrayList<>());
        assertFalse( state.isEnabled(), "empty collection value must lead to disabled");
    }

    @Test
    public void testFilledCollection()
    {
        ValueHolder<Collection<?>> vm = new ValueHolder<>();
        CollectionFilledState state = new CollectionFilledState( vm);
        List<String> list = new ArrayList<>();
        list.add( "Element");
        vm.setValue( list);
        assertTrue( state.isEnabled(), "filled collection value must lead to enabled");
    }

}
