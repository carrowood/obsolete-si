package com.cybertivity.si.engine;
import java.util.List;
import com.cybertivity.si.engine.db.ChatParticipantDomain;
import com.cybertivity.si.engine.db.ChatParticipantPersistentObject;
import com.cybertivity.si.engine.db.DatabaseException;
import com.cybertivity.si.engine.db.SIDomain;
import com.cybertivity.si.engine.db.SIPersistentObject;
import com.cybertivity.si.engine.db.UserPersistentObject;
import com.cybertivity.si.engine.db.UserToSIResolutionDomain;
import com.cybertivity.si.engine.db.UserToSIResolutionPersistentObject;
import com.is.jrf.DuplicateRowException;
import com.is.jrf.MissingAttributeException;
import com.is.jrf.ObjectHasChangedException;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SIManager.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created October 16, 2001
 * @version 1.0
 */

public class SIManager {

	private static SIManager siManager = null;


	/**
	 * Singleton
	 */
	private SIManager() { }


	public static SIManager getInstance() {
		if (siManager == null) {
			siManager = new SIManager();
		}
		return siManager;
	}


	public void create(User currentUser, String firstName, String middleName,
			String lastName)
			 throws DatabaseException {
		try {
			SIPersistentObject po = new SIPersistentObject();
			po.setFirstName(firstName);
			po.setMiddleName(middleName);
			po.setLastName(lastName);
			SIPersistentObject savedPO = null;
			SIDomain domain = new SIDomain();
			savedPO = (SIPersistentObject) domain.save(po);
			addUserToSi(currentUser.getNativeId(), savedPO.getID());
			Integer chatParticipantId = createChatParticipant(po);
			savedPO.setChatParticipantID(chatParticipantId);
			domain.save(savedPO);
		} catch (DuplicateRowException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (MissingAttributeException ex) {
			throw new DatabaseException(ex.getMessage());
		} catch (ObjectHasChangedException ex) {
			throw new DatabaseException(ex.getMessage());
		}
	}


	private Integer createChatParticipant(SIPersistentObject newSIPO)
			 throws DuplicateRowException,
			MissingAttributeException, ObjectHasChangedException {
		ChatParticipantPersistentObject po = new ChatParticipantPersistentObject();
		po.setReferenceID(newSIPO.getID());
		po.setIsSi(new Boolean(true));
		ChatParticipantPersistentObject savedPO =
				(ChatParticipantPersistentObject) new ChatParticipantDomain().save(po);
		return savedPO.getID();
	}


	/**
	 *  This method sets the permission to allow a user to interact with the
	 *  specified SI Personality
	 *
	 * @param userId The ID of the User
	 * @param siId The feature to be added to the
	 *      UserToSi attribute
	 * @exception DuplicateRowException Description of Exception
	 * @exception MissingAttributeException Description of Exception
	 * @exception ObjectHasChangedException Description of Exception
	 */
	public void addUserToSi(Integer userId, Integer siId)
			 throws DuplicateRowException,
			MissingAttributeException, ObjectHasChangedException {
		UserToSIResolutionPersistentObject po = new UserToSIResolutionPersistentObject();
		po.setSiId(siId);
		po.setUserId(userId);
		UserToSIResolutionPersistentObject savedPO = null;
		savedPO = (UserToSIResolutionPersistentObject) new UserToSIResolutionDomain().save(po);
	}


	public SI getSI(Integer id) throws NoSuchSIException {
		SIPersistentObject po = (SIPersistentObject) new SIDomain().find(id);
		if (po != null) {
			return SI.getInstance(po);
		} else {
			throw new NoSuchSIException();
		}

	}

}
