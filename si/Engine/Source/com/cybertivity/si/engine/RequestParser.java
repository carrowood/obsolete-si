package com.cybertivity.si.engine;
import java.util.ArrayList;
import java.util.ArrayList;
import java.util.List;
import java.net.InetAddress;
import com.cybertivity.si.common.ProtocolLib;
import com.cybertivity.si.common.SIValidationLib;
import com.cybertivity.si.engine.db.DatabaseException;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: RequestParser.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       Cybertivity
 *
 * @author Chris Arrowood
 * @created October 13, 2001
 * @version 1.0
 */

public class RequestParser {

	private static RequestParser requestParser = null;
	private UserManager userManager = UserManager.getInstance();
	private SIManager siManager = SIManager.getInstance();
	private ConversationManager conversationManager = ConversationManager.getInstance();


	/**
	 * Singleton private constructor
	 */
	private RequestParser() { }


	/**
	 * Singleton
	 *
	 * @return The instance value
	 */
	public static RequestParser getInstance() {
		if (requestParser == null) {
			return new RequestParser();
		} else {
			return requestParser;
		}

	}



	public String handle(String request,int port, InetAddress address) {
		String requestNumber = ProtocolLib.getCode(request);
		int iReqNumber = Integer.parseInt(requestNumber);

		ArrayList arrayList = ProtocolLib.parseRequest(request);
		User currentUser = null;
		//check min client version sys param for login, newuser, newsi, etc
		//to do

		//check if logged in where appropriate
		if (iReqNumber > 2) {
			if (!userManager.isLoggedIn((String) arrayList.get(1))) {
				return ProtocolLib.buildReply("503");
			} else {
				//they were logged in; update the last login time to prevent from going stale and being logged out
				currentUser = userManager.getCachedByUserName((String) arrayList.get(1));
				currentUser.updateLastLogin();
			}
		}
		switch (iReqNumber) {
			case 0:
				//0 = Create new user
				return createUser(arrayList);
			case 1:
				//1 = Log on to the system
				return loginUser(arrayList,port, address);
			case 2:
				//2 = Log out of the system
				currentUser = userManager.getCachedByUserName((String) arrayList.get(1));
				return logoutUser(arrayList, currentUser);
			case 3:
				//3 = Create new SI
				return createSI(arrayList, currentUser);
			case 4:
				//4 = Retrieve SI List
				return returnSIList(arrayList, currentUser);
			case 5:
				//5 = New Conversation
				return newConversationID(arrayList, currentUser);
			case 400:
				//400 = Dialog
				return processDialog(arrayList, currentUser);
			default:
				return ProtocolLib.buildReply("900");
		}
	}



	private String createSI(ArrayList arrayList, User currentUser) {
		try {
			List siList = currentUser.getSIs();
			int maxAllowed = Integer.parseInt(SystemParameter.get("MaxSIsPerUser"));
			if (siList.size() >= maxAllowed) {
				return ProtocolLib.buildReply("550");
			}
			siManager.create(currentUser, (String) arrayList.get(3), (String) arrayList.get(4), currentUser.getLastName());
		} catch (DatabaseException ex) {
			return ProtocolLib.buildReply("901");
			//"Server error.  Please try again later."
		}
		return ProtocolLib.buildReply("500");
	}


	private String logoutUser(ArrayList arrayList, User user) {
		//* @2@,@username@,@password@,@protocolVersion@/n
		if (user == null) {
			//already logged out, probably from timeout for inactivity
			return ProtocolLib.buildReply("500");
		}
		if (user.authenticate((String) arrayList.get(2))) {
			userManager.logout((String) arrayList.get(1));
			return ProtocolLib.buildReply("500");
		} else {
			return ProtocolLib.buildReply("501");
		}
	}


	private String newConversationID(ArrayList arrayList, User user) {
		//* @5@,@username@,@password@,@siid@@protocolVersion@/n
		//get new conv id

		try {
			SI si = siManager.getSI(new Integer((String) arrayList.get(3)));
			Integer id = conversationManager.create(user, si);
			return ProtocolLib.buildReply625(id.toString());
		} catch (DatabaseException ex) {
			return ProtocolLib.buildReply("901");
		} catch (NoSuchSIException ex) {
			return ProtocolLib.buildReply("602");
		}
	}


	private String loginUser(ArrayList arrayList, int port, InetAddress address) {
		//@1@,@username@,@password@,@protocolVersion@,@clientVersion@/n
		if (!SIValidationLib.isValidUserName((String) arrayList.get(1))) {
			return ProtocolLib.buildReply("505");
		}
		//get user
		try {
			User user = userManager.getFromDatabaseByUserName((String) arrayList.get(1));
			if (user.authenticate((String) arrayList.get(2))) {
				userManager.login(user);
				user.setPort(port);
				user.setAddress(address.getHostAddress());
				return ProtocolLib.buildReply("500");
			} else {
				return ProtocolLib.buildReply("501");
			}
		} catch (NoSuchUserException ex) {
			return ProtocolLib.buildReply("501");
		}
	}


	private String createUser(ArrayList arrayList) {
		if (!SIValidationLib.isValidUserName((String) arrayList.get(1))) {
			return ProtocolLib.buildReply("505");
		}
		if (!SIValidationLib.isValidPassword((String) arrayList.get(2))) {
			return ProtocolLib.buildReply("506");
		}
		if (!SIValidationLib.isEmailAddressValidSize((String) arrayList.get(3))) {
			return ProtocolLib.buildReply("507");
		}
		if (!SIValidationLib.isEmailValidCharacters((String) arrayList.get(3))) {
			return ProtocolLib.buildReply("508");
		}
		if (!SIValidationLib.isValidName((String) arrayList.get(4))) {
			return ProtocolLib.buildReply("509");
		}
		if (!SIValidationLib.isValidName((String) arrayList.get(5))) {
			return ProtocolLib.buildReply("509");
		}
		if (UserManager.exists((String) arrayList.get(1))) {
			return ProtocolLib.buildReply("504");
		} else {
			try {
				userManager.create((String) arrayList.get(1),
						(String) arrayList.get(2), (String) arrayList.get(3),
						(String) arrayList.get(4), (String) arrayList.get(5));
				return ProtocolLib.buildReply("500");
			} catch (DatabaseException ex) {
				return ProtocolLib.buildReply("901");
			}
		}
	}


	private String processDialog(ArrayList arrayList, User user) {
		try {
			String conversationIDString = (String) arrayList.get(3);
			String dialog = (String) arrayList.get(4);
			conversationManager.addDialog(user.getChatParticipantID(), new Integer(conversationIDString), dialog);
			return ProtocolLib.buildReply("500");
		} catch (DatabaseException ex) {
			return ProtocolLib.buildReply("901");
		}
	}


	/**
	 * Returns an Arraylist of strings where each string is a line of info
	 * about a si that the user has access to.
	 *
	 * @param arrayList Description of the Parameter
	 * @param user Description of the Parameter
	 * @return Description of the Return Value
	 */
	private String returnSIList(ArrayList arrayList, User user) {
		List SIs = user.getSIs();
		if (SIs.size() > 0) {
			List SIinfo = new ArrayList();
			String q = ProtocolLib.qualifier;
			for (int i = 0; i < SIs.size(); i++) {
				SI si = (SI) SIs.get(i);
				String userID = q + si.getNativeId().toString() + q;
				String firstName = q + si.getFirstName() + q;
				String middleName = q + si.getMiddleName() + q;
				String lastName = q + si.getLastName() + q;
				SIinfo.add(userID + ProtocolLib.delimiter + firstName
						 + ProtocolLib.delimiter + middleName + ProtocolLib.delimiter
						 + lastName);
			}
			return ProtocolLib.buildReply600(SIinfo);
		} else {
			return ProtocolLib.buildReply("601");
		}
	}
}
