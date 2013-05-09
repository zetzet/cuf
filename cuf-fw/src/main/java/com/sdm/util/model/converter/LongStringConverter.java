package com.sdm.util.model.converter;

import com.sdm.util.model.ValueModel;


/**
 * A LongStringConverter is taking an Long as it's subject value and converting
 * it to an String as its own value.
 */
public class LongStringConverter extends AbstractNumberStringConverter<Long>
{
    /**
     * Create a new Long-to-String converter where null is a valid value.
     * @param pSubject the ValueModel holding the original value
     */
    public LongStringConverter(final ValueModel<Long> pSubject)
    {
        super(pSubject);
    }

    /**
     * Create a new Long-to-String converter.
     * @param pSubject the ValueModel holding the original value
     * @param pNullIsValid true if we should use null as an
     *        alternative value if the conversion fails
     */
    public LongStringConverter(final ValueModel<Long> pSubject, final boolean pNullIsValid)
    {
        super(pSubject, pNullIsValid);
    }

    /**
     * {@inheritDoc}
     */
    protected Long convertToNumber(final String pOwnValue) throws NumberFormatException
    {
        return new Long(pOwnValue);
    }
}
