package com.kjandgo.wordthinker.security.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class JwtPrincipal {
    private Long memberId;
    private String role;
}
