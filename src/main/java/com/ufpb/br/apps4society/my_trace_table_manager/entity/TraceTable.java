package com.ufpb.br.apps4society.my_trace_table_manager.entity;

import com.ufpb.br.apps4society.my_trace_table_manager.dto.tracetable.TraceTableRequest;
import com.ufpb.br.apps4society.my_trace_table_manager.dto.tracetable.TraceTableResponse;
import com.ufpb.br.apps4society.my_trace_table_manager.service.MinioService;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.ufpb.br.apps4society.my_trace_table_manager.util.TableSerializationUtil;

@Entity(name = "tb_trace_table")
@AllArgsConstructor
@NoArgsConstructor
public class TraceTable implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String exerciseName;

    private String imgName;

    private String programmingLanguage;

    @Column(columnDefinition = "TEXT")
    private String header;

    @Column(columnDefinition = "TEXT")
    private String shownTraceTable;

    @Column(columnDefinition = "TEXT")
    private String expectedTraceTable;

    @Column(columnDefinition = "TEXT")
    private String typeTable;

    @ManyToOne
    private User creator;

    @ManyToMany
    @JoinTable(name = "trace_table_theme", joinColumns = @JoinColumn(name = "trace_table_id"), inverseJoinColumns = @JoinColumn(name = "theme_id"))
    private List<Theme> themes = new ArrayList<>();

    public TraceTable() {}

    public TraceTable(TraceTableRequest traceTableRequest, User creator, List<Theme> themes) {
        this.exerciseName = traceTableRequest.exerciseName();
        this.programmingLanguage = traceTableRequest.programmingLanguage();
        this.header = TableSerializationUtil.serializeHeader(traceTableRequest.header());
        this.shownTraceTable = TableSerializationUtil.serializeTable(traceTableRequest.shownTraceTable());
        this.expectedTraceTable = TableSerializationUtil.serializeTable(traceTableRequest.expectedTraceTable());
        this.typeTable = TableSerializationUtil.serializeTable(traceTableRequest.typeTable());
        this.creator = creator;
        this.themes = themes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public String getImgName() { return imgName; }
    public void setImgName(String imgName) { this.imgName = imgName; }
    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }
    public String getHeader() { return header; }
    public void setHeader(String header) { this.header = header; }
    public String getShownTraceTable() { return shownTraceTable; }
    public void setShownTraceTable(String shownTraceTable) { this.shownTraceTable = shownTraceTable; }
    public String getExpectedTraceTable() { return expectedTraceTable; }
    public void setExpectedTraceTable(String expectedTraceTable) { this.expectedTraceTable = expectedTraceTable; }
    public String getTypeTable() { return typeTable; }
    public void setTypeTable(String typeTable) { this.typeTable = typeTable; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }
    public List<Theme> getThemes() { return themes; }
    public void setThemes(List<Theme> themes) { this.themes = themes; }

    public TraceTableResponse entityToResponse(MinioService minioService) {
        return new TraceTableResponse(
                id,
                exerciseName,
                imgName != null ? minioService.getObjectUrl(imgName) : null,
                programmingLanguage,
                TableSerializationUtil.deserializeHeader(header),
                TableSerializationUtil.deserializeTable(shownTraceTable),
                TableSerializationUtil.deserializeTable(expectedTraceTable),
                TableSerializationUtil.deserializeTable(typeTable),
                creator.entityToResponse());
    }
}
