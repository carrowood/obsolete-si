package com.cybertivity.si.engine;

import com.cybertivity.si.engine.db.DatabaseException;
import com.cybertivity.si.engine.db.SystemParameterDomain;
import com.cybertivity.si.engine.db.SystemParameterPersistentObject;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SystemParameter.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class SystemParameter {

	public static String get(String name)	throws DatabaseException {
		SystemParameterPersistentObject found = new SystemParameterDomain().findForName(name);
		return found.getValue();
	}

}