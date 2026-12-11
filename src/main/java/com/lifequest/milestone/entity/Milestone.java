package com.lifequest.milestone.entity;
import jakarta.persistence.*;
import java.time.*;
import java.util.UUID;
@Entity
@Table(name="milestones",uniqueConstraints=@UniqueConstraint(name="uk_milestone_roadmap_sequence",columnNames={"roadmap_id","sequence_number"}))
public class Milestone{
 @Id @Column(nullable=false,updatable=false) private UUID id;
 @Column(name="roadmap_id",nullable=false) private UUID roadmapId;
 @Column(nullable=false,length=150) private String title;
 @Column(length=1000) private String description;
 @Column(name="sequence_number",nullable=false) private Integer sequenceNumber;
 @Column(name="start_date",nullable=false) private LocalDate startDate;
 @Column(name="target_date") private LocalDate targetDate;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private MilestoneStatus status;
 @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
 @Column(name="updated_at",nullable=false) private OffsetDateTime updatedAt;
 protected Milestone(){}
 public static Milestone create(UUID roadmapId,String title,String description,Integer sequenceNumber,LocalDate startDate,LocalDate targetDate){
  Milestone m=new Milestone();m.id=UUID.randomUUID();m.roadmapId=roadmapId;m.title=title.trim();m.description=description;
  m.sequenceNumber=sequenceNumber;m.startDate=startDate;m.targetDate=targetDate;m.status=MilestoneStatus.NOT_STARTED;
  m.createdAt=OffsetDateTime.now();m.updatedAt=m.createdAt;return m;
 }
 public UUID getId(){return id;} public UUID getRoadmapId(){return roadmapId;} public String getTitle(){return title;}
 public String getDescription(){return description;} public Integer getSequenceNumber(){return sequenceNumber;}
 public LocalDate getStartDate(){return startDate;} public LocalDate getTargetDate(){return targetDate;}
 public MilestoneStatus getStatus(){return status;} public OffsetDateTime getCreatedAt(){return createdAt;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
}