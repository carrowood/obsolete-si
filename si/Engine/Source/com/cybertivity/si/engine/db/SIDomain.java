package com.cybertivity.si.engine.db;

import com.is.jrf.*;
import com.is.util.sql.*;
import java.util.List;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SIDomain.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */


public class SIDomain extends AbstractDomain {

	public SIDomain() {
	}


	protected void setup() {
		//this.setJDBCHelper(JDBCHelperFactory.create());
		this.setJDBCHelperPoolName("si1");
		this.setDatabasePolicy(new MySQLDatabasePolicy());
		this.setTableName("SIBeings");

		this.addColumnSpec(
				new IntegerColumnSpec(
					"ID",
					"getID",
					"setID",
					ColumnSpec.DEFAULT_TO_NULL,
					ColumnSpec.SEQUENCED_PRIMARY_KEY)
				);

		this.addColumnSpec(
				new IntegerColumnSpec(
				"ChatParticipantID",
				"getChatParticipantID",
				"setChatParticipantID",
				ColumnSpec.DEFAULT_TO_NULL)
				);

		this.addColumnSpec(
				new StringColumnSpec(
					"FirstName",
					"getFirstName",
					"setFirstName",
					ColumnSpec.DEFAULT_TO_EMPTY_STRING,
					ColumnSpec.REQUIRED)
				);

		this.addColumnSpec(
				new StringColumnSpec(
					"MiddleName",
					"getMiddleName",
					"setMiddleName",
					ColumnSpec.DEFAULT_TO_EMPTY_STRING,
					ColumnSpec.REQUIRED)
				);

		this.addColumnSpec(
				new StringColumnSpec(
					"LastName",
					"getLastName",
					"setLastName",
					ColumnSpec.DEFAULT_TO_EMPTY_STRING,
					ColumnSpec.REQUIRED)
				);

		this.addColumnSpec(
				new TimestampColumnSpec(
					"Created",
					"getCreated",
					"setCreated",
					ColumnSpec.DEFAULT_TO_NOW,
					ColumnSpec.REQUIRED)
				);

		this.addColumnSpec(
				new TimestampColumnSpec(
					"LastUpdated",
					"getLastUpdated",
					"setLastUpdated",
					ColumnSpec.DEFAULT_TO_NOW,
					ColumnSpec.REQUIRED)
				);

	}


	protected PersistentObject newPersistentObject() {
		return new SIPersistentObject();
	}


	protected void preSave(PersistentObject aPO,
			JDBCHelper aJDBCHelper) {
		SIPersistentObject sipo = (SIPersistentObject) aPO;
		sipo.setLastUpdated(CURRENT_TIMESTAMP);
		// CURRENT_TIMESTAMP is a Timestamp with a special meaning.
		// The db-specific Date/Time function is used to set this
		// column in the database.
	}

}
