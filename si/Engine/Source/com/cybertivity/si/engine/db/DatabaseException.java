package com.cybertivity.si.engine.db;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: DatabaseException.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class DatabaseException extends Exception {


	public DatabaseException() {
		super();
	}


	public DatabaseException(String msg) {
		super(msg);
	}
}