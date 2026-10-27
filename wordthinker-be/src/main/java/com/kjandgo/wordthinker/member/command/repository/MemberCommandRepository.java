package com.kjandgo.wordthinker.member.command.repository;

import com.kjandgo.wordthinker.member.command.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberCommandRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByProviderAndProviderUserId(String provider, String providerUserId);
}
