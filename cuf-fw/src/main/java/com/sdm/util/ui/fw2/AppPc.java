package com.sdm.util.ui.fw2;

import com.sdm.util.appevent.AppEventSupport;
import com.sdm.util.ui.fw.Pc;

/**
 * A AppPc enhances the basic Pc interface with support for AppEvent's
 * and an enhanced life cycle.
 */
public interface AppPc extends Pc, AppEventSupport, Disposable
{
}
