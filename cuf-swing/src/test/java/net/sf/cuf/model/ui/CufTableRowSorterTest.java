package net.sf.cuf.model.ui;

import junit.framework.TestCase;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.util.Comparator;

/**
 * a test for parts of the {@link CufTableRowSorter}
 */
public class CufTableRowSorterTest extends TestCase
{

    /**
     * tests some situations with the {@link CufTableRowSorter#LEXICAL_COMPARATOR}.
     */
    public void testLexicalComparator()
    {
        Comparator comparator = CufTableRowSorter.LEXICAL_COMPARATOR;
        assertEquals(0,comparator.compare("", ""));
        assertTrue(0>comparator.compare("A", "B"));
        assertTrue(0<comparator.compare("B", "A"));
        assertEquals(0,comparator.compare(new ObjectWithExplicitToString(null), new ObjectWithExplicitToString(null)));
        assertTrue(0<comparator.compare(new ObjectWithExplicitToString("A"), new ObjectWithExplicitToString(null)));
        assertTrue(0>comparator.compare(new ObjectWithExplicitToString(null), new ObjectWithExplicitToString("B")));
    }

    public void testIsSorted()
    {
        TableModel model = new DefaultTableModel();
        CufTableRowSorter cufTableRowSorter= new CufTableRowSorter<>(model);
        assertFalse(cufTableRowSorter.isSorting());
    }

    /**
     * test class which returns an explicit value on {@link #toString()}
     */
    private static final class ObjectWithExplicitToString
    {
        private final String mToStringValue;

        public ObjectWithExplicitToString(String pToStringValue)
        {
            mToStringValue = pToStringValue;
        }

        @Override
        public String toString()
        {
            return mToStringValue;
        }
    }

}
