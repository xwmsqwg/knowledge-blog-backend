package com.xrf.iotbackend.model.dto;

import com.xrf.iotbackend.model.vo.TagSimpleVO;
import lombok.Data;

import java.util.List;

@Data
public class ArticleTagsDTO {
    private Integer articleId;
    private List<TagSimpleVO> tags;
}
