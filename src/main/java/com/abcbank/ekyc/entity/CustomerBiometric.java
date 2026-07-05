package com.abcbank.ekyc.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer_biometrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerBiometric extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private EkycSession session;

    @Column(name = "liveness_passed", nullable = false)
    private Boolean livenessPassed;

    @Column(name = "liveness_video_url", length = 500)
    private String livenessVideoUrl;

    @Column(name = "face_similarity_score")
    private Double faceSimilarityScore;

    @Column(name = "face_match_passed")
    private Boolean faceMatchPassed;
}
