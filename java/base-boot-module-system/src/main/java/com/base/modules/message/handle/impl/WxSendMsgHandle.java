package com.base.modules.message.handle.impl;

import com.base.modules.message.handle.ISendMsgHandle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;

@Slf4j
public class WxSendMsgHandle implements ISendMsgHandle {

	@Override
	public void SendMsg(String es_receiver, String es_title, String es_content) {
		// TODO Auto-generated method stub
		log.info("发微信消息模板");
	}

	@Override
	public void SendMsg(String es_receiver, String es_title, String es_content, ByteArrayResource bt, String attachname, String cc_user){

	}

}
