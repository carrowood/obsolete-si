package com.cybertivity.si.engine.network;

import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.PrintWriter;
import com.cybertivity.si.engine.RequestParser;
import com.cybertivity.si.engine.util.MiscLib;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SocketHandler.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       Cybertivity
 *
 * @author Chris Arrowood
 * @created October 10, 2001
 * @version 1.0
 */
public class SocketHandler extends Thread {

	private Socket sock = null;


	public SocketHandler(Socket sockArg ) {
		sock = sockArg;
	}


	public void run() {
		//log("SocketHandler: " + currentThread() + " Started");
		fireInputHandler();
	}


	private void fireInputHandler() {
		String inText;
		String outText;
		StringBuffer buf = new StringBuffer();
		BufferedReader in;
		PrintWriter out;
		try {
			in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
			out = new PrintWriter(sock.getOutputStream(), true);
			RequestParser requestParser = RequestParser.getInstance();
			inText = in.readLine();
			outText = requestParser.handle(inText,sock.getLocalPort(),sock.getInetAddress());
			MiscLib.log("SocketHandler: " + currentThread() + " Received input: " + inText);
			if (outText != null) {
				//Send data back to client
				out.println(outText);
				MiscLib.log("SocketHandler: " + currentThread() + " Sent response: " + outText);
			}else{
				out.println("");
			}
		} catch (IOException e) {
			MiscLib.log("SocketHandler: " + currentThread() + " IOException: " + e.getMessage());
		}
		//log("SocketHandler: " + currentThread() + " Exiting");
	}
}
