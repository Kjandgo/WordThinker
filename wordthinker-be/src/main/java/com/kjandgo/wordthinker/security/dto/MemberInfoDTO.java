package com.kjandgo.wordthinker.security.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
@Builder
public class MemberInfoDTO {
    private Long memberId;
    private String email;
    private String name;
    private String imgUrl;
    private String role;
}
