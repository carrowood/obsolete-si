package com.cybertivity.si.engine.util;

import com.cybertivity.si.engine.db.*;
import com.is.jrf.*;
import com.is.util.sql.*;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: DropCreateTables.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created October 14, 2001
 * @version 1.0
 */

public class DropCreateTables {

	private Set tables = new HashSet();
	private final String[] defaultParameterNames ={
		"PoolSizeSI",                   //0
		"RemoveStaleUserFrequency",      //1
		"InactivityLogoutThreshhold",      //2
		"MaxSIsPerUser",                //3
		"RemoveStaleConversationFrequency",  //4
		"StaleConversationThreshhold"      //5
	};

	private final String[] defaultParameterValues ={
		"5",                     //0
		"1",                     //1
		"15",                    //2
		"5",                     //3
		"1" ,                    //4
		"5"
	};

	private final String[] defaultParameterDescriptions ={
		"The size of the pool of JDBC Helpers that is created for pool SI1",//0
		"How often (in minutes) the server checks for inactive users.",       //1
		"How many minutes of inactivity until a user is logged out.",       //2
		"The maximum number of SIs a user can create.",                   //3
		"How often (in minutes) the server checks for stale conversations",
		"How many minutes a conversation will remain cached if it is not updated"
	};


	public DropCreateTables() {
		tables.add(new UserDomain());
		tables.add(new SystemParameterDomain());
		tables.add(new SIDomain());
		tables.add(new UserToSIResolutionDomain());
		tables.add(new ChatParticipantDomain());
		tables.add(new DialogDomain());
		tables.add(new ConversationDomain());
	}


	private void init() {
		//get db connections ready
		try {
			Util.initializePool(5);
		} catch (Exception ex) {
			System.err.println("Table creation process failed: " + ex.getMessage());
			System.exit(1);
		}
	}


	private void dropTables() {
		System.out.println("\n\nReady to DROP " + tables.size() + " tables.");
		System.out.println("-----------------------------------------------");
		Iterator iter = tables.iterator();
		while (iter.hasNext()) {
			AbstractDomain thisAbstractDomain = (AbstractDomain) iter.next();
			dropSingleTable(thisAbstractDomain);
		}
	}


	private void createTables() {
		System.out.println("\n\nReady to CREATE " + tables.size() + " tables.");
		System.out.println("-----------------------------------------------");
		Iterator iter = tables.iterator();
		while (iter.hasNext()) {
			AbstractDomain thisAbstractDomain = (AbstractDomain) iter.next();
			createSingleTable(thisAbstractDomain);
		}
		insertAllDefaultSystemParameters();
	}


	private void createSingleTable(AbstractDomain thisAbstractDomain) {
		try {
			thisAbstractDomain.createTable();
			System.out.println("--Table " + thisAbstractDomain.getTableName() + ": Created!");
		} catch (Exception ex) {
			System.err.println("--Table "
					 + thisAbstractDomain.getTableName() + ": FAILED! Error was: "
					 + ex.getMessage());
		}

	}


	private void dropSingleTable(AbstractDomain thisAbstractDomain) {
		try {
			thisAbstractDomain.dropTable(false);
			System.out.println("--Table " + thisAbstractDomain.getTableName() + ": Dropped!");
		} catch (Exception ex) {
			System.err.println("--Table "
					 + thisAbstractDomain.getTableName() + ": FAILED! Error was: "
					 + ex.getMessage());
		}

	}


	private void insertAllDefaultSystemParameters() {
		System.out.println("\n\nReady to add default System Parameters.");
		System.out.println("-----------------------------------------------");
		SystemParameterDomain domain = new SystemParameterDomain();
		domain.setReturnSavedObject(false);
		for (int i = 0; i < defaultParameterNames.length; i++) {
			insertSystemParameter(domain, defaultParameterNames[i], defaultParameterValues[i], defaultParameterDescriptions[i]);
		}
	}


	private void insertSystemParameter(SystemParameterDomain domain, String name, String value, String desc) {
		try {
			SystemParameterPersistentObject po = new SystemParameterPersistentObject();
			po.setName(name);
			po.setValue(value);
			po.setDescription(desc);
			SystemParameterPersistentObject savedPo = (SystemParameterPersistentObject) domain.save(po);
			System.out.println("--System Parameter added: " + name + "=" + value);
		} catch (Exception ex) {
			System.err.println("--System Parameter FAILED!"
					 + name + ":  Error was: "
					 + ex.getMessage());
		}
	}


	public static void main(String[] args) {
		DropCreateTables dropCreateTables1 = new DropCreateTables();
		dropCreateTables1.init();
		if (args.length == 0) {
			//no args given - only create tables
			dropCreateTables1.createTables();
		} else {
			//args specified - figure out what user wants
			boolean drop = false;
			boolean droponly = false;
			for (int i = 0; i < args.length; i++) {
				if (args[i].equalsIgnoreCase("-drop")) {
					drop = true;
				} else if (args[i].equalsIgnoreCase("-droponly")) {
					droponly = true;
				}
			}
			//notice that if user specifies both options, droponly will be done.
			if (droponly) {
				dropCreateTables1.dropTables();
			} else if (drop) {
				dropCreateTables1.dropTables();
				dropCreateTables1.createTables();
			}
		}
	}
}
