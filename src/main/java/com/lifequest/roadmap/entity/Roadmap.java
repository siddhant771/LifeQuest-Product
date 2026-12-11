package com.lifequest.roadmap.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity
@Table(name="roadmaps", uniqueConstraints=@UniqueConstraint(name="uk_roadmap_goal_version", columnNames={"goal_id","version"}))
public class Roadmap {
 @Id @Column(nullable=false,updatable=false) private UUID id;
 @Column(name="goal_id",nullable=false) private UUID goalId;
 @Column(nullable=false,length=150) private String title;
 @Column(length=1000) private String description;
 @Column(nullable=false) private Integer version;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private RoadmapStatus status;
 @Column(name="start_date",nullable=false) private LocalDate startDate;
 @Column(name="target_date") private LocalDate targetDate;
 @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
 @Column(name="updated_at",nullable=false) private OffsetDateTime updatedAt;
 protected Roadmap(){}
 public static Roadmap create(UUID goalId,String title,String description,Integer version,LocalDate startDate,LocalDate targetDate){
  Roadmap r=new Roadmap(); r.id=UUID.randomUUID(); r.goalId=goalId; r.title=title.trim(); r.description=description;
  r.version=version; r.status=RoadmapStatus.ACTIVE; r.startDate=startDate; r.targetDate=targetDate;
  r.createdAt=OffsetDateTime.now(); r.updatedAt=r.createdAt; return r;
 }
 public UUID getId(){return id;} public UUID getGoalId(){return goalId;} public String getTitle(){return title;}
 public String getDescription(){return description;} public Integer getVersion(){return version;} public RoadmapStatus getStatus(){return status;}
 public LocalDate getStartDate(){return startDate;} public LocalDate getTargetDate(){return targetDate;}
 public OffsetDateTime getCreatedAt(){return createdAt;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
}