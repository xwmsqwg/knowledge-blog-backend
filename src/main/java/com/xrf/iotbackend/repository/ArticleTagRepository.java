package com.xrf.iotbackend.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xrf.iotbackend.model.dto.ArticleTagsDTO;
import com.xrf.iotbackend.model.entity.ArticleTag;
import com.xrf.iotbackend.model.vo.TagSimpleVO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ArticleTagRepository extends BaseMapper<ArticleTag> {

    List<TagSimpleVO> selectTagsByArticleId(Integer articleId);

    @MapKey("articleId")
    Map<Integer, ArticleTagsDTO> selectTagsByArticleIds(
            @Param("articleIds") List<Integer> articleIds
    );

}
