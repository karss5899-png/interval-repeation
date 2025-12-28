package com.kling.api.ai.response;

import com.kling.common.pojo.SegmentDefine;
import lombok.Data;

@Data
public class SegmentResponse implements SegmentDefine {
    private String start;
    private String end;
    private String text;
}
