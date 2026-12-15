package com.ufpb.br.apps4society.my_trace_table_manager.entity;

import com.ufpb.br.apps4society.my_trace_table_manager.dto.theme.ThemeRequest;
import com.ufpb.br.apps4society.my_trace_table_manager.dto.theme.ThemeResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "tb_theme")
@AllArgsConstructor
@NoArgsConstructor
public class Theme implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @ManyToOne
    private User creator;

    @ManyToMany(mappedBy = "themes")
    private List<TraceTable> traceTables = new ArrayList<>();

    public Theme() {}

    public Theme(ThemeRequest themeRequest, User creator) {
        this.name = themeRequest.name();
        this.creator = creator;
    }

    public Theme(Long id, String name, User creator, List<TraceTable> traceTables) {
        this.id = id;
        this.name = name;
        this.creator = creator;
        this.traceTables = traceTables;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }
    public List<TraceTable> getTraceTables() { return traceTables; }
    public void setTraceTables(List<TraceTable> traceTables) { this.traceTables = traceTables; }

    public ThemeResponse entityToResponse() {
        return new ThemeResponse(id, name, creator.entityToResponse());
    }

    public void addTraceTable(TraceTable traceTable) {
        this.traceTables.add(traceTable);
    }
}
