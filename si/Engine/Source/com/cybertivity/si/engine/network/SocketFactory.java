package com.cybertivity.si.engine.network;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: SocketFactory.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       Cybertivity
 * The SocketFactory object simply starts a socket (in a new thread) and waits for a
 * conection.  When a connection is established, it creates a SocketHandler
 * and hands the connection off.  A SocketHandler thread is created for each new connection.
 *
 * @author Chris Arrowood
 * @created (10/24/2000 9:05PM)
 * @version 1.0
 */

public class SocketFactory extends Thread {
	private Socket sock;
	private ServerSocket servsock;

	// as defined in the java.net.ServerSocket API docs. If a connection
	// indication arrives when the queue is full, the connection is refused
	private int maxConnections = 25;
	private int port;
	private static int timeOut = 5000;

	private boolean isEnabled = true;
	private boolean keepAlive = true;
	private boolean isListeningFlag = false;
	//ms
	private static SocketFactory instance = null;
	private boolean logToConsole = true;


	/**
	 * just a constructor
	 * Creation date: (10/24/2000 9:05PM)
	 *
	 * @param portArg Description of the Parameter
	 * @param maxConnectionsArg Description of the Parameter
	 */
	private SocketFactory(int portArg, int maxConnectionsArg) {
		port = portArg;
		maxConnections = maxConnectionsArg;
	}


	/**
	 * Singleton
	 *
	 * @param portArg Description of the Parameter
	 * @param maxConnectionsArg Description of the Parameter
	 * @return The instance value
	 */
	public static SocketFactory getInstance(int portArg, int maxConnectionsArg) {
		if (instance == null) {
			instance = new SocketFactory(portArg, maxConnectionsArg);
		}
		return instance;
	}


	public final void run() {
		try {
			servsock = new ServerSocket(port, maxConnections);
			log("SocketFactory: Initialized");
			while (keepAlive) {
				while (isEnabled) {
					isListeningFlag = true;
					//wait for the next incoming client connection
					sock = servsock.accept();
					//hand it off to a sockethandler
					new SocketHandler(sock).start();
				}
			}
			log("SocketFactory: Exiting...");
		} catch (IOException ioe) {
			isListeningFlag = false;
			if (isEnabled) {
				//handle ioe thrown when we call servsock.close()
				log("SocketFactory failed to start: " + ioe);
			}
		}
	}


	public final void setLogToConsole(boolean arg) {
		logToConsole = arg;
	}


	public final boolean getLogToConsole() {
		return logToConsole;
	}


	private final void log(String text) {
		if (logToConsole) {
			System.out.println(text);
		}
	}


	//we must stop listening for a second
	public final void setPort(int portArg) throws IOException {
		disable();
		port = portArg;
		servsock = new ServerSocket(port, maxConnections);
		enable();
	}


	public final int getPort() {
		return port;
	}


	//we must stop listening for a second
	public final void setMaxConnections(int arg) throws IOException {
		disable();
		maxConnections = arg;
		servsock = new ServerSocket(port, maxConnections);
		enable();
	}


	public final int getMaxConnections() {
		return maxConnections;
	}


	/**
	 * Tells the Listener to start acceptiong connections
	 * Creation date: (10/30/2000 7:01PM)
	 */
	public final void enable() {
		isEnabled = true;
		log("SocketFactory: Now accepting connections");
	}


	/**
	 * Tells the Listener to stop acceptiong connections
	 * Creation date: (10/30/2000 7:01PM)
	 */
	public final void disable() {
		isEnabled = false;
		log("SocketFactory: Disabled");
	}


	/**
	 * Tells the Listener thread to exit
	 * Creation date: (12/26/2000 8:58PM)
	 */
	public final void kill() {
		disable();
		try {
			if (servsock != null) {
				servsock.close();
			}
		} catch (IOException ioe) {
		}
		keepAlive = false;
	}


	public static void send(String text, String inetAddress, int port) {
		try {
			Socket sock = new Socket(inetAddress, port);
			sock.setSoTimeout(timeOut);
			PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
			//Send data over socket
			out.println(text);
		} catch (IOException ex) {
			System.err.println("Error:" + ex.getMessage());
		}
	}
}
