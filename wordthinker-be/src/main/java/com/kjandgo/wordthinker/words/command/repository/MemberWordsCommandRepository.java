package com.kjandgo.wordthinker.words.command.repository;

import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberWordsCommandRepository extends JpaRepository<MemberWords,Long> {

    MemberWords findByMemberIdAndWord(long memberId, String word);

    MemberWords findByMemberIdAndId(long memberId, long id);

    boolean existsByMemberIdAndWord(long memberId, String word);
}
