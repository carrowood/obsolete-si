package com.cybertivity.si.engine;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import com.cybertivity.common.utils.Console;
import com.cybertivity.si.engine.NoSuchUserException;
import com.cybertivity.si.engine.SystemParameter;
import com.cybertivity.si.engine.db.ChatParticipantDomain;
import com.cybertivity.si.engine.db.ChatParticipantPersistentObject;
import com.cybertivity.si.engine.db.DatabaseException;
import com.cybertivity.si.engine.db.UserDomain;
import com.cybertivity.si.engine.db.UserPersistentObject;
import com.cybertivity.si.engine.util.MiscLib;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: UserManager.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created October 14, 2001
 * @version 1.0
 */

public class UserManager extends Thread {

	private static UserManager instance = null;
	private HashMap usersLoggedIn = new HashMap();
	private int sleepValue = 60000;


	/**
	 * Singleton
	 */
	private UserManager() {
		try {
			sleepValue = Integer.parseInt(SystemParameter.get("RemoveStaleUserFrequency"));
		} catch (Exception ex) {
			//doesnt matter; we have a default value already set.
		}
		start();
	}


	/**
	 * Singleton
	 *
	 * @return The only occurring instance of a UserManager
	 */
	public static UserManager getInstance() {
		if (instance == null) {
			instance = new UserManager();
		}
		return instance;
	}


	/**
	 * Goes through the usersLoggedIn Hashmap and removes any that have not had
	 * any activity in the last x minutes where x is the SystemParameter
	 * InactivityLogoutThreshhold in the db.
	 */
	private void removeStaleUsers() {
		int defaultThreshhold = 900000;
		int threshhold = 900000;
		//15 min default
		try {
			threshhold = 60000 * Integer.parseInt(SystemParameter.get("InactivityLogoutThreshhold"));
		} catch (Exception ex) {
			threshhold = defaultThreshhold;
		}
		Set keys = usersLoggedIn.keySet();
		Iterator iter = keys.iterator();
		while (iter.hasNext()) {
			long now = (new Date()).getTime();
			String username = (String) iter.next();
			User user = (User) usersLoggedIn.get(username);
			if (user.getLastLogin().getTime() + threshhold < now) {
				//log out
				logout(user.getUserName());
				MiscLib.log("UserManager: " + currentThread() + " User logged out due to inactivity: " + user.getUserName());
			}
		}
	}


	public void login(User user) {
		long now = (new Date()).getTime();
		user.setLastLogin(new Timestamp(now));
		usersLoggedIn.put(user.getUserName(), user);
	}


	public void logout(String userName) {
		User thisUser = (User) usersLoggedIn.get(userName);
		//if the user has already been logged out for inactivity and then the
		//client sends a logout req, we may get null back from the above line
		if (thisUser != null) {
			usersLoggedIn.remove(userName);
			try {
				thisUser.save();
			} catch (DatabaseException ex) {
				Console.println("UserManager.logout() : " + ex.getMessage());
			}
		}
	}


	public User getCachedByUserName(String userName) {
		return (User) usersLoggedIn.get(userName);
	}


	public boolean isLoggedIn(String userName) {
		if (userName == null) {
			return false;
		} else {
			return usersLoggedIn.containsKey(userName);
		}
	}


	/**
	 * Just a timer that wakes up every minute and removes stale users
	 */

	public void run() {
		while (true) {
			try {
				int sleepValue = 1000;
				//1 min default
				try {
					sleepValue = 60000 * Integer.parseInt(SystemParameter.get("RemoveStaleUserFrequency"));
				} catch (Exception ex) {
					//doesnt matter; we have a default value already set.
				}
				sleep(sleepValue);
				removeStaleUsers();
			} catch (InterruptedException ie) {
				Console.println("RequestParser encountered an" +
						" InterruptedException: " + ie.getMessage());
			}
		}
	}


	/**
	 *  Retreives a user from the db by username, usually in order to authenticate
	 *  that user.
	 *
	 * @param username
	 * @return The User with that username
	 * @exception NoSuchUserException Description of the Exception
	 */
	public User getFromDatabaseByUserName(String username)
			 throws NoSuchUserException {
		User userToReturn = null;
		UserPersistentObject found = getPersistentObjectByUsername(username);
		if (found == null) {
			throw new NoSuchUserException("The specified user does not exist in the database.");
		} else {
			userToReturn = new User(found);
		}
		return userToReturn;
	}


	public User create(String username, String password, String emailAddress,
			String firstName, String lastName) throws DatabaseException {
		try {
			UserPersistentObject userPO = new UserPersistentObject();
			userPO.setUserName(username);
			userPO.setPassword(password);
			userPO.setEmailAddress(emailAddress);
			userPO.setFirstName(firstName);
			userPO.setLastName(lastName);
			UserDomain domain = new UserDomain();
			UserPersistentObject savedUserPO = (UserPersistentObject)
					domain.save(userPO);
			Integer chatParticipantId = createChatParticipant(savedUserPO);
			savedUserPO.setChatParticipantID(chatParticipantId);
			domain.save(savedUserPO);
			return new User(savedUserPO);
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}

	}


	private Integer createChatParticipant(UserPersistentObject newUserPO)
			 throws DuplicateRowException,
			MissingAttributeException, ObjectHasChangedException {
		ChatParticipantPersistentObject po = new ChatParticipantPersistentObject();
		po.setReferenceID(newUserPO.getID());
		po.setIsSi(new Boolean(false));
		ChatParticipantPersistentObject savedPO =
				(ChatParticipantPersistentObject) new ChatParticipantDomain().save(po);
		return savedPO.getID();
	}


	public static boolean exists(String username) {
		boolean exists = false;
		UserPersistentObject found = getPersistentObjectByUsername(username);
		if (found != null) {
			exists = true;
		}
		return exists;
	}


	private static UserPersistentObject getPersistentObjectByUsername(String username) {
		UserPersistentObject persistentObject = new UserPersistentObject();
		try {
			persistentObject = new UserDomain().findForUserName(username);
		} catch (NoSuchUserException e) {
			persistentObject = null;
		} catch (DatabaseException e) {
			persistentObject = null;
			e.printStackTrace();
			//should never happen
		}
		return persistentObject;
	}
}
