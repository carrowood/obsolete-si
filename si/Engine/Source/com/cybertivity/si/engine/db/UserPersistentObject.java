package com.cybertivity.si.engine.db;
import java.sql.Timestamp;
import com.is.jrf.PersistentObject;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: UserPersistentObject.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created March 26, 2002
 * @version 1.0
 */

public class UserPersistentObject extends PersistentObject {

	private Integer ID = null;
	private Integer chatParticipantID = null;
	private String userName = null;
	private String emailAddress = null;
	private String firstName = null;
	private String lastName = null;
	private String password = null;
	private Timestamp lastLogin = null;
	private Timestamp created = null;
	private Timestamp lastUpdated = null;



	public void setChatParticipantID(Integer v) {
		chatParticipantID = v;
		this.markModifiedPersistentState();
	}


	public void setUserName(String v) {
		userName = v;
		this.markModifiedPersistentState();
	}


	public void setEmailAddress(String v) {
		emailAddress = v;
		this.markModifiedPersistentState();
	}


	public void setFirstName(String v) {
		firstName = v;
		this.markModifiedPersistentState();
	}


	public void setLastName(String v) {
		lastName = v;
		this.markModifiedPersistentState();
	}


	public void setPassword(String v) {
		password = v;
		this.markModifiedPersistentState();
	}


	public void setLastLogin(Timestamp ts) {
		lastLogin = ts;
		this.markModifiedPersistentState();
	}


	public void setLastUpdated(Timestamp ts) {
		created = ts;
		this.markModifiedPersistentState();
	}


	public void setCreated(Timestamp ts) {
		lastUpdated = ts;
		this.markModifiedPersistentState();
	}


	public void setID(Integer v) {
		ID = v;
		this.markModifiedPersistentState();
	}


	public Integer getChatParticipantID() {
		return chatParticipantID;
	}


	public String getUserName() {
		return userName;
	}


	public String getEmailAddress() {
		return emailAddress;
	}


	public String getFirstName() {
		return firstName;
	}


	public String getLastName() {
		return lastName;
	}


	public String getPassword() {
		return password;
	}


	public Timestamp getLastLogin() {
		return lastLogin;
	}


	public Timestamp getLastUpdated() {
		return lastUpdated;
	}


	public Timestamp getCreated() {
		return created;
	}


	public Integer getID() {
		return this.ID;
	}

}
