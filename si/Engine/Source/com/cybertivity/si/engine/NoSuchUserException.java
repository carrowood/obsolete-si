package com.cybertivity.si.engine;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: NoSuchUserException.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class NoSuchUserException extends Exception {

	public NoSuchUserException() {
		super();
	}


	public NoSuchUserException(String message) {
		super(message);
	}
}

