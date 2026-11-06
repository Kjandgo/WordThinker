package com.kjandgo.wordthinker.member.query.repository;

import com.kjandgo.wordthinker.member.command.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberQueryRepository extends JpaRepository<Member,Long> {
}
