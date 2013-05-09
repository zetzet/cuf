package com.sdm.util.xfer;

/**
 * The dispatcher class provides static methods to produce and dispatch
 * a response object from a request object.
 * @deprecated this class is mainly for backwards compatibility, use
 * the Dispatcher interface and a DefaultDispatcher in new code.
 */
public class Dispatcher
{
    /** our real dispatcher */
    private static Dispatch sDispatcher= new DefaultDispatcher();

    /**
     * Private constructor to prohibit construction of Dispatcher objects.
     */
    private Dispatcher()
    {
    }

    /**
     * Return the current dispatcher.
     * @return the dispatcher, never null
     */
    public static Dispatch getDispatcher()
    {
        return sDispatcher;
    }

    /**
     * Set the current dispatcher.
     * @param pDispatcher the dispatcher, must not be null
     */
    public static void setDispatcher(final Dispatch pDispatcher)
    {
        if (pDispatcher==null)
            throw new IllegalArgumentException("dispatcher must not be null");
        sDispatcher = pDispatcher;
    }

    /**
     * Generate a response and and dispatch it in a new (seperate) thread.
     * @param pRequest the request
     */
    public static void asyncDispatch(final Request pRequest)
    {
        sDispatcher.asyncDispatch(pRequest);
    }

    /**
     * Generate a response in a new (seperate) thread and dispatch the
     * response in the EDT (event dispatch thread).
     * @param pRequest the request
     */
    public static void asyncDispatchInEDT(final Request pRequest)
    {
        sDispatcher.asyncDispatchInEDT(pRequest);
    }

    /**
     * Generate a response (includes delegate handling) but doesn't dispatch the response.
     * @param pRequest the request
     * @return the response
     */
    public static Response syncExecute(final Request pRequest)
    {
        return sDispatcher.syncExecute(pRequest);
    }

    /**
     * Generate a response and and dispatch it in the current thread.
     * @param pRequest the request
     */
    public static void syncDispatch(final Request pRequest)
    {
        sDispatcher.syncDispatch(pRequest);
    }
}
