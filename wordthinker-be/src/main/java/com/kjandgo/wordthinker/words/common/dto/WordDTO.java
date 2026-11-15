package com.kjandgo.wordthinker.words.common.dto;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class WordDTO {
    private Long id;
    private String word;
    private String meaning;
    private String example;
}
