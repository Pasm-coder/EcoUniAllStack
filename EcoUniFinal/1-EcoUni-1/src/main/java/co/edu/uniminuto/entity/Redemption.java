package co.edu.uniminuto.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "redemption")
public class Redemption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "redemption_id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;

    @NotNull
    @Positive
    @Column(name = "spent_points", nullable = false)
    private Integer spentPoints;

    @Column(name = "redeemed_at", updatable = false)
    private LocalDateTime redeemedAt;

    public Redemption() {}

    @PrePersist
    protected void onCreate() {
        if (redeemedAt == null) redeemedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Reward getReward() {
        return reward;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public Integer getSpentPoints() {
        return spentPoints;
    }

    public void setSpentPoints(Integer spentPoints) {
        this.spentPoints = spentPoints;
    }

    public LocalDateTime getRedeemedAt() {
        return redeemedAt;
    }

    public void setRedeemedAt(LocalDateTime redeemedAt) {
        this.redeemedAt = redeemedAt;
    }
}
