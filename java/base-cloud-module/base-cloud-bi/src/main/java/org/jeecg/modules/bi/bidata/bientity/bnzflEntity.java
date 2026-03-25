package org.jeecg.modules.bi.bidata.bientity;

import com.google.gson.annotations.SerializedName;

public class bnzflEntity {
    @SerializedName("value")
    private long value;
    public void setValue(long value) {
        this.value = value;
    }
    public long getValue() {
        return value;
    }
}
