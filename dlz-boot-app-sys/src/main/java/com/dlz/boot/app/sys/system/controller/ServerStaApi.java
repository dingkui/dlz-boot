package com.dlz.boot.app.sys.system.controller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/s"})
@Slf4j
public class ServerStaApi {
	@Value("${version:unknow}")
	private String version;

	@GetMapping({"/ver"})
	public String ver(){
		return version;
	}

	@GetMapping({"/sta"})
	public String sta() {
		return "ok";
	}
}
