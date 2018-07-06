package com.marksandspencer.extractor.component;

import java.time.LocalDate;

public class PeriodOfTime {

    private LocalDate start;

    private LocalDate end;

    public PeriodOfTime(final LocalDate start, final LocalDate end) {
        this.start = start;
        this.end = end;
    }

    public LocalDate getStart() {
        return start;
    }

    public void setStart(LocalDate start) {
        this.start = start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public void setEnd(LocalDate end) {
        this.end = end;
    }

}
