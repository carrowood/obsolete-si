package com.cybertivity.si.engine;
import java.net.InetAddress;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Date;
import java.util.List;
import java.util.Observable;
import com.cybertivity.si.common.*;
import com.cybertivity.si.engine.db.*;
import com.cybertivity.si.engine.db.DialogPersistentObject;
import com.cybertivity.si.engine.network.SocketFactory;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;
import com.is.jrf.SelectSQLBuilder;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: User.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       Cybertivity
 *
 * @author Chris Arrowood
 * @created October 13, 2001
 * @version 1.0
 */

public class User implements ChatParticipant {

	private UserPersistentObject persistentObject = null;
	private ConversationManager conversationManager = ConversationManager.getInstance();
	private String address = null;
	private int port = 5240;


	public User(UserPersistentObject upo) {
		persistentObject = upo;
	}


	public String getUserName() {
		return persistentObject.getUserName();
	}


	public Integer getChatParticipantID() {
		return persistentObject.getChatParticipantID();
	}


	public List getSIs() {
		//get a list of SIPersonality ID's that we have access to
		List returnList = new ArrayList();
		List SIidList = new UserToSIResolutionDomain().findForUserID(persistentObject.getID().intValue());
		if (SIidList != null) {
			for (int i = 0; i < SIidList.size(); i++) {
				UserToSIResolutionPersistentObject obj =
						(UserToSIResolutionPersistentObject) SIidList.get(i);
				//for each one get the SIPO
				SIPersistentObject sipo = (SIPersistentObject) new SIDomain().find(obj.getId());
				//now create an ChatParticipant and add to return list
				SI si = SI.getInstance(sipo);
				if (si != null) {
					returnList.add(si);
//					try {
//						ChatParticipant newChatParticipant = new ChatParticipant(si);
//						returnList.add(newChatParticipant);
//					} catch(DatabaseException ex) {
//						ex.printStackTrace();
//					}
				}
			}
		}
		return returnList;
	}


	public String getLastName() {
		return persistentObject.getLastName();
	}


	public Integer getNativeId() {
		return persistentObject.getID();
	}


	public Integer getChatParticipantId() {
		return persistentObject.getChatParticipantID();
	}


	public Timestamp getLastLogin() {
		return persistentObject.getLastLogin();
	}


	public void setChatParticipantID(Integer id) {
		persistentObject.setChatParticipantID(id);
	}


	public void setChatParticipantID(int id) {
		persistentObject.setChatParticipantID(new Integer(id));
	}


	public boolean authenticate(String password) {
		boolean isValid = false;
		if (persistentObject.getPassword().equals(password)) {
			isValid = true;
		}
		return isValid;
	}


	public void setLastLogin(Timestamp ts) {
		persistentObject.setLastLogin(ts);
	}


	public void updateLastLogin() {
		long now = new Date().getTime();
		setLastLogin(new Timestamp(now));
	}


	protected void save() throws DatabaseException {
		try {
			UserDomain domain = new UserDomain();
			domain.save(persistentObject);
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}
	}


	public void update(Observable o, Object arg) {
		//we need to send it to the user for display UNLESS this is the originating user
		Conversation conversation = (Conversation) o;
		DialogPersistentObject dialog = (DialogPersistentObject) arg;
		if (this.getChatParticipantID().equals(dialog.getSpeakersID())) {
			return;
		} else {
			String speakersName = dialog.getSpeakersID();
			String speaker = "";
			String returnString = ProtocolLib.buildRequest400(speaker,
					"", dialog.getConversationID().toString(), dialog.getContents());
			SocketFactory.send(returnString, this.getAddress(), this.getPort());
		}
	}


	public boolean isSI() {
		return false;
	}


	public int getPort() {
		return this.port;
	}


	public void setPort(int portArg) {
		this.port = portArg;
	}


	public String getAddress() {
		return this.address;
	}


	public void setAddress(String addressArg) {
		this.address = addressArg;
	}

}
