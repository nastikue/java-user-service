package com.pet.userservice.chat.controller;

import com.pet.userservice.chat.domain.ChatDomain;
import com.pet.userservice.chat.model.ChatFrames.DomainInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatDomainController {

	@GetMapping("/domains")
	public List<DomainInfo> listDomains() {
		return Arrays.stream(ChatDomain.values())
				.map(domain -> new DomainInfo(domain.getId(), domain.getLabel()))
				.toList();
	}

}