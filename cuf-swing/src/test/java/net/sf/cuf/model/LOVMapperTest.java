package net.sf.cuf.model;

import junit.framework.TestCase;

import java.util.List;
import java.util.Arrays;

/**
 * Tests {@link LOVMapper}.
 */
public class LOVMapperTest extends TestCase
{
    /**
     * Tests the basics of a LOVMapper.
     */
    public void testBasics()
    {
        ValueHolder     lofsHolder = new ValueHolder();
        ValueHolder     domainValue= new ValueHolder();
        LOVMapper       lovMapper  = new LOVMapper(lofsHolder, domainValue);
        SelectionInList sil        = new SelectionInList(lovMapper);
        String[] keys    = {"01", "02", "44"};
        String[] displays= {"M�nchen", "Hamburg", "Wien"};
        lofsHolder.setValue(new List[]{Arrays.asList(keys), Arrays.asList(displays)});

        assertEquals(-1, sil.getIndex());
        sil.selectionHolder().setValue(2);
        assertEquals(2, sil.getIndex());
        assertEquals("44", domainValue.getValue());
        domainValue.setValue("02");
        assertEquals(1, sil.getIndex());
    }
}
