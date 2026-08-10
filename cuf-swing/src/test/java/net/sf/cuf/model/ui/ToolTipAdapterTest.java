package net.sf.cuf.model.ui;

import net.sf.cuf.model.ValueHolder;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests the {@link ToolTipAdapter}.
 */
public class ToolTipAdapterTest
{

    @Test
    public void testCreation()
    {
        ValueHolder<?> vh = new ValueHolder<>("test");
        JLabel component = new JLabel();
        new ToolTipAdapter( vh, component);
        assertEquals( "test", component.getToolTipText(), "initial tooltip must be correct");
    }

    /**
     * tests various values
     */
    @Test
    public void testValues()
    {
        ValueHolder<String> vh = new ValueHolder<>();
        JLabel component = new JLabel();
        new ToolTipAdapter( vh, component);
        assertNull( component.getToolTipText(), "null value must result in null tooltip");
        vh.setValue( "Tooltip");
        assertEquals( "Tooltip", component.getToolTipText(), "text value must be correct");
        vh.setValue( "");
        assertNull( component.getToolTipText(), "empty string must result in null tooltip");
    }

}
