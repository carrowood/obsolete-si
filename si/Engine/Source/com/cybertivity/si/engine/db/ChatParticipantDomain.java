package com.cybertivity.si.engine.db;

import com.is.jrf.*;
import com.is.util.sql.*;
import java.util.List;


/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: ChatParticipantDomain.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */


public class ChatParticipantDomain extends AbstractDomain {

	public ChatParticipantDomain() {
	}

protected void setup() {
		this.setJDBCHelperPoolName(Util.JDBC_HELPER_POOLNAME);
		this.setDatabasePolicy(new MySQLDatabasePolicy());
		this.setTableName("ChatParticipants");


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
				"ReferenceID", "getReferenceID", "setReferenceID", DEFAULT_TO_NULL, REQUIRED
				));

		this.addColumnSpec(
				new BooleanColumnSpec(
				"isSI", "getIsSi", "setIsSi", DEFAULT_TO_TRUE, REQUIRED
				));


	}


	protected PersistentObject newPersistentObject() {
		return new ChatParticipantPersistentObject();
	}

	/**
	 *  A specialized query that allows us to search by isSI and refID
	 *
	 * @param  s                        The username of the UserPersistentObject
	 *      that we want to find
	 * @return                          A List of Matching Users
	 * @exception  NoSuchUserException  Description of Exception
	 * @exception  SIDatabaseException  Description of Exception
	 */
	public ChatParticipantPersistentObject findbyReferenceAndSIType(Integer refId, boolean isSI)
		throws DatabaseException {
		ChatParticipantPersistentObject returnPO = null;
		String searchString = this.getTableAlias() + ".ReferenceID = '" + refId + "'";
		List poList = this.findWhere(searchString);
		if(!poList.isEmpty()) {
			for (int i = 0; i < poList.size(); i++) {
				ChatParticipantPersistentObject tempPO = null;
				tempPO = (ChatParticipantPersistentObject) poList.get(i);
				if ((isSI==tempPO.getIsSi().booleanValue())) {
					returnPO = tempPO;
				}
			}
		}
		return returnPO;
	}

}