package com.base.modules.wms.aps.entity;

public class gantEntity {

    public String  id;
    public String  text;
    public String  start_date;
    public String  duration;
    public String  open;
    public String  parent;
    public String  type;
    public String toolTipsTxt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getOpen() {
        return open;
    }

    public void setOpen(String open) {
        this.open = open;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getToolTipsTxt() {
        return toolTipsTxt;
    }

    public void setToolTipsTxt(String toolTipsTxt) {
        this.toolTipsTxt = toolTipsTxt;
    }
}
