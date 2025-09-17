package com.example.padelo.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "behavior_hobby")
public class BehaviorHobby {

    @EmbeddedId
    private BehaviorHobbyId id;

    @ManyToOne
    @MapsId("behaviorId")
    @JoinColumn(name = "behavior_id", nullable = false)
    private Behavior behavior;

    @ManyToOne
    @MapsId("hobbyId")
    @JoinColumn(name = "hobby_id", nullable = false)
    private Hobby hobby;

    // Constructors
    public BehaviorHobby() {
    }

    // Getters and Setters
    public BehaviorHobbyId getId() {
        return id;
    }

    public void setId(BehaviorHobbyId id) {
        this.id = id;
    }

    public Behavior getBehavior() {
        return behavior;
    }

    public void setBehavior(Behavior behavior) {
        this.behavior = behavior;
    }

    public Hobby getHobby() {
        return hobby;
    }

    public void setHobby(Hobby hobby) {
        this.hobby = hobby;
    }
}

@Embeddable
class BehaviorHobbyId implements java.io.Serializable {

    @Column(name = "behavior_id")
    private Integer behaviorId;

    @Column(name = "hobby_id")
    private Integer hobbyId;

    // Constructors
    public BehaviorHobbyId() {
    }

    public BehaviorHobbyId(Integer behaviorId, Integer hobbyId) {
        this.behaviorId = behaviorId;
        this.hobbyId = hobbyId;
    }

    // Getters and Setters
    public Integer getBehaviorId() {
        return behaviorId;
    }

    public void setBehaviorId(Integer behaviorId) {
        this.behaviorId = behaviorId;
    }

    public Integer getHobbyId() {
        return hobbyId;
    }

    public void setHobbyId(Integer hobbyId) {
        this.hobbyId = hobbyId;
    }

    // Equals and HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        BehaviorHobbyId that = (BehaviorHobbyId) o;
        return behaviorId.equals(that.behaviorId) && hobbyId.equals(that.hobbyId);
    }

    @Override
    public int hashCode() {
        return 31 * behaviorId.hashCode() + hobbyId.hashCode();
    }
}