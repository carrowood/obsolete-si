package com.cybertivity.si.engine;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: Main.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       Cybertivity
 *
 * @author Chris Arrowood
 * @created October 13, 2001
 * @version 1.0
 */

import com.cybertivity.common.utils.Console;
import com.cybertivity.si.engine.network.SocketFactory;
import com.cybertivity.si.engine.network.SocketHandler;

public class Main {

    public Main() {
        showBanner();
        startListener();
    }

    public static void main(String[] args) {
        Main main1 = new Main();
    }

    public void showBanner(){
        Console.println("Simulated Intelligence Engine");
        Console.println("Copyright 2001 Cybertivity");
        Console.println(" ");
    }

    private void startListener(){
        SocketFactory listener = SocketFactory.getInstance(5240, 50);
        listener.start();
        /**
         *   @todo add a in.read so we can read and process commands
         *   we need a "/quit" command so we can exit gracefully
         */


    }
}