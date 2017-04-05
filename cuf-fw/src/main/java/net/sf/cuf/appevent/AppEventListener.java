package net.sf.cuf.appevent;

/**
 * A AppEventListener is a interface that is used to deliver app events.
 */
@FunctionalInterface
public interface AppEventListener<T extends AppEvent>
{
    /**
     * The callback method to be called.
     *
     * @param pAppEvent the app event to deliver, passed to the callback.
     */
    void callback(T pAppEvent);
}
