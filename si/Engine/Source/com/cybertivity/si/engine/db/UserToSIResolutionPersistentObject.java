package com.cybertivity.si.engine.db;

import com.is.jrf.PersistentObject;
import java.sql.Timestamp;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: UserToSIResolutionPersistentObject.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @version 1.0
 */



public class UserToSIResolutionPersistentObject extends PersistentObject {

	private Integer id = null;
	private Integer userId = null;
	private Integer siId = null;


	public UserToSIResolutionPersistentObject() {
	}


	public void setUserId(Integer arg) {
		this.userId = arg;
		this.markModifiedPersistentState();
	}


	public void setSiId(Integer arg) {
		this.siId = arg;
		this.markModifiedPersistentState();
	}


	public void setId(Integer arg) {
		this.id = arg;
		this.markModifiedPersistentState();
	}



	public Integer getUserId() {
		return this.userId;
	}


	public Integer getSiId() {
		return this.siId;
	}


	public Integer getId() {
		return this.id;
	}

}
