package com.cybertivity.si.engine;
import java.sql.Timestamp;
import java.util.HashMap;
import com.cybertivity.si.engine.db.*;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;
import java.util.Observable;
/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: Conversation.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created March 25, 2002
 * @version 1.0
 */

public class Conversation extends Observable{

	private HashMap dialogCollection = new HashMap();
	private ConversationPersistentObject persistentObject = null;


	public Conversation(ConversationPersistentObject cpo) {
		persistentObject = cpo;
	}


	public Integer getId() {
		return persistentObject.getId();
	}


	public Timestamp getLastUpdated() {
		return persistentObject.getLastUpdated();
	}


	public void setLastUpdated(Timestamp ts) {
		persistentObject.setLastUpdated(ts);
	}


	public void addDialog(Integer ID, String dialog) {
		dialogCollection.put(ID, dialog);
		this.setChanged();
	}


	protected void save() throws DatabaseException {
		try {
			ConversationDomain domain = new ConversationDomain();
			domain.save(persistentObject);
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}
	}
}
