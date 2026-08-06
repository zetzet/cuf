package net.sf.cuf.csvview.browse;

import net.sf.cuf.csvview.util.FilteredTableModel;
import net.sf.cuf.xfer.Request;

/**
 * Base interface for all our different load requests.
 */
public interface LoadDataRequest extends Request<FilteredTableModel>
{
}
