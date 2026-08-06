package net.sf.cuf.csvviewfx.main;

import net.sf.cuf.csvviewfx.data.FilteredObservableList;
import net.sf.cuf.xfer.Request;

/**
 * Base interface for all our different load requests.
 */
public interface LoadDataRequest extends Request<FilteredObservableList>
{
}
