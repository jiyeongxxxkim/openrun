package com.openrun.domain.store;

import com.openrun.domain.member.Member;
import com.openrun.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "store")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Member partner;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String address;

    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status;

    @Builder
    private Store(Member partner, String name, String description, String address, String category) {
        this.partner = partner;
        this.name = name;
        this.description = description;
        this.address = address;
        this.category = category;
        this.status = StoreStatus.PENDING;
    }

    public void update(String name, String description, String address, String category) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.category = category;
    }

    public void softDelete() {
        this.status = StoreStatus.DELETED;
    }

    public void approve() {
        this.status = StoreStatus.APPROVED;
    }

    public boolean isOwnedBy(Long memberId) {
        return partner.getId().equals(memberId);
    }
}
