package net.sf.cuf.fw;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Test to check if our exception handling works.
 */
public class EDTExceptionUtilTest
{
    /** null or the captured EDT exception */
    private Throwable mThrowable;

    /** message for our NPE */
    private static final String MESSAGE= "EDTExceptionUtilTest";

    /**
     * Test if a NPE in the EDT is reported correctly.
     * @throws InterruptedException should not be thrown
     */
    @Test
    public void testEDTException() throws InterruptedException
    {
        Thread.UncaughtExceptionHandler oldHandler= Thread.getDefaultUncaughtExceptionHandler();


        // given
        EDTExceptionUtil.install();
        EDTExceptionUtil.setFatalErrorReporter(this::captureFatalError);
        final JButton button= new JButton();
        button.addActionListener(pActionEvent -> {
            throw new NullPointerException(MESSAGE);
        });

        // when
        SwingUtilities.invokeLater(button::doClick);
        // ugly, but o.k.
        Thread.sleep(500);

        // then
        assertNotNull(mThrowable, "no exception was captured");
        assertEquals(NullPointerException.class, mThrowable.getClass(), "wrong exception type");
        assertEquals(MESSAGE, mThrowable.getMessage(), "wrong exception message");

        Thread.setDefaultUncaughtExceptionHandler(oldHandler);
    }

    private void captureFatalError(final Throwable pThrowable)
    {
        mThrowable= pThrowable;
    }
}
