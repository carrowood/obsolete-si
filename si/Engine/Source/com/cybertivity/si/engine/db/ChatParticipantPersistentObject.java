package com.cybertivity.si.engine.db;

import com.is.jrf.PersistentObject;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: ChatParticipantPersistentObject.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */



/**
 *  Persistent Object for a ChatParticipant.  A ChatParticipant is actually just
 *  a reference back to either an SI or an User.
 *
 * @author     arrowood
 * @created    June 18, 2001
 */
public class ChatParticipantPersistentObject extends PersistentObject {

	private Integer id = null;
	private Integer referenceId = null;
	private Boolean isSi = null;

	public ChatParticipantPersistentObject() {
	}

	public void setID(Integer id) {
		this.id = id;
		this.markModifiedPersistentState();
	}


	public void setReferenceID(Integer referenceId) {
		this.referenceId = referenceId;
		this.markModifiedPersistentState();
	}


	public void setIsSi(Boolean isSi) {
		this.isSi = isSi;
		this.markModifiedPersistentState();
	}


	public Integer getID() {
		return this.id;
	}


	public Integer getReferenceID() {
		return this.referenceId;
	}


	public Boolean getIsSi() {
		return this.isSi;
	}
}
