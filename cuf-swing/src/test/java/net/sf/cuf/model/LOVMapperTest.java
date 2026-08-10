package net.sf.cuf.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests {@link LOVMapper}.
 */
public class LOVMapperTest
{
    /**
     * Tests the basics of a LOVMapper.
     */
    @Test
    public void testBasics()
    {
        ValueHolder<List<?>[]>  lofsHolder = new ValueHolder<>();
        ValueHolder<String>     domainValue= new ValueHolder<>();
        LOVMapper       lovMapper  = new LOVMapper(lofsHolder, domainValue);
        SelectionInList sil        = new SelectionInList(lovMapper);
        String[] keys    = {"01", "02", "44"};
        String[] displays= {"München", "Hamburg", "Wien"};
        lofsHolder.setValue(new List[]{Arrays.asList(keys), Arrays.asList(displays)});

        assertEquals(-1, sil.getIndex());
        sil.selectionHolder().setValue(2);
        assertEquals(2, sil.getIndex());
        assertEquals("44", domainValue.getValue());
        domainValue.setValue("02");
        assertEquals(1, sil.getIndex());
    }
}
