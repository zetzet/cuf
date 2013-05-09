package com.sdm.util.ui.fw2;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.InputVerifier;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;

import com.sdm.util.appevent.AppEvent;
import com.sdm.util.appevent.AppEventSupport;
import com.sdm.util.appevent.AppEventUtil;
import com.sdm.util.appevent.BindEvent;
import com.sdm.util.ui.fw.Dc;

/**
 * The AbstractAppPc implements the common stuff of the AppPc interface.
 * The abstract implementation supports the handling of
 * <ul>
 * <li>a menu bar,
 * <li>a button bar,
 * <li>a status line and
 * <li>the blocking/unblocking of the UI
 * </ul>
 * via the
 * <ul>
 * <li>MenuToolBarEvent,
 * <li>BlockEvent and
 * <li>ShowStatusEvent
 * </ul>
 * AppEvent's.
 * A project specific AppPc is usally derived from AbstractAppPc and
 * must only (optionally) set the mMenuBar, mToolBar and mStatusLabel
 * members in its init() method.
 */
public abstract class AbstractAppPc implements AppPc
{
    /** The separator of menu names */
    public static final String SEPARATOR = "/";

    /** The next object in the AppEvent responder chain. */
    protected AppEventSupport   mAppEventSupport;

    /** Null or the toolbar we manage (must be set by the derived class). */
    protected JToolBar          mToolBar;
    /** Null or the menubar we manage (must be set by the derived class). */
    protected JMenuBar          mMenuBar;
    /** Maps between a menu name (this is the component name, not the displayed text!)
     * and the actual menu.
     * key: hierarchical menu name as String, value: MenuElement object */
    protected Map<String,JMenuItem> mMenuMap= new HashMap<String,JMenuItem>();

    /** Null or the JFrame/JDialog container to manage for block/unblock events
     * (must be set by the derived class). */
    protected Object            mFrameOrDialog;
    // helper for the block/unblock stuff
    private   GlassPane         mGlassPane= new GlassPane();
    // null or the last focused component before blocking
    private   Component         mLastFocusOwner;

    /** Null or the label we use for status text events
     * (must be set by the derived class). */
    protected JLabel            mStatusLabel;

    /**
     * This method is called by the dialog controller peer during
     * the initialisation phase of an application.<br/>
     *
     * @param pDc our peer dialog controller, must implement AppEventSupport
     * @param pArgs variable argument list modeled as a key/value map,
     *              never null.
     */
    public void init(final Dc pDc, final Map<String, ? super Object> pArgs)
    {
        mAppEventSupport= (AppEventSupport)pDc;

        // register ourselfs for changes in the menu/toolbar structure
        BindEvent bindMenuToolBar= new BindEvent(this, "menuToolbarChanged",
                                                 MenuToolBarEvent.class);
        postAppEvent(bindMenuToolBar );

        // register ourselfs for handling gui blocking/unblocking
        BindEvent bindBlock = new BindEvent(this, "blockChanged",
                                            BlockEvent.class);
        postAppEvent(bindBlock);

        // register ourselfs for status text handling
        BindEvent bindShowStatus= new BindEvent(this, "statusChanged",
                                                ShowStatusEvent.class);
        postAppEvent(bindShowStatus);
    }

    /**
     * Process/Dispatch an AppEvent.
     *
     * @param pAppEvent event that should be routed/processes
     * @throws IllegalArgumentException if pAppEvent is null
     */
    public void postAppEvent(AppEvent pAppEvent)
    {
        AppEventUtil.postAppEvent(mAppEventSupport, pAppEvent);
    }

    /**
     * Handling of the MenuToolBarEvent. We assume that the derived class
     * has initialized mToolBar, mMenuBar and mMenuMap.
     * @param pEvent the event with added/removed toolbar/menu entries
     */
    public void menuToolbarChanged(MenuToolBarEvent pEvent)
    {
        boolean delete= pEvent.isDelete();

        /*
         * toolbar stuff
         */
        if (mToolBar!=null)
        {
            List toolBarButtons= pEvent.getToolBarButtons();
            for (int i= 0, n= toolBarButtons.size(); i < n; i++)
            {
                Component  component= (Component) toolBarButtons.get(i);
                if (delete)
                {
                    mToolBar.remove(component);
                }
                else
                {
                    mToolBar.add(component);
                }
                mToolBar.repaint();
            }
        }
        else
        {
            if (pEvent.getToolBarButtons().size()>0)
            {
                System.err.println("derived class forgot to set our tool bar");
            }
        }

        /*
         * menu stuff
         */
        if (mMenuBar!=null)
        {
            Map insertionMap = pEvent.getMenuInsertionIndeces();

            // loop over all menus to be added/removed
            Iterator it = pEvent.getMenus().entrySet().iterator();
            while (it.hasNext())
            {
                Map.Entry entry = (Map.Entry) it.next();
                Object    key   = entry.getKey();
                Object    value = entry.getValue();

                // check key/value
                if (!(key instanceof String))
                {
                    throw new IllegalArgumentException("menuItem key is not a string but "+ key);
                }
                if (!((value instanceof List) || (value instanceof JMenuItem)))
                {
                    throw new IllegalArgumentException("menuItem value is not a List/JMenuItem but "
                                                       + value+", the key was "+key);
                }
                String fullParentMenuName= (String)key;
                if (!fullParentMenuName.startsWith(SEPARATOR))
                {
                    throw new IllegalArgumentException("menuItem name must start with a "
                                                       + SEPARATOR);
                }

                // if we have just on entry, make a list out of it to simplify the code below
                List<JMenuItem> menuItems;
                if (value instanceof JMenuItem)
                {
                    menuItems= new ArrayList<JMenuItem>(1);
                    menuItems.add((JMenuItem)value);
                }
                else
                {
                    menuItems= (List<JMenuItem>)value;
                }

                // iterate over all items to be added/removed
                for (int i = 0, n = menuItems.size(); i < n; i++)
                {
                    JMenuItem menuItem = menuItems.get(i);

                    // search our parent menuItem
                    if (!mMenuMap.containsKey(fullParentMenuName) &&
                        !fullParentMenuName.equals(SEPARATOR)        )
                    {
                        throw new IllegalArgumentException(
                                "could not add/delete menuItem for parent " + fullParentMenuName);
                    }

                    // update our menuItem map if we add a named menu
                    if ((menuItem instanceof JMenu) && (menuItem.getName()!=null))
                    {
                        String menuName;
                        if (fullParentMenuName.endsWith(SEPARATOR))
                        {
                            menuName= fullParentMenuName + menuItem.getName();
                        }
                        else
                        {
                            menuName= fullParentMenuName + SEPARATOR + menuItem.getName();
                        }
                        if (delete)
                        {
                            mMenuMap.remove(menuName);
                        }
                        else
                        {
                            if (mMenuMap.containsKey( menuName))
                            {
                                // the menu to add is already known - we ignore the add request.
                                // At some later point in time we could try an intelligent merge between
                                // the existing and the new menu, but that is fairly complicated.
                                continue;
                            }
                            else
                            {
                                mMenuMap.put(menuName, menuItem);
                            }
                        }
                    }
                    // special handling for top-level menus
                    if (fullParentMenuName.equals(SEPARATOR))
                    {
                        if (delete)
                        {
                            mMenuBar.remove(menuItem);
                        }
                        else
                        {
                            int index= 0;
                            if (insertionMap.containsKey(fullParentMenuName))
                            {
                                index= ((Integer)insertionMap.get(fullParentMenuName)).intValue();
                            }
                            if (index>0)
                            {
                                // adjust the logical to the real index
                                index--;
                                mMenuBar.add(menuItem, index);
                            }
                            else if (index<0)
                            {
                                // adjust the logical to the real index
                                index= mMenuBar.getComponentCount()+index+1;
                                mMenuBar.add(menuItem, index);
                            }
                            else
                            {
                                mMenuBar.add(menuItem);
                            }
                        }
                        mMenuBar.repaint();
                    }
                    else
                    {
                        // handle normal menus
                        JMenu parentMenu = (JMenu) mMenuMap.get(fullParentMenuName);
                        if (delete)
                        {
                            parentMenu.remove(menuItem);
                        }
                        else
                        {
                            int index= 0;
                            if (insertionMap.containsKey(fullParentMenuName))
                            {
                                index= ((Integer)insertionMap.get(fullParentMenuName)).intValue();
                            }
                            if (index>0)
                            {
                                // adjust the logical to the real index
                                index--;
                                parentMenu.add(menuItem, index);
                            }
                            else if (index<0)
                            {
                                // adjust the logical to the real index
                                index= parentMenu.getComponentCount()+index+1;
                                parentMenu.add(menuItem, index);
                            }
                            else
                            {
                                parentMenu.add(menuItem);
                            }
                        }
                    }

                }
            }
        }
        else
        {
            if (pEvent.getMenus().size()>0)
            {
                System.err.println("derived class forgot to set our menu bar");
            }
        }
    }

    /**
     * Handling of BlockEvent's. We assume that the derived class
     * has initialized mFrame, otherwise we do nothing.
     * @param pEvent the event with the block information
     */
    public void blockChanged(BlockEvent pEvent)
    {
        // check if we can do something at all
        JFrame  frame = null;
        JDialog dialog= null;
        if (mFrameOrDialog instanceof JFrame)
        {
            frame=(JFrame)mFrameOrDialog;
        }
        else if (mFrameOrDialog instanceof JDialog)
        {
            dialog=(JDialog)mFrameOrDialog;
        }
        if ((frame==null) && (dialog==null))
        {
            System.err.println("derived class forgot to set our frame/dialog");
            return;
        }


        if ((frame!=null)  && (frame.getGlassPane()!=mGlassPane))
        {
            frame.setGlassPane(mGlassPane);
        }
        if ((dialog!=null)  && (dialog.getGlassPane()!=mGlassPane))
        {
            dialog.setGlassPane(mGlassPane);
        }

        if (pEvent.isBlock())
        {
            mGlassPane.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            mGlassPane.setVisible(true);
            mLastFocusOwner= (frame!=null) ? frame.getFocusOwner() : dialog.getFocusOwner();
            mGlassPane.requestFocus();
        }
        else
        {
            mGlassPane.setCursor(Cursor.getDefaultCursor());
            mGlassPane.setVisible(false);
            if (mLastFocusOwner != null)
            {
                if (mLastFocusOwner instanceof JComponent)
                {
                    if (((JComponent)mLastFocusOwner).isRequestFocusEnabled())
                    {
                        mLastFocusOwner.requestFocus();
                    }
                }
                else
                {
                    if (mLastFocusOwner.isEnabled())
                    {
                        mLastFocusOwner.requestFocus();
                    }
                }
            }
        }
    }

    /**
     * Handling of ShowStatusEvent 's. We assume that the derived class
     * has initialized mStatusLabel, otherwise we do nothing.
     * @param pEvent the event with the status text information
     */
    public void statusChanged(ShowStatusEvent pEvent)
    {
        if (mStatusLabel!=null)
        {
            mStatusLabel.setText(pEvent.getStatusText());
        }
        else
        {
            System.err.println("derived class forgot to set our status label");
        }
    }

    /**
     * Called from the AppDc peer to cleanup all resources.
     * The base implementation does nothing.
     * @param pArgs arguments, key is a String,
     *              value is any suitable objekt for the key
     */
    public void dispose(final Map<String, ? super Object> pArgs)
    {
    }

    /**
     * Small helper class for the block/unblock stuff.
     */
    private static class GlassPane extends JComponent
    {
        GlassPane()
        {
            // handle all mouse events by ignoring them
            addMouseListener(new MouseAdapter() { });

            // disable tab handling
            setNextFocusableComponent(this);

            // Install a focus listener that refocuses the the glass pane
            // if the focus should go to another component of the same window
            // while the glass pane is visible.
            addFocusListener( new FocusListener() {

                public void focusGained(FocusEvent e)
                {
                    // do nothing
                }

                public void focusLost(FocusEvent e)
                {
                    if (isVisible())
                    {
                        if (e.getOppositeComponent()!=null)
                        {
                            if (SwingUtilities.getRoot( GlassPane.this) ==
                                SwingUtilities.getRoot( e.getOppositeComponent()))
                            {
                                requestFocus();
                            }
                        }
                    }
                }
            });

            // And set up an input verifier to deny any focus changes
            // done through the JComponent.requestFocus().
            // Having an InputVerifier return false when the component is visible
            // denies the focus change.
            setInputVerifier( new InputVerifier() {

                public boolean verify(JComponent input)
                {
                    return !isVisible();
                }

                public boolean shouldYieldFocus(JComponent input)
                {
                    return !isVisible();
                }
            });
        }

        /**
         *  Consume all key events.
         */
        protected void processKeyEvent(KeyEvent e)
        {
            e.consume();
        }
    }
}
