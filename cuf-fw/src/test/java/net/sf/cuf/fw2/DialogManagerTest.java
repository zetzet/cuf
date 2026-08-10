package net.sf.cuf.fw2;

import net.sf.cuf.fw.Application;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * A test for the {@link DialogManager}.
 * Note: Right now only the {@link SimpleLifeCycle} calls in conjunction with Dcs are tested.
 * Other aspects are not tested at all.
 */
public class DialogManagerTest
{

    private DialogManager mDialogManager;
    private DialogManager.DialogCallback mMockCallback;
    private Application mMockApp;
    private DialogDc mMockDc;

    /**
     * Since the {@link DialogManager} removes the flag of the {@link SimpleLifeCycle#FORCE_CLOSE_KEY}
     * again, we store a copy of the parameters of the call to {@link SimpleLifeCycle#doPassivate(Map)}
     * here.
     */
    private Map<String, Object> mDoPassivateArgsFromMockDc;

    @BeforeEach
    public void setUp()
    {
        mMockApp = mock(Application.class);
        mDialogManager = new DialogManager(mMockApp);
        mMockCallback = mock(DialogManager.DialogCallback.class);
        mDialogManager.setCallback(mMockCallback);
        mMockDc = mock(DialogDc.class);
        mDoPassivateArgsFromMockDc = null;
        doNothing().when(mMockDc).doPassivate(Mockito.argThat((pArgs) -> {
            mDoPassivateArgsFromMockDc = new HashMap<>(pArgs);
            return true;
        }));
    }

    /**
     * tests the lifecycle call for opening an existing Dc
     */
    @Test
    public void testSimpleLifecycleOpen()
    {
        assertEquals(Collections.emptyList(), mDialogManager.getActiveDialogs());

        final Map<String, Object> openArgs = new HashMap<>();
        openArgs.put("dummy key", "dummy value");
        final OpenDialogEvent openDialogEvent = new OpenDialogEvent(this, mMockDc, openArgs);
        mDialogManager.postAppEvent(null, null, openDialogEvent);

        assertTrue(openDialogEvent.getDialogResults().isEmpty());
        verify(mMockDc, never()).init(any(), any());
        final Map<String, Object> expectedActivateMap = new HashMap<>(openArgs);
        expectedActivateMap.put(Application.APPLICATION_KEY, mMockApp);
        verify(mMockDc).doActivate(expectedActivateMap);
        verifyNoMoreInteractions(mMockDc);
        verify(mMockCallback).dialogOpened(mMockDc, expectedActivateMap);
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.singletonList(mMockDc), mDialogManager.getActiveDialogs());
    }

    /**
     * tests the lifecycle call for closing an existing Dc which returns
     * true for {@link SimpleLifeCycle#canPassivate()}
     */
    @Test
    public void testSimpleLifecycleClose()
    {
        openDialog(mMockDc);
        when(mMockDc.canPassivate()).thenReturn(true);

        final CloseDialogEvent closeDialogEvent = new CloseDialogEvent(this, mMockDc);
        mDialogManager.postAppEvent(null, null, closeDialogEvent);

        assertTrue(closeDialogEvent.getResult().isEmpty());
        verify(mMockDc).canPassivate();
        verify(mMockDc).doPassivate(Collections.emptyMap());
        assertEquals(Collections.singletonMap(SimpleLifeCycle.FORCE_CLOSE_KEY, true), mDoPassivateArgsFromMockDc);
        verifyNoMoreInteractions(mMockDc);
        verify(mMockCallback).dialogClosed(mMockDc, true, Collections.emptyMap());
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.emptyList(), mDialogManager.getActiveDialogs());
    }

    /**
     * tests the lifecycle call for closing an existing Dc which returns
     * false for {@link SimpleLifeCycle#canPassivate()}
     */
    @Test
    public void testSimpleLifecycleCloseRejected()
    {
        openDialog(mMockDc);
        when(mMockDc.canPassivate()).thenReturn(false);

        final CloseDialogEvent closeDialogEvent = new CloseDialogEvent(this, mMockDc);
        mDialogManager.postAppEvent(null, null, closeDialogEvent);

        assertNull(closeDialogEvent.getResult());
        verify(mMockDc).canPassivate();
        verifyNoMoreInteractions(mMockDc);
        verify(mMockCallback).dialogClosed(mMockDc, false, Collections.emptyMap());
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.singletonList(mMockDc), mDialogManager.getActiveDialogs());
    }

    /**
     * tests the lifecycle call for force closing an existing Dc
     */
    @Test
    public void testSimpleLifecycleForceClose()
    {
        openDialog(mMockDc);

        final CloseDialogEvent closeDialogEvent = new CloseDialogEvent(this, mMockDc, false, true);
        mDialogManager.postAppEvent(null, null, closeDialogEvent);

        // Note: canPassivate is not called
        assertTrue(closeDialogEvent.getResult().isEmpty());
        verify(mMockDc).doPassivate(Collections.emptyMap());
        assertEquals(Collections.singletonMap(SimpleLifeCycle.FORCE_CLOSE_KEY, true), mDoPassivateArgsFromMockDc);
        verifyNoMoreInteractions(mMockDc);
        verify(mMockCallback).dialogClosed(mMockDc, true, Collections.emptyMap());
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.emptyList(), mDialogManager.getActiveDialogs());
    }

    /**
     * tests the lifecycle call for closing an existing Dc with dispose
     */
    @Test
    public void testSimpleLifecycleCloseAndDispose()
    {
        openDialog(mMockDc);
        when(mMockDc.canPassivate()).thenReturn(true);

        final CloseDialogEvent closeDialogEvent = new CloseDialogEvent(this, mMockDc, true);
        mDialogManager.postAppEvent(null, null, closeDialogEvent);

        assertTrue(closeDialogEvent.getResult().isEmpty());
        verify(mMockDc).canPassivate();
        verify(mMockDc).doPassivate(Collections.emptyMap());
        verify(mMockDc).dispose(Collections.emptyMap());
        verifyNoMoreInteractions(mMockDc);
        verify(mMockCallback).dialogClosed(mMockDc, true, Collections.emptyMap());
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.emptyList(), mDialogManager.getActiveDialogs());
    }

    /**
     * tests the lifecycle call for canPassivate
     */
    @Test
    public void testSimpleLifecycleCanPassivate()
    {
        openDialog(mMockDc);
        when(mMockDc.canPassivate()).thenReturn(true);

        assertTrue(mDialogManager.canPassivate());

        verify(mMockDc).canPassivate();
        verifyNoMoreInteractions(mMockDc);
        verifyNoMoreInteractions(mMockCallback);
        assertEquals(Collections.singletonList(mMockDc), mDialogManager.getActiveDialogs());
    }

    /**
     * helper method to open the given dialog and make sure the mock's verify calls are checked
     * @param pMockDialogDc the dialog to open, a mock is expected
     */
    private void openDialog(final DialogDc pMockDialogDc)
    {
        assertEquals(Collections.emptyList(), mDialogManager.getActiveDialogs());
        final OpenDialogEvent openDialogEvent = new OpenDialogEvent(this, pMockDialogDc);
        mDialogManager.openDialog(openDialogEvent);
        verify(pMockDialogDc).doActivate(any());
        verify(mMockCallback).dialogOpened(eq(pMockDialogDc), any());
        verifyNoMoreInteractions(pMockDialogDc);
        verifyNoMoreInteractions(mMockCallback);
    }

}
