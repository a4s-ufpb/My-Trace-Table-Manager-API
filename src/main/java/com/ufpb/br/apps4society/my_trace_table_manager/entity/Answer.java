package com.ufpb.br.apps4society.my_trace_table_manager.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity(name = "tb_user_answer")
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "trace_table_id")
    private TraceTable traceTable;

    @Column(columnDefinition = "TEXT")
    private String answerData;

    private LocalDateTime createdAt;

    public Answer() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public TraceTable getTraceTable() { return traceTable; }
    public void setTraceTable(TraceTable traceTable) { this.traceTable = traceTable; }
    public String getAnswerData() { return answerData; }
    public void setAnswerData(String answerData) { this.answerData = answerData; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}