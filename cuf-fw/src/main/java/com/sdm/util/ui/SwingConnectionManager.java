package com.sdm.util.ui;

import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.InvocationTargetException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JList;
import javax.swing.JTree;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.AbstractButton;
import javax.swing.ListSelectionModel;
import javax.swing.JTabbedPane;
import javax.swing.JSpinner;
import javax.swing.text.JTextComponent;
import javax.swing.text.Document;

/**
 * The SwingConnectionManager singelton makes the Swing callback handling
 * much more convenient. <br/>
 * Instead of bundeling all callbacks from the
 * various widgets in the actionPerformed()/stateChanged()/valueChanged()/
 * focusGained()/focusLost()/propertyChange()/changedUpdate()/insertUpdate()
 * removeUpdate() methods, and having a huge
 * if()else()if() cascade inside that method, with SwingConnectionManager
 * any method of a class that matches the
 * <ul>
 * <li>void <I>pMethodname</I>(java.awt.event.ActionEvent) or
 * <li>void <I>pMethodname</I>(javax.swing.event.ChangeEvent) or
 * <li>void <I>pMethodname</I>(javax.swing.event.TreeSelectionEvent) or
 * <li>void <I>pMethodname</I>(javax.swing.event.ListSelectionEvent) or
 * <li>void <I>pMethodname</I>(javax.swing.event.CaretEvent) or
 * <li>void <I>pMethodname</I>(java.awt.event.FocusEvent) or
 * <li>void <I>pMethodname</I>(java.beans.PropertyChangeEvent) or
 * <li>void <I>pMethodname</I>(java.swing.event.DocumentEvent) or
 * <li>void <I>pMethodname</I>()
 * </ul>
 * signature can be called.
 *
 * Currently SwingConnectionManager supports all Swing widgets that
 * provide an ActionEvent callback: JComboBox, all Buttons (derived from
 * AbstractButton), and all one line text fields (derived from JTextField).
 * It also provides support for ChangeEvent callbacks coming from JSlider's
 * or any Buttons (derived from AbstractButton), TreeSelectionEvent
 * callbacks coming from JTree's, ListSelectionEvent callbacks
 * coming from JTable's or JList's and CaretEvent callbacks coming from
 * one line text fields (derived from JTextField).<br/>
 * As a special case, the SwingConnectionManager maps both the focusGained()
 * as well as the focusLost() callbacks to a single method, because the
 * delivered FocusEvent contains all needed information to distinguish
 * between lost and gained focus.<br/>
 * Also as a special case the SwingConnectionManager maps all Document
 * related callbacks to a singe method, again because the event contains
 * all necessary information.
 * To support JavaBeans, the SwingConnectionManager also supports
 * propertyChange() callbacks.<br/>
 *
 * SwingConnectionManager can be used completly stand alone, but it
 * provides only "one half" of the dispatch work, that is the call back
 * from a UI element to a business logic object.<br/>
 * For the other half, that one that maps from business logic objects
 * to widgets, have a look at the SwingMapping or SwingXMLBuilder class.<br/>
 *
 * FIXME: currently only one object can be registered for any given
 *        source, registering a second will silently remove the
 *        first.
 *
 * @author    Jürgen Zeller, jzeller@jzeller.eu
 */
@SuppressWarnings({"UseOfSystemOutOrSystemErr"})
public class SwingConnectionManager implements
        ActionListener, ChangeListener,
        ListSelectionListener, TreeSelectionListener,
        CaretListener, FocusListener, PropertyChangeListener, DocumentListener
{
    /**
     * Source is a private class encapsulating one source object and
     * the event class that will be used by that source, so we have a key
     * in a hash map that distinguishes between the various events a souce
     * can deliver.
     */
    private static class Source
    {
        /** the source for the event */
        private Object   mSource;
        /** the event class of the event */
        private Class<?> mEventClass;

        /**
         * Create a new source.
         * @param pSource te source for the event, must not be null
         * @param pEventClass the class for the event, must not be null
         */
        Source(final Object pSource, final Class<?> pEventClass)
        {
            if (pSource==null)
                throw new IllegalArgumentException("source must not be null");
            if (pEventClass==null)
                throw new IllegalArgumentException("event class must not be null");

            mSource    = pSource;
            mEventClass= pEventClass;
        }

        /**
         * Return the source.
         * @return the source, never null
         */
        public Object getSource()
        {
            return mSource;
        }

        /**
         * Return the event class.
         * @return the event class, never null
         */
        public Class<?> getEventClass()
        {
            return mEventClass;
        }

        public boolean equals(final Object pObject)
        {
            if (pObject==this)
                return true;
            if (!(pObject instanceof Source))
                return false;

            Source source= (Source) pObject;
            return (source.mSource == mSource)            &&
                   (source.mEventClass.equals(mEventClass)  );
        }

        public int hashCode()
        {
            return (mSource.hashCode() | mEventClass.hashCode());
        }

        public String toString()
        {
            return mSource.toString() + mEventClass.toString();
        }
    }


    /**
     * Target is a private class encapsulating one target object and
     * its method, so we can store them together in a hash map.
     * A Target object also includes the information if the Swing Event
     * should be handed to the target method.
     */
    private static class Target
    {
        /** the target to call, never null */
        private Object  mTarget;
        /** the method for the target, never null */
        private Method  mMethod;
        /** flag if we deleiver the event during calling the target method */
        private boolean mNoEventInCallback;

        /**
         * Create a new target object.
         * @param pTarget the target, must not be null
         * @param pMethodName the event name, must not be null
         * @param pEventClass the class of the event, must not be null
         */
        Target(final Object pTarget, final String pMethodName, final Class<?> pEventClass)
        {
            if (pTarget==null)
                throw new IllegalArgumentException("target must not be null");
            if (pMethodName==null)
                throw new IllegalArgumentException("method name must not be null");
            if (pEventClass==null)
                throw new IllegalArgumentException("event class must not be null");

            try
            {
                mMethod= pTarget.getClass().getMethod(pMethodName, pEventClass);
                mNoEventInCallback= false;
            }
            catch (NoSuchMethodException e1)
            {
                try
                {
                    mMethod= pTarget.getClass().getMethod(pMethodName, NO_CLASS_ARGS);
                    mNoEventInCallback= true;
                }
                catch (NoSuchMethodException e2)
                {
                    throw new IllegalArgumentException("no method "+pMethodName+
                                                       " with the right signature found" +
                                                       " in class "+pTarget.getClass().getName());
                }
            }
            mTarget= pTarget;
        }

        /**
         * Return the target.
         * @return the target, never null
         */
        public Object getTarget()
        {
            return mTarget;
        }

        /**
         * Return the target method.
         * @return the target method, never null
         */
        public Method getMethod()
        {
            return mMethod;
        }

        /**
         * Return if we should deliver a event in the target method callback.
         * @return true if we deliver a event
         */
        public boolean isNoEventInCallback()
        {
            return mNoEventInCallback;
        }

        public boolean equals(final Object pObject)
        {
            if (pObject==this)
                return true;
            if (!(pObject instanceof Target))
                return false;

            Target target= (Target) pObject;
            return (target.mTarget == mTarget)                        &&
                   (target.mMethod.getName().equals(mMethod.getName())   );
        }

        public int hashCode()
        {
            return (mTarget.hashCode() | mMethod.hashCode());
        }

        public String toString()
        {
            return mTarget.toString() + mMethod.toString();
        }
    }

    /**********************************************************************/

    /**
     * mSourceToTarget provides a mapping from the Action/Change/... Event
     * source object including the Event class to the registered object
     * including the method we should callback.
     * key  : Source object containing Event source and Event class
     * value: Target object containing object and method
     */
    private final Map<Source, Target> mSourceToTarget= new HashMap<Source, Target>();

    /**
     * SwingConnectionManager is modeled as a singelton, and created at class
     * load time to avoid any race conditions.
     */
    private static final SwingConnectionManager SCM = new SwingConnectionManager();

    /** shared no class argument array. */
    private static final Class<?>[]  NO_CLASS_ARGS= {};

    /**
     * SwingConnectionManager is modeled as a singelton, so we have need
     * a private constructor.
     */
    private SwingConnectionManager()
    {
    }

    /**
     * This methods does the common part of the overloaded createActionConnection()
     * methods, that is error checking and creationg of a Target object containing
     * both the target object and a method object matching pMethodName.
     * It then stores the Target object in our source to target map.
     *
     * @param  pActionSource    the button/combo box/text field/... instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pActionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    private static void checkAndStoreActionTarget(final Object pActionSource,
                                                  final Object pTarget,
                                                  final String pMethodName)
    {
        if (pActionSource==null)
            throw new IllegalArgumentException("ActionSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");
        if (!Modifier.isPublic(pTarget.getClass().getModifiers()))
            throw new IllegalArgumentException("Target must be an object from a public class");

        /*
         * create Method and Target Object, the signature is either
         * void <pMethodname>(java.awt.event.ActionEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, ActionEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pActionSource, ActionEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }
    }


    /**
     * This methods provides callback dispatching for a Swing JComboBox.
     *
     * @param  pActionSource    the combo box instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pActionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createActionConnection(final JComboBox pActionSource,
                                              final Object pTarget,
                                              final String pMethodName)
    {
        // do common stuff
        checkAndStoreActionTarget(pActionSource, pTarget, pMethodName);

        // register the singelton as an action listener
        pActionSource.addActionListener(SCM);
    }

    /**
     * This methods provides callback dispatching for all Swing one-line text
     * fields (derived from javax.swing.JTextField).
     *
     * @param  pActionSource    the text field instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pActionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createActionConnection(final JTextField pActionSource,
                                              final Object     pTarget,
                                              final String     pMethodName)
    {
        // do common stuff
        checkAndStoreActionTarget(pActionSource, pTarget, pMethodName);

        // register the singelton as an action listener
        pActionSource.addActionListener(SCM);
    }

    /**
     * This methods provides callback dispatching for all Swing buttons (derived
     * from javax.swing.AbstractButton).
     *
     * @param  pActionSource    the button instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pActionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createActionConnection(final AbstractButton pActionSource,
                                              final Object         pTarget,
                                              final String         pMethodName)
    {
        // do common stuff
        checkAndStoreActionTarget(pActionSource, pTarget, pMethodName);

        // register the singelton as an action listener
        pActionSource.addActionListener(SCM);
    }


    /**
     * This methods provides callback dispatching for the DispatcherAction.
     * If the DispatcherAction is not needed, this method can safely be deleted.
     *
     * @param  pActionSource    the DispatcherAction instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pActionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createActionConnection(final DispatcherAction pActionSource,
                                              final Object           pTarget,
                                              final String           pMethodName)
    {
        // do common stuff
        checkAndStoreActionTarget(pActionSource, pTarget, pMethodName);

        // register the singelton as an action listener
        pActionSource.addActionListener(SCM);
    }


    /**
     * This methods does the common part of the overloaded createChangeConnection()
     * methods, that is error checking and creationg of a Target object containing
     * both the target object and a method object matching pMethodName.
     *
     * @param  pChangeSource    the button/slider instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    private static void checkAndStoreChangeTarget(final Object pChangeSource,
                                                  final Object pTarget,
                                                  final String pMethodName)
    {
        if (pChangeSource==null)
            throw new IllegalArgumentException("ChangeSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(javax.swing.event.ChangeEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, ChangeEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pChangeSource, ChangeEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }
    }

    /**
     * This methods provides callback dispatching for a Swing JSlider.
     *
     * @param  pChangeSource    the slider instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createChangeConnection(final JSlider pChangeSource,
                                              final Object  pTarget,
                                              final String  pMethodName)
    {
        // do common stuff
        checkAndStoreChangeTarget(pChangeSource, pTarget, pMethodName);

        // register the singelton as a change listener
        pChangeSource.addChangeListener(SCM);
    }

    /**
     * This methods provides callback dispatching for all Swing buttons (derived
     * from javax.swing.AbstractButton).
     *
     * @param  pChangeSource    the button instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createChangeConnection(final AbstractButton pChangeSource,
                                              final Object         pTarget,
                                              final String         pMethodName)
    {
        // do common stuff
        checkAndStoreChangeTarget(pChangeSource, pTarget, pMethodName);

        // register the singelton as a change listener
        pChangeSource.addChangeListener(SCM);
    }

    /**
     * This methods provides callback dispatching for a JTabbedPane.
     *
     * @param  pChangeSource    the tabbed pane instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createChangeConnection(final JTabbedPane    pChangeSource,
                                              final Object         pTarget,
                                              final String         pMethodName)
    {
        // do common stuff
        checkAndStoreChangeTarget(pChangeSource, pTarget, pMethodName);

        // register the singelton as a change listener
        pChangeSource.addChangeListener(SCM);
    }

    /**
     * This methods provides callback dispatching for a JSpinner.
     *
     * @param  pChangeSource    the spinner instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createChangeConnection(final JSpinner pChangeSource,
                                              final Object   pTarget,
                                              final String   pMethodName)
    {
        // do common stuff
        checkAndStoreChangeTarget(pChangeSource, pTarget, pMethodName);

        // register the singelton as a change listener
        pChangeSource.addChangeListener(SCM);
    }

    /**
     * This methods provides callback dispatching for JTree's.
     *
     * @param  pTreeSelectionSource the JTree instance triggering the callback
     * @param  pTarget              the target for the callback
     * @param  pMethodName          the method of pTarget we should call back
     * @throws IllegalArgumentException   if pTreeSelectionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createTreeSelectionConnection(final JTree  pTreeSelectionSource,
                                                     final Object pTarget,
                                                     final String pMethodName)
    {
        if (pTreeSelectionSource==null)
            throw new IllegalArgumentException("TreeSelectionSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(javax.swing.event.TreeSelectionEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, TreeSelectionEvent.class);


        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pTreeSelectionSource, TreeSelectionEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }

        // register the singelton as an action listener
        pTreeSelectionSource.addTreeSelectionListener(SCM);
    }


    /**
     * This methods does the common part of the overloaded createChangeConnection()
     * methods, that is error checking and creationg of a Target object containing
     * both the target object and a method object matching pMethodName.
     *
     * @param  pListSelectionSource the JList/JTable instance triggering the callback
     * @param  pTarget              the target for the callback
     * @param  pMethodName          the method of pTarget we should call back
     * @throws IllegalArgumentException   if pListSelectionSource or pTarget or
     *                                    pMethodName is null or pMethodName is not
     *                                    a method of pTarget with the right signature
     */
    private static void checkAndStoreListSelectionTarget(final Object pListSelectionSource,
                                                         final Object pTarget,
                                                         final String pMethodName)
    {
        if (pListSelectionSource==null)
            throw new IllegalArgumentException("ListSelectionSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(javax.swing.event.ListSelectionEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, ListSelectionEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pListSelectionSource, ListSelectionEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }
    }

    /**
     * This methods provides callback dispatching for JList's.
     *
     * @param  pListSelectionSource the JList instance triggering the callback
     * @param  pTarget              the target for the callback
     * @param  pMethodName          the method of pTarget we should call back
     * @throws IllegalArgumentException   if pListSelectionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createListSelectionConnection(final JList  pListSelectionSource,
                                                     final Object pTarget,
                                                     final String pMethodName)
    {
        // do common stuff
        checkAndStoreListSelectionTarget(pListSelectionSource,
                                         pTarget,
                                         pMethodName);

        // register the singelton as an action listener
        pListSelectionSource.addListSelectionListener(SCM);
    }

    /**
     * This methods provides callback dispatching for JTable's.
     *
     * @param  pListSelectionSource the JTable instance triggering the callback
     * @param  pTarget              the target for the callback
     * @param  pMethodName          the method of pTarget we should call back
     * @throws IllegalArgumentException   if pListSelectionSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createListSelectionConnection(final JTable pListSelectionSource,
                                                     final Object pTarget,
                                                     final String pMethodName)
    {
        // do common stuff
        checkAndStoreListSelectionTarget(pListSelectionSource.getSelectionModel(),
                                         pTarget,
                                         pMethodName);

        // register the singelton as an action listener
        pListSelectionSource.getSelectionModel().addListSelectionListener(SCM);

        /*
          We assume that only row selection is importent, when you also need
          column selection uncomment the following two statements:

        checkAndStoreListSelectionTarget(pListSelectionSource.getColumnModel().getSelectionModel(),
                                         pTarget,
                                         pMethodName);
        pListSelectionSource.getColumnModel().getSelectionModel().addListSelectionListener(SCM);

        */
    }


    /**
     * This methods provides callback dispatching for all Swing one-line text
     * fields (derived from JTextComponent).
     *
     * @param  pCaretSource     the text field instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pCaretSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createCaretConnection(final JTextComponent pCaretSource,
                                             final Object         pTarget,
                                             final String         pMethodName)
    {
        if (pCaretSource==null)
            throw new IllegalArgumentException("CaretSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(javax.swing.event.CaretEvent) or
         * void <pMethodname>() or
         */
        Target target= new Target(pTarget, pMethodName, CaretEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pCaretSource, CaretEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }

        // register the singelton as an caret listener
        pCaretSource.addCaretListener(SCM);
    }

    /**
     * This methods provides focus callback dispatching for all JComponent's.
     *
     * @param  pFocusSource     the Swing component triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pFocusSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createFocusConnection(final JComponent pFocusSource,
                                             final Object     pTarget,
                                             final String     pMethodName)
    {
        if (pFocusSource==null)
            throw new IllegalArgumentException("FocusSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(java.awt.event.FocusEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, FocusEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pFocusSource, FocusEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }

        // register the singelton as an focus listener
        pFocusSource.addFocusListener(SCM);
    }


    /**
     * This methods provides property change callback dispatching
     * for all JComponent's.
     *
     * @param  pPropertyChangeSource    the Swing component triggering the callback
     * @param  pTarget                  the target for the callback
     * @param  pMethodName              the method of pTarget we should call back
     * @throws IllegalArgumentException if pPropertyChangeSource or pTarget or pMethodName
     *                                  is null or pMethodName is not a method of pTarget
     *                                  with the right signature
     */
    public static void createPropertyChangeConnection(final JComponent pPropertyChangeSource,
                                                      final Object     pTarget,
                                                      final String     pMethodName)
    {
        if (pPropertyChangeSource==null)
            throw new IllegalArgumentException("PropertyChangeSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(java.beans.PropertyChangeEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, PropertyChangeEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pPropertyChangeSource, PropertyChangeEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }

        // register the singelton as an property change listener
        pPropertyChangeSource.addPropertyChangeListener(SCM);
    }

    /**
     * This methods does the common part of the overloaded createDocumentConnection()
     * methods, that is error checking and creating of a Target object containing
     * both the target object and a method object matching pMethodName.
     *
     * @param  pDocumentSource    the Document instance triggering the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    private static void checkAndStoreDocumentTarget(final Document pDocumentSource,
                                                    final Object   pTarget,
                                                    final String   pMethodName)
    {
        if (pDocumentSource==null)
            throw new IllegalArgumentException("DocumentSource must not be null");
        if (pTarget==null)
            throw new IllegalArgumentException("Target must not be null");
        if (pMethodName==null)
            throw new IllegalArgumentException("MethodName must not be null");

        /*
         * create Method and Target Object, the signature is always
         * void <pMethodname>(javax.swing.event.DocumentEvent) or
         * void <pMethodname>()
         */
        Target target= new Target(pTarget, pMethodName, DocumentEvent.class);

        // store the target Object in the singelton map
        synchronized (SCM.mSourceToTarget)
        {
            Source source= new Source(pDocumentSource, DocumentEvent.class);
            SCM.mSourceToTarget.put(source, target);
        }

        // register the singelton as an action listener
        pDocumentSource.addDocumentListener(SCM);
    }

    /**
     * This methods provides callback dispatching for the document of a
     * Swing JTextComponent.
     *
     * @param  pDocumentSource  the text component containing the document that will trigger the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createDocumentConnection(final JTextComponent pDocumentSource,
                                                final Object  pTarget,
                                                final String  pMethodName)
    {
        Document document= pDocumentSource.getDocument();

        // do common stuff
        checkAndStoreDocumentTarget(document, pTarget, pMethodName);
    }

    /**
     * This methods provides callback dispatching for a Document.
     *
     * @param  pDocumentSource  the text component containing the document that will trigger the callback
     * @param  pTarget          the target for the callback
     * @param  pMethodName      the method of pTarget we should call back
     * @throws IllegalArgumentException   if pChangeSource or pTarget or pMethodName is null
     *                                    or pMethodName is not a method of pTarget with
     *                                    the right signature
     */
    public static void createDocumentConnection(final Document pDocumentSource,
                                                final Object   pTarget,
                                                final String   pMethodName)
    {
        // do common stuff
        checkAndStoreDocumentTarget(pDocumentSource, pTarget, pMethodName);
    }

    /**
     * This methods removes all mappings pointing to the target object.
     * If there is no connection for this target, nothing happens.
     *
     * @param pTarget   the target all mappings should be removed from
     */
    public static void removeConnection(final Object pTarget)
    {
        synchronized (SCM.mSourceToTarget)
        {
            for (Iterator<Map.Entry<Source,Target>> it= SCM.mSourceToTarget.entrySet().iterator();
                 it.hasNext();)
            {
                Map.Entry<Source,Target> entry = it.next();
                Target                   target= entry.getValue();
                //noinspection ObjectEquality
                if (target.getTarget() == pTarget)
                {
                    Object   eventSource= entry.getKey().getSource();
                    Class<?> eventClass = entry.getKey().getEventClass();

                    if (eventSource instanceof AbstractButton)
                    {
                        ((AbstractButton)eventSource).removeActionListener(SCM);
                        ((AbstractButton)eventSource).removeChangeListener(SCM);
                        ((AbstractButton)eventSource).removeFocusListener (SCM);
                    }
                    // if DispatcherAction is not used, the following else if case can savely be removed
                    else if (eventSource instanceof DispatcherAction)
                    {
                        ((DispatcherAction)eventSource).removeActionListener(SCM);
                    }
                    else if (eventSource instanceof JComboBox)
                    {
                        ((JComboBox)eventSource).removeActionListener(SCM);
                        ((JComboBox)eventSource).removeFocusListener (SCM);
                    }
                    else if (eventSource instanceof JTextField)
                    {
                        ((JTextField)eventSource).removeActionListener(SCM);
                        ((JTextField)eventSource).removeCaretListener (SCM);
                        ((JTextField)eventSource).removeFocusListener (SCM);
                    }
                    else if (eventSource instanceof JSlider)
                    {
                        ((JSlider)eventSource).removeChangeListener(SCM);
                        ((JSlider)eventSource).removeFocusListener (SCM);
                    }
                    else if (eventSource instanceof JTree)
                    {
                        ((JTree)eventSource).removeTreeSelectionListener(SCM);
                        ((JTree)eventSource).removeFocusListener        (SCM);
                    }
                    else if (eventSource instanceof JList)
                    {
                        ((JList)eventSource).removeListSelectionListener(SCM);
                        ((JList)eventSource).removeFocusListener        (SCM);
                    }
                    else if (eventSource instanceof JTabbedPane)
                    {
                        ((JTabbedPane)eventSource).removeChangeListener(SCM);
                    }
                    else if (eventSource instanceof ListSelectionModel)
                    {
                        ((ListSelectionModel)eventSource).removeListSelectionListener(SCM);
                    }
                    else if (eventSource instanceof Document)
                    {
                        ((Document)eventSource).removeDocumentListener(SCM);
                    }
                    else if (eventClass.equals(FocusEvent.class))
                    {
                        ((JComponent)eventSource).removeFocusListener(SCM);
                    }
                    else if (eventClass.equals(PropertyChangeEvent.class))
                    {
                        ((JComponent)eventSource).removePropertyChangeListener(SCM);
                    }
                    else
                    {
                        // very strange, we just log a warning, so that any cleanup
                        // code doesn't get an exception
                        //noinspection StringContatenationInLoop
                        System.err.println("WARNING: SwingConnectionManager.removeConnection() "+
                            "internal error for target "+pTarget);
                    }
                    // remove the mapping
                    it.remove();
                }
            }
        }
    }

    /**
     * Make a call.
     * @param pTarget target for the call
     * @param pEvent event to deliver
     */
    private void makeCall(final Target pTarget, final Object pEvent)
    {
        // we know the target, let's dispatch the call
        try
        {
            Object[] args= (pTarget.isNoEventInCallback() ? null : new Object[]{pEvent});

            // doit: call the method
            pTarget.getMethod().invoke(pTarget.getTarget(), args);
        }
        catch (IllegalAccessException e)
        {
            // map e to a IllegalArgumentException
            throw new IllegalArgumentException(e.getMessage());
        }
        catch (InvocationTargetException e)
        {
            // map the cause of e to a IllegalArgumentException, if it is
            // not a RuntimeException or an Error
            Throwable cause= e.getTargetException();

            if (cause instanceof RuntimeException)
            {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error)
            {
                throw (Error) cause;
            }

            IllegalArgumentException iae=
                    new IllegalArgumentException(cause!=null ? cause.getMessage() : e.getMessage());
            iae.initCause(cause);
            throw iae;
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pAction to the registered
     * objekt.
     *
     * @param    pAction    event describing the action
     */
    public void actionPerformed(final ActionEvent pAction)
    {
        // get source of this event and check if we know it
        Object actionSource= pAction.getSource();
        Target target      = null;
        synchronized (mSourceToTarget)
        {
            if (actionSource!=null)
            {
                Source source= new Source(actionSource, ActionEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pAction);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.actionPerformed()" +
                " called from unknown source");
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pChange to the registered
     * objekt.
     *
     * @param    pChange    event describing the change
     */
    public void stateChanged(final ChangeEvent pChange)
    {
        // get source of this event and check if we know it
        Object changeSource= pChange.getSource();
        Target target      = null;
        synchronized (mSourceToTarget)
        {
            if (changeSource!=null)
            {
                Source source= new Source(changeSource, ChangeEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pChange);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.stateChanged()" +
                " called from unknown source");
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pTreeSelection to the registered
     * objekt.
     *
     * @param    pTreeSelection     event describing the new tree selection
     */
    public void valueChanged(final TreeSelectionEvent pTreeSelection)
    {
        // get source of this event and check if we know it
        Object treeSelectionSource= pTreeSelection.getSource();
        Target target             = null;
        synchronized (mSourceToTarget)
        {
            if (treeSelectionSource!=null)
            {
                Source source= new Source(treeSelectionSource, TreeSelectionEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pTreeSelection);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.valueChanged(TreeSelectionEvent)" +
                " called from unknown source");
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pListSelection to the registered
     * objekt.
     *
     * @param    pListSelection     event describing the new list selection
     */
    public void valueChanged(final ListSelectionEvent pListSelection)
    {
        // get source of this event and check if we know it
        Object listSelectionSource= pListSelection.getSource();
        Target target             = null;
        synchronized (mSourceToTarget)
        {
            if (listSelectionSource!=null)
            {
                Source source= new Source(listSelectionSource, ListSelectionEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pListSelection);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.valueChanged(ListSelectionEvent)" +
                " called from unknown source"+listSelectionSource);
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pCaret to the registered
     * objekt.
     *
     * @param    pCaret event describing the new caret position
     */
    public void caretUpdate(final CaretEvent pCaret)
    {
        // get source of this event and check if we know it
        Object caretSource= pCaret.getSource();
        Target target     = null;
        synchronized (mSourceToTarget)
        {
            if (caretSource!=null)
            {
                Source source= new Source(caretSource, CaretEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pCaret);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.caretUpdate(CaretEvent)" +
                " called from unknown source"+caretSource);
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     *
     * @param    pFocus event describing the new focus situation
     */
    public void focusGained(final FocusEvent pFocus)
    {
        focusLost(pFocus);
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     *
     * @param    pFocus event describing the new focus situation
     */
    public void focusLost(final FocusEvent pFocus)
    {
        // get source of this event and check if we know it
        Object focusSource= pFocus.getSource();
        Target target     = null;
        synchronized (mSourceToTarget)
        {
            if (focusSource!=null)
            {
                Source source= new Source(focusSource, FocusEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pFocus);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.focusLost/Gained(FocusEvent)" +
                " called from unknown source"+focusSource);
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     *
     * @param    pPropertyChange event describing the new property situation
     */
    public void propertyChange(final PropertyChangeEvent pPropertyChange)
    {
        // get source of this event and check if we know it
        Object propertyChangeSource= pPropertyChange.getSource();
        Target target              = null;
        synchronized (mSourceToTarget)
        {
            if (propertyChangeSource!=null)
            {
                Source source= new Source(propertyChangeSource, PropertyChangeEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pPropertyChange);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.propertyChange(PropertyChangeEvent)" +
                " called from unknown source"+propertyChangeSource);
        }
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     * @param    pDocumentEvent event describing the new document situation
     */
    public void insertUpdate(final DocumentEvent pDocumentEvent)
    {
        processDocumentChange(pDocumentEvent);
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     * @param    pDocumentEvent event describing the new document situation
     */
    public void removeUpdate(final DocumentEvent pDocumentEvent)
    {
        processDocumentChange(pDocumentEvent);
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     * @param    pDocumentEvent event describing the new document situation
     */
    public void changedUpdate(final DocumentEvent pDocumentEvent)
    {
        processDocumentChange(pDocumentEvent);
    }

    /**
     * This method is not part of the public API, it's internally used as
     * the Swing callback method and forwards pFocus to the registered
     * objekt.
     * @param    pDocumentEvent event describing the new document situation
     */
    private void processDocumentChange(final DocumentEvent pDocumentEvent)
    {
        // get source of this event and check if we know it
        Document documentEventSource= pDocumentEvent.getDocument();
        Target   target             = null;
        synchronized (mSourceToTarget)
        {
            if (documentEventSource!=null)
            {
                Source source= new Source(documentEventSource, DocumentEvent.class);
                target= mSourceToTarget.get(source);
            }
        }
        if (target!=null)
        {
            makeCall(target, pDocumentEvent);
        }
        else
        {
            // very strange, print at least a warning
            System.err.println(
                "WARNING: SwingConnectionManager.processDocumentChange(DocumentEvent)" +
                " called from unknown source"+documentEventSource);
        }
    }
}
