package com.openrun.domain.store;

import com.openrun.domain.member.Member;
import com.openrun.domain.member.MemberRepository;
import com.openrun.domain.member.Role;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = {
        "spring.jpa.show-sql=true",
        "logging.level.org.hibernate.SQL=DEBUG"
})
class StoreRepositoryTest {

    @Autowired StoreRepository storeRepository;
    @Autowired MemberRepository memberRepository;
    @Autowired EntityManager em;

    @Test
    void list_loadsWithinSingleQuery() {
        // given: 회원 100 + 승인 매장 100
        for (int i = 0; i < 100; i++) {
            Member owner = memberRepository.save(Member.builder()
                    .email("p" + i + "@b.com").password("x").nickname("p" + i)
                    .phoneNumber("010").role(Role.PARTNER).build());
            Store s = Store.builder().partner(owner).name("s" + i)
                    .description("d").address("a").category("c").build();
            s.approve();
            storeRepository.save(s);
        }
        em.flush();
        em.clear(); // 영속성 컨텍스트 비움 → 조회가 실제 DB를 치도록(1차 캐시 회피)
        
        Statistics stats = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);
        stats.clear();

        // when: 목록 조회 + partner 접근(StoreResponse.from = partner.nickname)
        List<StoreResponse> result = storeRepository.findByStatus(StoreStatus.APPROVED).stream()
                .map(StoreResponse::from)
                .toList();

        // then
        long queries = stats.getPrepareStatementCount();
        System.out.println("매장 " + result.size() + "개 목록 조회 실행 쿼리 수 = " + queries);
        assertEquals(1, queries, "목록 조회는 단일 쿼리여야 한다 (연관 로딩 N+1 방지)");
    }
}
