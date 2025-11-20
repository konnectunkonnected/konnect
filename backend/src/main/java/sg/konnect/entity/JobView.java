package sg.konnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Track job views for analytics and recommendations
 * Helps understand user behavior in blue-collar job market
 */
@Entity
@Table(name = "job_views", indexes = {
    @Index(name = "idx_job_view_job", columnList = "job_id"),
    @Index(name = "idx_job_view_user", columnList = "user_id"),
    @Index(name = "idx_job_view_created", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobView {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // Null if anonymous
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;
    
    @Column(name = "device_type", length = 20)
    private String deviceType; // MOBILE, TABLET, DESKTOP
    
    @Column(name = "referrer", columnDefinition = "TEXT")
    private String referrer;
    
    @Column(name = "session_id", length = 100)
    private String sessionId;
    
    @Column(name = "view_duration_seconds")
    private Integer viewDurationSeconds;
    
    @Column(name = "scrolled_to_bottom")
    private Boolean scrolledToBottom = false;
    
    @Column(name = "clicked_apply")
    private Boolean clickedApply = false;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

