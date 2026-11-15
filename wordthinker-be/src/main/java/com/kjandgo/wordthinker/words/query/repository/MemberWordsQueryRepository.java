package com.kjandgo.wordthinker.words.query.repository;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberWordsQueryRepository extends JpaRepository<MemberWords,Long> {

    List<MemberWords> findByMemberId(long memberId);
}
