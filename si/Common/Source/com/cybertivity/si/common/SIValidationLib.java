package com.cybertivity.si.common;

import com.cybertivity.common.utils.ValidationLib;
import com.cybertivity.si.common.ProtocolLib;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SIValidationLib.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class SIValidationLib {

    /**
     *  Makes sure the
     */
    public static boolean isValidUserName(String username) {
        boolean isValid = true;
        if (username.length()<ProtocolLib.USERNAME_MIN_SIZE )isValid = false;
        if (username.length()>ProtocolLib.USERNAME_MAX_SIZE)isValid = false;
        if (!ValidationLib.isAlphaNumeric(username,false)) isValid = false;
        return isValid;
    }

    public static boolean isValidPassword(String password) {
        boolean isValid = true;
        if (password.length()<ProtocolLib.PASSWORD_MIN_SIZE) isValid = false;
        if (password.length()>ProtocolLib.PASSWORD_MAX_SIZE) isValid = false;
        if (!ValidationLib.isAlphaNumeric(password,false)) isValid = false;
        return isValid;
    }

    public static boolean isEmailAddressValidSize(String email) {
        boolean isValid = true;
        if (email.length()<ProtocolLib.EMAIL_MIN_SIZE) isValid = false;
        if (email.length()>ProtocolLib.EMAIL_MAX_SIZE) isValid = false;
        return isValid;
    }

    public static boolean isEmailValidCharacters(String email){
        return ValidationLib.isValidEmailChars(email);
    }

    public static boolean isValidName(String name) {
        boolean isValid = true;
        if (name.length()<ProtocolLib.NAME_MIN_SIZE) isValid = false;
        if (name.length()>ProtocolLib.NAME_MAX_SIZE) isValid = false;
        if (!ValidationLib.isAlpha(name.trim(),false)) isValid = false;
        return isValid;
    }
}