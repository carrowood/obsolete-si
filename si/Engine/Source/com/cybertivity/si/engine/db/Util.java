package com.cybertivity.si.engine.db;

import com.is.jrf.*;
import com.is.util.sql.*;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: Util.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */

public class Util {

	public static final String JDBC_HELPER_POOLNAME = "si";

	public static void initializePool(int num) {
		JDBCHelperPool.createPool(
				"si", // Name of the pool
				JDBCHelperFactory.create(), // or however you create a JDBCHelper
				num // number of instances in the pool.
		);

	}
}