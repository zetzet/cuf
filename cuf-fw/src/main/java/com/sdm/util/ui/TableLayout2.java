package com.sdm.util.ui;

import info.clearthought.layout.TableLayout;

import java.awt.Component;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TableLayout2 adds symbolic column and row name support to TableLayout.
 */
public class TableLayout2 extends TableLayout
{
    /** our regexp for the symbolic names */
    protected static final Pattern PATTERN = Pattern.compile("(.+)\\s*\\((\\w+)\\)");

    /** key= symbolic name as String, value= row or column index as Integer */
    protected Map<String, Integer> mSymbolicCR;

    /** Symbolic name for TableLayout.FILL */
    public static final String FILLTEXT     = "fill";
    /** Symbolic name for TableLayout.PREFERRED */
    public static final String PREFERREDTEXT= "preferred";
    /** Symbolic name for TableLayout.MINIMUM */
    public static final String MINIMUMTEXT  = "minimum";

    /**
     *  Constructs an instance of TableLayout2. This TableLayout2 will
     *  have one row and one column.
     */
    public TableLayout2()
    {
        super();
        mSymbolicCR= new HashMap<String, Integer>();
    }

    /**
     * Constructs an instance of TableLayout.
     *
     * @param pColumns comma seperated columns description, a column may
     *  have a symbolic name attached in braces
     * @param pRows comma seperated rows description, a row may
     *  have a symbolic name attached in braces
     */
    public TableLayout2(final String pColumns, final String pRows)
    {
        this();

        double[] columns= getCR(pColumns);
        double[] rows   = getCR(pRows);
        setColumn(columns);
        setRow   (rows);
    }

    /**
     * Small helper to extract a double[] from a string, symbolic names are detected
     * and stored in our hashmap.
     * @param pCR column or rows as string
     * @return array of doubles
     * @throws IllegalArgumentException if we find a symbolic name more than one time
     */
    private double[] getCR(final String pCR)
    {
        Matcher  m= PATTERN.matcher("");

        String[] crsString= pCR.trim().split("\\s*,\\s*");
        double[] crs      = new double[crsString.length];
        for (int i = 0; i < crsString.length; i++)
        {
            String crString= crsString[i];
            m.reset(crString);
            if (m.matches())
            {
                crString            = m.group(1);
                String  symbolicName= m.group(2);
                Integer index       = i;
                if (mSymbolicCR.containsKey(symbolicName))
                {
                    throw new IllegalArgumentException("symbolic name "+
                                                       symbolicName+
                                                       " not uniq");
                }
                mSymbolicCR.put(symbolicName, index);
            }
            if (crString.equalsIgnoreCase(FILLTEXT))
            {
                crs[i]= TableLayout.FILL;
            }
            else if (crString.equalsIgnoreCase(PREFERREDTEXT))
            {
                crs[i]= TableLayout.PREFERRED;
            }
            else if (crString.equalsIgnoreCase(MINIMUMTEXT))
            {
                crs[i]= TableLayout.MINIMUM;
            }
            else
            {
                crs[i]= Double.parseDouble(crString);
            }
        }

        return crs;
    }

    /**
     * Adds the specified component with the specified constraint to the layout.
     * If the constraint is a string, it may be a symbolic name that was defined
     * in the TableLayout2 constructor.
     *
     * @param pComponent    component to add
     * @param pConstraint   indicates entry's position and alignment
     */
    public void addLayoutComponent(final Component pComponent, final Object pConstraint)
    {
        Object constraint= pConstraint;
        if (pConstraint instanceof String)
        {
            // replace all symbolic names
            String constraintString= (String)pConstraint;
            for (final Map.Entry<String, Integer> entry : mSymbolicCR.entrySet())
            {
                constraintString = constraintString.replaceAll(entry.getKey(),
                                                               entry.getValue().toString());
            }
            constraint= constraintString;
        }
        super.addLayoutComponent(pComponent, constraint);
    }
}
