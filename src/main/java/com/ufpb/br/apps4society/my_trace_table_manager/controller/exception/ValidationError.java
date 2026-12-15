package com.ufpb.br.apps4society.my_trace_table_manager.controller.exception;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ValidationError extends ErrorResponse{
    private final List<FieldMessage> fieldMessageList = new ArrayList<>();

    public ValidationError() {
        super();
    }

    public ValidationError(Instant timestamp, Integer code, String message, String path) {
        super(timestamp, code, message, path);
    }

    public void addErro(String field, String message){
        this.fieldMessageList.add(new FieldMessage(field, message));
    }

    public List<FieldMessage> getFieldMessageList() {
        return fieldMessageList;
    }
}
