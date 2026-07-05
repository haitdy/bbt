package guat.lxy.smartshop.mapper;

import guat.lxy.smartshop.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    // 查询所有分类
    @Select("SELECT * FROM category ORDER BY id")
    List<Category> findAll();
}