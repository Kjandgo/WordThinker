package com.kjandgo.wordthinker.member.command.controller;

import com.kjandgo.wordthinker.member.command.service.MemberCommandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/member")
public class MemberCommandController {
    private final MemberCommandService memberCommandService;
    public MemberCommandController(MemberCommandService memberCommandService){
        this.memberCommandService = memberCommandService;
    }

}
