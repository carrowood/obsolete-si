
package com.cybertivity.si.common;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.StringTokenizer;
import java.util.List;

/**
 * Title:        Common SI Code
 * File Version:  $Id: ProtocolLib.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author <A HREF="mailto:chris.arrowood@cybertivity.com">Chris Arrowood</A>
 * @created October 14, 2001
 * @version $Id: ProtocolLib.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 */

public class ProtocolLib {

	/** Version of this protocol */
	public final static String version = "1.0";
	/** String to use to enclose literals like you would use quotes */
	public final static String qualifier = "\"";
	/** String used to delimit values */
	public final static String delimiter = ",";

	/** */
	public final static int USERNAME_MIN_SIZE = 5;
	/** */
	public final static int USERNAME_MAX_SIZE = 25;
	/** */
	public final static int PASSWORD_MIN_SIZE = 5;
	/** */
	public final static int PASSWORD_MAX_SIZE = 25;
	/** */
	public final static int EMAIL_MIN_SIZE = 6;
	//a@b.uk is valid and 6 chars
	/** */
	public final static int EMAIL_MAX_SIZE = 100;
	/** */
	public final static int NAME_MIN_SIZE = 2;
	/** */
	public final static int NAME_MAX_SIZE = 50;

	/** Number of fields in the ArrayList returned by reply 600 */
	public final static int SI_LIST_FIELD_SIZE = 4;

	private final static HashMap requestText = new HashMap();
	private final static HashMap replyText = new HashMap();
	static {
		//requestText
		requestText.put("0", "Create new user.");
		requestText.put("1", "Log on to the system");
		requestText.put("2", "Log off of the system");
		requestText.put("3", "Create new SI");
		requestText.put("4", "Retrieve SI List");
		requestText.put("5", "New Conversation");
		requestText.put("400", "Dialog");
		//replyText
		replyText.put("400", "Dialog");
		replyText.put("500", "Success.");
		replyText.put("501", "Log in failed. Check username or password.");
		replyText.put("502", "Too many users.  Try again.");
		replyText.put("503", "You are not logged in.");
		replyText.put("504", "Username already taken.");
		replyText.put("505", "Invalid username. Must be between " + USERNAME_MIN_SIZE + " and " + USERNAME_MAX_SIZE + " characters using A-Z and 0-9 only.");
		replyText.put("506", "Invalid password. Must be between " + PASSWORD_MIN_SIZE + " and " + PASSWORD_MAX_SIZE + " characters using A-Z and 0-9 only.");
		replyText.put("507", "Invalid email address.  Must be between " + EMAIL_MIN_SIZE + " and " + EMAIL_MAX_SIZE + " characters.");
		replyText.put("508", "Invalid email address.  Contains invalid characters.");
		replyText.put("509", "Invalid name.  Must be between " + NAME_MIN_SIZE + " and " + NAME_MAX_SIZE + " characters using A-Z only.");
		replyText.put("550", "Failed. You have reached the maximum allowed number of SI's.");
		replyText.put("600", "SI List");
		replyText.put("601", "No SI's exist for this user.");
		replyText.put("602", "No SI's exist for this user.");
		replyText.put("625", "New Conversation ID");
		replyText.put("900", "Unknown Request");
		replyText.put("901", "Server error.  Please try again later.");
		replyText.put("902", "Failed. Please upgrade your client to continue.");
		replyText.put("999", "Not implemented yet.");
	}


	/**
	 * 0 = Create new user.
	 *
	 * @param user Desired username of user
	 * @param pass Desired password of user
	 * @param email Email address of user
	 * @param firstName First name of user
	 * @param lastName Last name of user
	 * @param clientVersion Name and Verson of client making login request
	 * @return Formatted string like:
	 * @0@,@username@,@password@,@EmailAddress@,@FirstName@,@LastName@,@clientVersion@/n
	 */
	public static String buildRequest0(String user, String pass, String email,
			String firstName, String lastName, String clientVersion) {
		String[] params = {
				user,
				pass,
				email,
				firstName,
				lastName,
				clientVersion,
				version
				};
		return requestBuilder("0", params);
	}


	public static ArrayList parseReply(String request) {
		return parseRequest(request);
	}


	public static ArrayList parseRequest(String request) {
		request = trimQualifiers(request);
		ArrayList arrayList = new ArrayList();
		StringTokenizer st = new StringTokenizer(request, qualifier + delimiter + qualifier);
		while (st.hasMoreTokens()) {
			arrayList.add(st.nextToken());
		}
		return arrayList;
	}


	/**
	 * 1 = Log on to the system
	 *
	 * @param user Username of user
	 * @param pass Password of user
	 * @param clientVersion Name and Verson of client making login request
	 * @return Formatted string like:
	 * @1@,@username@,@password@,@protocolVersion@,@clientVersion@/n
	 */
	public static String buildRequest1(String user, String pass, String clientVersion) {
		String[] params = {
				user,
				pass,
				clientVersion,
				version
				};
		return requestBuilder("1", params);
	}


	/**
	 * 2 = Log out of the system
	 *
	 * @param user Username of user
	 * @param pass Password of user
	 * @return Formatted string like:
	 * @2@,@username@,@password@,@protocolVersion@/n
	 */
	public static String buildRequest2(String user, String pass) {
		String[] params = {
				user,
				pass,
				version
				};
		return requestBuilder("2", params);
	}


	/**
	 * 3 = Create new SI
	 *
	 * @param user
	 * @param pass
	 * @param first
	 * @param middle
	 * @return Formatted string like:
	 * @2@,@username@,@password@,@FirstName@,@MiddleName@,@protocolVersion@/n
	 */
	public static String buildRequest3(String user, String pass, String first, String middle) {
		String[] params = {
				user,
				pass,
				first,
				middle,
				version
				};
		return requestBuilder("3", params);
	}


	/**
	 * 4 = Retrieve SI List
	 *
	 * @param user
	 * @param pass
	 * @return Formatted string like:
	 * @2@,@username@,@password@,@protocolVersion@/n
	 */
	public static String buildRequest4(String user, String pass) {
		String[] params = {
				user,
				pass,
				version
				};
		return requestBuilder("4", params);
	}


	/**
	 * 5 = New Conversation
	 */
	public static String buildRequest5(String user, String pass, String si) {
		String[] params = {
				user,
				pass,
				si,
				version
				};
		return requestBuilder("5", params);
	}


	/**
	 * 900 = Unknown Request
	 *
	 * @param replyCode
	 * @return Formatted string like:
	 * @900@/n
	 */
	public static String buildReply(String replyCode) {
		String[] params = {};
		return requestBuilder(replyCode, params);
	}


	/**
	 * Given a numeric code in the form of a string and an array of arguments,
	 * this function will return a comma seperated string of those params.  The
	 * params are added in the order they appear in the array.
	 *
	 * @param code
	 * @param args
	 * @return Description of the Return Value
	 */
	private static String requestBuilder(String code, String[] args) {
		StringBuffer returnString = new StringBuffer();
		returnString.append(qualifier + code + qualifier);
		for (int i = 0; i < args.length; i++) {
			returnString.append(delimiter + qualifier + args[i] + qualifier);
		}
		return returnString.toString() + "\n";
	}


	public static String getRequestDescription(String s) throws ProtocolException {
		if (requestText.containsKey(s)) {
			return (String) requestText.get((Object) s);
		} else {
			throw new ProtocolException("No such request: " + getCode(s));
		}
	}


	/**
	 * Every reply or request starts with a code that identifies what
	 * information it contains. This will return that code.
	 *
	 * @param s Request or Reply string
	 * @return The code value of this reply or request
	 */

	public static String getCode(String s) {
		ArrayList arrayList = parseReply(s);
		return (String) arrayList.get(0);
	}


	public static String getReplyDescription(String reply) throws ProtocolException {
		String replyCode = getCode(reply);
		if (replyText.containsKey(replyCode)) {
			return (String) replyText.get((Object) replyCode);
		} else {
			throw new ProtocolException("No such reply: " + replyCode);
		}
	}


	/**
	 *  Removes the first and last chars from a string if they are qualifiers.
	 *  This allows use to split the string into tokens
	 *
	 * @param s
	 * @return Description of the Return Value
	 */
	public static String trimQualifiers(String s) {
		if (s.startsWith(qualifier)) {
			s = s.substring(1);
		}
		if (s.endsWith(qualifier)) {
			s = s.substring(0, s.length() - 1);
		}
		return s;
	}


	/**
	 * 400 = Dialog
	 *
	 * @param conversationID
	 * @return Formatted string like:
	 * @400@,@conversationID@,@dialog@/n
	 */
	public static String buildReply400(String user, String pass, String conversationID, String dialog) {
		String[] params = {
				user,
				pass,
				conversationID,
				dialog
				};
		return requestBuilder("400", params);
	}


	/**
	 * 400 = Dialog
	 * @return Formatted string like:
	 * @400@,@conversationID@,@dialog@/n
	 */
	public static String buildRequest400(String user, String pass, String conversationID, String dialog) {
		return buildReply400(user, pass, conversationID, dialog);
	}

	/**
	 * 600 = SI List Reply
	 *
	 * @param SIs
	 * @return Formatted string like:
	 * @600@,@SI1UserName@,@SI1FirstName@,@SI1MiddleName@,@SI1LastName@,
	 * @SI2FirstName@,@SI2MiddleName@,@SI2LastName@,..../n
	 */
	public static String buildReply600(List SIs) {
		int currentArrayPosition = 0;
		String[] params = new String[SIs.size() * SI_LIST_FIELD_SIZE];
		for (int i = 0; i < SIs.size(); i++) {
			StringTokenizer st = new StringTokenizer((String) SIs.get(i), qualifier + delimiter + qualifier);
			while (st.hasMoreTokens()) {
				params[currentArrayPosition] = st.nextToken();
				currentArrayPosition++;
			}
		}
		return requestBuilder("600", params);
	}

	/**
	 * 625 = New COnversation ID
	 *
	 * @param SIs
	 * @return Formatted string like:
	 * @600@,@SI1UserName@,@SI1FirstName@,@SI1MiddleName@,@SI1LastName@,
	 * @SI2FirstName@,@SI2MiddleName@,@SI2LastName@,..../n
	 */
	public static String buildReply625(String conversationID) {
		String[] params = {
				conversationID
				};
		return requestBuilder("625", params);
	}
}
