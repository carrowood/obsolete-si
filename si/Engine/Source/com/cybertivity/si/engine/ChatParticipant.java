package com.cybertivity.si.engine;
import java.util.Observer;

/**
 * Title:         Simulated Intelligence Engine
 * File Version:  $Id: ChatParticipant.java,v 1.1 2003/04/18 12:28:00 chris Exp $
 * Copyright:     Copyright (c) 2001
 * Company:       <A HREF="http://www.cybertivity.com">Cybertivity</A>
 *
 * @author
 * @created March 26, 2002
 * @version 1.0
 */

public interface ChatParticipant extends Observer{

	public Integer getChatParticipantId();

	public Integer getNativeId();


	public boolean isSI();
}
