/*
 *  Title:     Similated Intelligence
 *  Copyright: Copyright (c) 2001 Cybertivity
 *  Company:   <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *  @author    <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 *  @version   $Id: ConversationDomain.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 */

package com.cybertivity.si.engine.db;
import com.is.jrf.*;
import com.is.util.sql.*;


public class ConversationDomain extends AbstractDomain {

	public ConversationDomain() { }


	protected void setup() {
		this.setJDBCHelperPoolName(Util.JDBC_HELPER_POOLNAME);
		this.setDatabasePolicy(new MySQLDatabasePolicy());
		this.setTableName("Conversations");

		this.addColumnSpec(
				new IntegerColumnSpec(
				"Id",
				"getId",
				"setId",
				ColumnSpec.DEFAULT_TO_NULL,
				ColumnSpec.SEQUENCED_PRIMARY_KEY)
				);

		this.addColumnSpec(
				new IntegerColumnSpec(
				"Initiator", "getInitiator", "setInitiator", DEFAULT_TO_NULL, REQUIRED
				));

		this.addColumnSpec(
				new TimestampColumnSpec(
				"Created", "getCreated", "setCreated", DEFAULT_TO_NOW,
				REQUIRED));

		this.addColumnSpec(
				new TimestampColumnSpec(
				"LastUpdated", "getLastUpdated", "setLastUpdated", DEFAULT_TO_NOW,
				REQUIRED));

	}


	protected PersistentObject newPersistentObject() {
		return new ConversationPersistentObject();
	}


	protected void preSave(PersistentObject aPO,
			JDBCHelper aJDBCHelper) {
		ConversationPersistentObject po = (ConversationPersistentObject) aPO;
		po.setLastUpdated(CURRENT_TIMESTAMP);
		// CURRENT_TIMESTAMP is a Timestamp with a special meaning.
		// The db-specific Date/Time function is used to set this
		// column in the database.
	}
}
