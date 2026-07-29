package net.sf.cuf.examples.model.uc1;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * Small "dump" JavaBean-like transport container for data with a copy constructor.
 */
public class UserData implements Serializable
{
    private String  mFirstName;
    private String  mLastName;
    private String  mMiddleName;
    private Date    mBorn;

    public UserData()
    {
        this("", "", "", new Date());
    }

    public UserData(final String pFirstName, final String pLastName, final String pMiddleName, final Date pBorn)
    {
        mFirstName = pFirstName;
        mLastName  = pLastName;
        mMiddleName= pMiddleName;
        mBorn       = pBorn;
    }

    public UserData(final UserData pData)
    {
        mFirstName = pData.getFirstName();
        mLastName  = pData.getLastName();
        mMiddleName= pData.getMiddleName();
        mBorn       = pData.getBorn();
    }


    public String getFirstName()
    {
        return mFirstName;
    }

    public void setFirstName(final String pFirstName)
    {
        mFirstName = pFirstName;
    }

    public String getLastName()
    {
        return mLastName;
    }

    public void setLastName(final String pLastName)
    {
        mLastName = pLastName;
    }

    public String getMiddleName()
    {
        return mMiddleName;
    }

    public void setMiddleName(final String pMiddleName)
    {
        mMiddleName = pMiddleName;
    }

    public Date getBorn()
    {
        return mBorn;
    }

    public void setBorn(final Date pBorn)
    {
        mBorn = pBorn;
    }

    public String getDisplay()
    {

        return mFirstName + ',' +
               mMiddleName + ',' +
               mLastName + ',' +
               mBorn;
    }

    public boolean equals(final Object o)
    {
        if (this == o) return true;
        if (!(o instanceof UserData)) return false;

        final UserData userData = (UserData) o;

        if (!Objects.equals(mBorn, userData.mBorn)) return false;
        if (!Objects.equals(mFirstName, userData.mFirstName)) return false;
        if (!Objects.equals(mLastName, userData.mLastName)) return false;
        return Objects.equals(mMiddleName, userData.mMiddleName);
    }

    public int hashCode()
    {
        int result;
        result = (mFirstName != null ? mFirstName.hashCode() : 0);
        result = 29 * result + (mLastName != null ? mLastName.hashCode() : 0);
        result = 29 * result + (mMiddleName != null ? mMiddleName.hashCode() : 0);
        result = 29 * result + (mBorn != null ? mBorn.hashCode() : 0);
        return result;
    }

    public String toString()
    {
        return "UserData{" +
               "FirstName='" + mFirstName + '\'' +
               "; LastName='" + mLastName + '\'' +
               "; MiddleName='" + mMiddleName + '\'' +
               "; Born=" + mBorn +
               '}' + super.toString();
    }
}
