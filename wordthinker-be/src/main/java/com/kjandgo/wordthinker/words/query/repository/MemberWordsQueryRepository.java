package com.kjandgo.wordthinker.words.query.repository;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MemberWordsQueryRepository extends JpaRepository<MemberWords, Long> {

    @Query("""
            SELECT m FROM MemberWords m
            WHERE m.memberId = :member_id
            AND (
                m.word LIKE CONCAT('%', :keyword, '%')
                OR m.meaning LIKE CONCAT('%', :keyword, '%')
            )
            """)
    Page<MemberWords> searchWords(
            @Param("memberId") Long memberId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    Page<MemberWords> findByMemberId(long memberId, Pageable pageable);

    @Query(value = """
        SELECT w.*
        FROM member_words w
        WHERE w.member_id = :memberId
        ORDER BY RAND()
        LIMIT :testRange
        """, nativeQuery = true)
    List<MemberWords> findByMemberIdForTest(
            @Param("memberId") long memberId,
            @Param("testRange") int testRange
    );
}
