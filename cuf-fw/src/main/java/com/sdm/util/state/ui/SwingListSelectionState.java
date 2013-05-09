package com.sdm.util.state.ui;

import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.JComboBox;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

/**
 * The SwingListSelectionState class models a State with the ListSelectionModel
 * of a Swing JTable or JList as the state source. The value of
 * the state is determined by comparing the ListSelectionModel's
 * selection with a user-defined selection index.
 * If the user-defined index is contained in the ListSelectionModel's
 * selection, the state is true.
 */
public class SwingListSelectionState extends AbstractSwingState implements ListSelectionListener, ActionListener
{
    /** The marker for no selection. */
    public static final int NO_SELECTION = -1;

    /** the selection we monitor, only null when mComboBoxModel is not null */
    private ListSelectionModel mListSelectionModel;
    /** the combo box we monitor, only null when mListSelectionModel is not null */
    private JComboBox          mComboBox;
    /** user provided index we check against, the default is NO_SELECTION */
    private int                mListIndex;


    /**
     * Creates a new state, using the selection model of the handed list
     * as its state source.
     * If the selection contains NO_SELECTION, then the
     * state is true.
     * @param pList list we take the selection model from, must not be null
     */
    public SwingListSelectionState(final JList pList)
    {
        this(pList, NO_SELECTION);
    }

    /**
     * Creates a new state, using the selection model of the handed list
     * as its state source.
     * If the selection contains pIndex, then the state is true.
     * @param pList list we take the selection model from, must not be null
     * @param pIndex user-provided index we check the selection against
     */
    public SwingListSelectionState(final JList pList, final int pIndex)
    {
        super();
        if (pList == null)
        {
            throw new IllegalArgumentException("JList must not be null");
        }
        init(pList.getSelectionModel(), pIndex);
    }

    /**
     * Creates a new state, using the selection model of the handed table
     * as its state source.
     * If the selection contains NO_SELECTION, then the
     * state is true.
     * @param pTable table we take the selection model from, must not be null
     */
    public SwingListSelectionState(final JTable pTable)
    {
        this(pTable, NO_SELECTION);
    }

    /**
     * Creates a new state, using the selection model of the handed table
     * as its state source.
     * If the selection contains pIndex, then the state is true.
     * @param pTable table we take the selection model from.
     * @param pIndex user-provided index we check the selection against
     */
    public SwingListSelectionState(final JTable pTable, final int pIndex)
    {
        super();
        if (pTable == null)
        {
            throw new IllegalArgumentException("JTable must not be null");
        }
        init(pTable.getSelectionModel(), pIndex);
    }

    /**
     * Creates a new state, using the handed selection model as its state source.
     * If the selection contains pIndex, then the state is true.
     * @param pSelectionModel the selection we monitor
     * @param pIndex user-provided index we check the selection against
     */
    public SwingListSelectionState(final ListSelectionModel pSelectionModel, final int pIndex)
    {
        super();
        init(pSelectionModel, pIndex);

    }

    /**
     * Creates a new state, using the selection model of the handed combobox
     * as its state source.
     * If the selection is NO_SELECTION, then the state is true.
     * @param pComboBox combobox we take the model from, must not be null
     */
    public SwingListSelectionState(final JComboBox pComboBox)
    {
        this(pComboBox, NO_SELECTION);
    }

    /**
     * Creates a new state, using the selection model of the handed table
     * as its state source.
     * If the selection is pIndex, then the state is true.
     * @param pComboBox combobox we take the model from, must not be null
     * @param pIndex user-provided index we check the selection against
     */
    public SwingListSelectionState(final JComboBox pComboBox, final int pIndex)
    {
        super();
        if (pComboBox == null)
        {
            throw new IllegalArgumentException("JComboBox must not be null");
        }
        init(pComboBox, pIndex);
    }

    /**
     * Common init stuff of the constructors.
     * @param pSelectionModel the selection we monitor, must not be null
     * @param pIndex index we check the selection against
     */
    private void init(final ListSelectionModel pSelectionModel, final int pIndex)
    {
        if (pSelectionModel == null)
        {
            throw new IllegalArgumentException("list selection must not be null");
        }
        checkIndex(pIndex);
        mListIndex         = pIndex;
        mListSelectionModel= pSelectionModel;
        mComboBox          = null;

        // initially set the state according to selection model
        mIsEnabled= getInternalState();

        mListSelectionModel.addListSelectionListener(this);
    }

    /**
     * Common init stuff of the constructors.
     * @param pComboBox the combobox we monitor, must not be null
     * @param pIndex index we check the selection against
     */
    private void init(final JComboBox pComboBox, final int pIndex)
    {
        checkIndex(pIndex);
        mListIndex         = pIndex;
        mListSelectionModel= null;
        mComboBox          = pComboBox;

        // initially set the state according to selection model
        mIsEnabled= getInternalState();

        mComboBox.addActionListener(this);
    }


    /**
     * Small helper to check the index.
     * @param pIndex index to check
     * @throws IllegalArgumentException if index is less than NO_SELECTION
     */
    private void checkIndex(final int pIndex) throws IllegalArgumentException
    {
        if (pIndex < NO_SELECTION)
        {
            throw new IllegalArgumentException("index must be >= " + NO_SELECTION);
        }
    }

    /**
     * Sets the index we try to find in the list selection.
     * @param pIndex user-provided index we check the selection against
     */
    public void setCompareContent(final int pIndex)
    {
        checkIndex(pIndex);
        mListIndex = pIndex;
        checkStateChange();
    }

    /**
     * Called whenever the value of the selection changes.
     * @param pEvent the event that characterizes the change.
     */
    public void valueChanged(final ListSelectionEvent pEvent)
    {
        // ignore intermediate events
        if (pEvent.getValueIsAdjusting())
        {
            return;
        }

        checkStateChange();
    }

    /**
     * Handler for combobox callbacks.
     * @param pEvent not used
     */
    public void actionPerformed(final ActionEvent pEvent)
    {
        checkStateChange();
    }

    /**
     * Check if mListIndex is selected, if mListIndex is NO_SELECTION, check if there is no selection.
     * @return the state, true if the user provided index is contained in the list/combobox selection
     */
    protected boolean getInternalState()
    {
        if (mListSelectionModel!=null)
        {
            // we monitor a list
            if ((mListIndex == NO_SELECTION) && mListSelectionModel.isSelectionEmpty())
            {
                return true;
            }
            else
            {
                return mListSelectionModel.isSelectedIndex(mListIndex);
            }
        }
        else
        {
            // we monitor a combobox
            return (mListIndex==mComboBox.getSelectedIndex());
        }
    }

    /**
     * Set the source of the state as the reason for a change.
     */
    protected void setReason()
    {
        mReason= mListSelectionModel;
    }
}
