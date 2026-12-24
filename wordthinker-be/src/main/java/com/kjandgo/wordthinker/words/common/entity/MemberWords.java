package com.kjandgo.wordthinker.words.common.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="member_words")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class MemberWords {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "member_id")
    private long memberId;
    @Column(name = "word", nullable=false)
    private String word;
    @Column(name = "meaning")
    private String meaning;
    @Column(name = "example")
    private String example;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
