package com.cybertivity.si.engine;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import com.cybertivity.common.utils.Console;
import com.cybertivity.si.engine.db.ConversationDomain;
import com.cybertivity.si.engine.db.ConversationPersistentObject;
import com.cybertivity.si.engine.db.DatabaseException;
import com.cybertivity.si.engine.db.DialogDomain;
import com.cybertivity.si.engine.db.DialogPersistentObject;
import com.cybertivity.si.engine.util.MiscLib;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: ConversationManager.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created March 25, 2002
 * @version 1.0
 */

public class ConversationManager extends Thread {

	private HashMap currentConversations = new HashMap();
	private int sleepValue = 60000;
	private static ConversationManager instance = null;


	/**
	 * Singleton
	 */
	private ConversationManager() {
		try {
			sleepValue = Integer.parseInt(SystemParameter.get("RemoveStaleConversationFrequency"));
		} catch (Exception ex) {
			//doesnt matter; we have a default value already set.
		}
		start();
	}


	/**
	 * Singleton
	 *
	 * @return The only occurring instance of a ConversationManager
	 */
	public static ConversationManager getInstance() {
		if (instance == null) {
			instance = new ConversationManager();
		}
		return instance;
	}


	public Integer create(ChatParticipant originator, ChatParticipant secondary) throws DatabaseException {
		try {
			ConversationPersistentObject po = new ConversationPersistentObject();
			po.setInitiator(originator.getChatParticipantId());
			ConversationDomain domain = new ConversationDomain();
			ConversationPersistentObject savedPO = (ConversationPersistentObject)
					domain.save(po);
			Conversation newConversation = new Conversation(savedPO);
			currentConversations.put(newConversation.getId(), newConversation);
			//make sure they are watching the conversation
			newConversation.addObserver(originator);
			newConversation.addObserver(secondary);
			//return the new conversation id
			return newConversation.getId();
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}
	}

	public void getSpeaker(){
		ChatParticipant cp = null;

	}

	public Integer addDialog(Integer chatParticipantID, Integer conversationID, String dialog) throws DatabaseException {
		try {
			//save dialog to db and create dialog object
			DialogPersistentObject po = new DialogPersistentObject();
			po.setConversationID(conversationID);
			po.setSpeakersID(chatParticipantID);
			po.setContents(dialog);
			DialogDomain domain = new DialogDomain();
			DialogPersistentObject savedPO = (DialogPersistentObject)
					domain.save(po);
			Integer ConversationID = savedPO.getConversationID();
			//add dialog object to conversation object's collection of dialog
			Conversation conversation = (Conversation) currentConversations.get(conversationID);
			if (conversation == null) {
				//must be older and not cached; retrieve from db
				/**
				 * @todo
				 */
			}
			conversation.addDialog(ConversationID, dialog);
			conversation.notifyObservers(po);
			//return new dialog objects id
			return po.getId();
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}
	}


	/**
	 * Goes through the currentConversations Hashmap and removes any that have not had
	 * any activity in the last x minutes where x is the SystemParameter
	 * StaleConversationThreshhold in the db.
	 */
	private void removeStaleConversations() {
		int defaultThreshhold = 900000;
		int threshhold = 900000;
		//15 min default
		try {
			threshhold = 60000 * Integer.parseInt(SystemParameter.get("StaleConversationThreshhold"));
		} catch (Exception ex) {
			threshhold = defaultThreshhold;
		}
		Set keys = currentConversations.keySet();
		Iterator iter = keys.iterator();
		while (iter.hasNext()) {
			long now = (new Date()).getTime();
			Integer id = (Integer) iter.next();
			Conversation conversation = (Conversation) currentConversations.get(id);
			if (conversation.getLastUpdated().getTime() + threshhold < now) {
				currentConversations.remove(id);
				try {
					conversation.save();
				} catch (DatabaseException ex) {
					//what now?
				}
				MiscLib.log("ConversationManager: " + currentThread() + " Conversation removed from cache due to inactivity: " + currentConversations.get(id));
			}
		}
	}


	/**
	 * Just a timer that wakes up every minute and removes stale conversations
	 */

	public void run() {
		while (true) {
			try {
				int sleepValue = 1000;
				//1 min default
				try {
					sleepValue = 60000 * Integer.parseInt(SystemParameter.get("RemoveStaleConversationFrequency"));
				} catch (Exception ex) {
					//doesnt matter; we have a default value already set.
				}
				sleep(sleepValue);
				removeStaleConversations();
			} catch (InterruptedException ie) {
				Console.println("RequestParser encountered an" +
						" InterruptedException: " + ie.getMessage());
			}
		}
	}
}
