package net.sf.cuf.ui.table;

import javax.swing.JTable;

/**
 * This is the interface to setup a filter in a table
 */
public interface TableFilterPlugin
{
    /**
     * creates and integrates the table filter ui and logic.
     * This method is called when CUF parses the XML databinding and creates the table adapter
     * after the model has been set in the {@link JTable}.
     * @param pTable the table where the filter should integrate itself
     */
    void setupFilter(final JTable pTable);
}
