package com.lifequest.weeklytarget.entity;
import jakarta.persistence.*;
import java.time.*;
import java.util.UUID;
@Entity
@Table(name="weekly_targets",uniqueConstraints=@UniqueConstraint(name="uk_weekly_target_milestone_week",columnNames={"milestone_id","week_number"}))
public class WeeklyTarget{
 @Id @Column(nullable=false,updatable=false) private UUID id;
 @Column(name="milestone_id",nullable=false) private UUID milestoneId;
 @Column(nullable=false,length=150) private String title;
 @Column(length=1000) private String description;
 @Column(name="week_number",nullable=false) private Integer weekNumber;
 @Column(name="start_date",nullable=false) private LocalDate startDate;
 @Column(name="end_date",nullable=false) private LocalDate endDate;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private WeeklyTargetStatus status;
 @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
 @Column(name="updated_at",nullable=false) private OffsetDateTime updatedAt;
 protected WeeklyTarget(){}
 public static WeeklyTarget create(UUID milestoneId,String title,String description,Integer weekNumber,LocalDate startDate,LocalDate endDate){
  WeeklyTarget w=new WeeklyTarget();w.id=UUID.randomUUID();w.milestoneId=milestoneId;w.title=title.trim();w.description=description;
  w.weekNumber=weekNumber;w.startDate=startDate;w.endDate=endDate;w.status=WeeklyTargetStatus.PENDING;
  w.createdAt=OffsetDateTime.now();w.updatedAt=w.createdAt;return w;
 }
 public UUID getId(){return id;} public UUID getMilestoneId(){return milestoneId;} public String getTitle(){return title;}
 public String getDescription(){return description;} public Integer getWeekNumber(){return weekNumber;}
 public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;}
 public WeeklyTargetStatus getStatus(){return status;} public OffsetDateTime getCreatedAt(){return createdAt;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
}