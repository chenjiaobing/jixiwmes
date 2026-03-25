package com.base.modules.message.handle;

import org.springframework.core.io.ByteArrayResource;

public interface ISendMsgHandle {

	void SendMsg(String es_receiver, String es_title, String es_content);

	void SendMsg(String es_receiver, String es_title, String es_content, ByteArrayResource bt, String attachname, String cc_user);
}
