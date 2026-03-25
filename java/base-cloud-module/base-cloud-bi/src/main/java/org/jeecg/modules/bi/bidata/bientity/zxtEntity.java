package org.jeecg.modules.bi.bidata.bientity;

import com.google.gson.annotations.SerializedName;

import java.util.List;
public class zxtEntity {
    @SerializedName("data")
    public Bean data;
    public Bean getData() {
        return data;
    }
    public void setData(Bean data) {
        this.data = data;
    }

    public static class Bean {
        @SerializedName("name")
        private List<String> categories;
        @SerializedName("series")
        private List<SeriesB> series;

        public void setCategories(List<String> categories) {
            this.categories = categories;
        }

        public List<String> getCategories() {
            return categories;
        }

        public void setSeries(List<SeriesB> series) {
            this.series = series;
        }

        public List<SeriesB> getSeries() {
            return series;
        }

        public static class SeriesB {
            @SerializedName("name")
            private String name;
            @SerializedName("data")
            private List<Long> data;

            public void setName(String name) {
                this.name = name;
            }

            public String getName() {
                return name;
            }

            public void setData(List<Long> data) {
                this.data=data;
            }

            public List<Long> getData() {
                return data;
            }
        }
    }

}
