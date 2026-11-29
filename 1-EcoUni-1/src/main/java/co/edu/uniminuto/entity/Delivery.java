package co.edu.uniminuto.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "delivery")
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private RecyclingCompany company;

    @ManyToOne(optional = true)
    @JoinColumn(name = "request_id", nullable = true)
    private CollectionRequest request;

    @ManyToOne(optional = true)
    @JoinColumn(name = "point_id", nullable = true)
    private CollectionPoint point;

    @Column(name = "delivered_at", updatable = false)
    private LocalDateTime deliveredAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public Delivery() {}

    @PrePersist
    protected void onCreate() {
        if (deliveredAt == null) deliveredAt = LocalDateTime.now();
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

    public RecyclingCompany getCompany() {
        return company;
    }

    public void setCompany(RecyclingCompany company) {
        this.company = company;
    }

    public CollectionRequest getRequest() {
        return request;
    }

    public void setRequest(CollectionRequest request) {
        this.request = request;
    }

    public CollectionPoint getPoint() {
        return point;
    }

    public void setPoint(CollectionPoint point) {
        this.point = point;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
