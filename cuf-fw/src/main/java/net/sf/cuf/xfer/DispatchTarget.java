package net.sf.cuf.xfer;

/**
 * A DispatchTarget is a interface that is used to deliver the response of a request.
 */
@FunctionalInterface
public interface DispatchTarget<T>
{
    /**
     * The callback method to be called.
     *
     * @param pResponse the response, passed to the callback.
     */
    void callback(Response<T> pResponse);
}
