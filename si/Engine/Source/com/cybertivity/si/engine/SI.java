package com.cybertivity.si.engine;
import java.util.Date;
import java.util.HashMap;
import java.util.Observable;
import com.cybertivity.si.engine.db.*;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;
/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SI.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created October 16, 2001
 * @version 1.0
 */

public class SI implements ChatParticipant {

	private SIPersistentObject persistentObject = null;
	private static HashMap existingSIs = new HashMap();


	/**
	 *  Singleton
	 *
	 * @param sipo Description of the Parameter
	 */
	private SI(SIPersistentObject sipo) {
		persistentObject = sipo;
		existingSIs.put(sipo.getID(), this);
	}


	public void setPersistentObject(SIPersistentObject sipo) {
		sipo = persistentObject;
	}


	public SIPersistentObject getPersistentObject() {
		return persistentObject;
	}


	public Integer getNativeId() {
		return persistentObject.getID();
	}


	public Integer getChatParticipantId() {
		return persistentObject.getChatParticipantID();
	}


	public String getMixedCaseName() {
		return persistentObject.getFirstName() + " "
				 + persistentObject.getMiddleName().substring(0, 1).toUpperCase() + " "
				 + persistentObject.getLastName();
	}


	public Integer getChatParticipantID() {
		return persistentObject.getChatParticipantID();
	}


	public String getFirstName() {
		return persistentObject.getFirstName();
	}


	public String getMiddleName() {
		return persistentObject.getMiddleName();
	}


	public String getLastName() {
		return persistentObject.getLastName();
	}


	public Boolean isSi() {
		return new Boolean(true);
	}


	public String getUserName() {
		return "SI-ID-" + persistentObject.getID();
	}


	public void setChatParticipantID(int id) {
		persistentObject.setChatParticipantID(new Integer(id));
	}


	public void setChatParticipantID(Integer id) {
		persistentObject.setChatParticipantID(id);
	}


	public String acceptChatStatement(String statement) {
		//temp implementation
		return "You said: " + statement;
	}


	/**
	 *  Singleton
	 *
	 * @param sipo Description of the Parameter
	 * @return The instance value
	 */
	public static SI getInstance(SIPersistentObject sipo) {
		Integer sipoID = sipo.getID();
		SI found = (SI) existingSIs.get(sipoID);
		if (found != null) {
			return found;
		} else {
			SI returnSI = new SI(sipo);
			existingSIs.put(sipoID, returnSI);
			return returnSI;
		}
	}


	public void update(Observable o, Object arg) {
		//do not process if this SI said it - DUH!
		Conversation conversation = (Conversation) o;
		DialogPersistentObject dialog = (DialogPersistentObject) arg;
		if (this.getChatParticipantID() == dialog.getSpeakersID()) {
			return;
		} else {
			try {
				String returnDialog = "You said: " + dialog.getContents();
				ConversationManager conversationManager = ConversationManager.getInstance();
				conversationManager.addDialog(this.getChatParticipantID(), conversation.getId(), returnDialog);
			} catch (DatabaseException ex) {
				/**
				 * @todo
				 */
			}
		}
	}


	public boolean isSI() {
		return true;
	}
}
