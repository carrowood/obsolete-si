package com.cybertivity.si.engine.util;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: MiscLib.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class MiscLib {

/**
 * Until I figure out how I want to do logging, I am sending all logging thru
 * this method so it will be easier to change later
 */
    public final static void log(String text) {
        //FUTURE = query db to see if we should log to console
        boolean logToConsole = true;
        if (logToConsole) {
            System.out.println(text);
        }
    }
}