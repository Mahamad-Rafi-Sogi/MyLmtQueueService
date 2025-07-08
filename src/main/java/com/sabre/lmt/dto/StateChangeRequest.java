package com.sabre.lmt.dto;

import com.sabre.lmt.model.QueueState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StateChangeRequest {

    @NotBlank(message = "lniata must not be empty")
    private String lniata;

    @NotNull(message = "state must not be empty")
    private QueueState state;

    public String getLniata() {
        return lniata;
    }

    public void setLniata(String lniata) {
        this.lniata = lniata;
    }

    public QueueState getState() {
        return state;
    }

    public void setState(QueueState state) {
        this.state = state;
    }
}