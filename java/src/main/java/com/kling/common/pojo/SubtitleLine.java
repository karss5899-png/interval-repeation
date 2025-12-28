package com.kling.common.pojo;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import com.alibaba.fastjson2.annotation.JSONType;
import lombok.Data;

@Data
@JSONType(orders = {"start", "end", "text"})
public class SubtitleLine implements SegmentDefine {
    public String start;
    public String end;
    @JSONField(serialize = false, deserialize = false)
    public String style;
    @JSONField(serialize = false, deserialize = false)
    public String text;
    @JSONField(serialize = false, deserialize = false)
    public String chineseText;
    @JSONField(name = "text")
    public String englishText;

    /**
     * 距离下一句字幕的间隔时间（毫秒）
     */
    @JSONField(serialize = false, deserialize = false)
    public Long gapToNext;

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}