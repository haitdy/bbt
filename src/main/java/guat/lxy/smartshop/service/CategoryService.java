package guat.lxy.smartshop.service;

import guat.lxy.smartshop.entity.Category;
import guat.lxy.smartshop.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Redis缓存的key
    private static final String CATEGORY_LIST_KEY = "category:list";

    // 查询所有分类（优先查Redis，没有再查数据库）
    public List<Category> findAll() {
        // 1. 先从Redis查
        List<Category> list = (List<Category>) redisTemplate.opsForValue().get(CATEGORY_LIST_KEY);

        if (list != null && list.size() > 0) {
            // 2. Redis有，直接返回（不查数据库）
            System.out.println("===== 命中Redis缓存，不查数据库 =====");
            return list;
        }

        // 3. Redis没有，查数据库
        System.out.println("===== Redis没有，查询数据库 =====");
        list = categoryMapper.findAll();

        // 4. 把结果存入Redis，设置10分钟过期
        if (list != null && list.size() > 0) {
            redisTemplate.opsForValue().set(CATEGORY_LIST_KEY, list, 10, TimeUnit.MINUTES);
        }

        return list;
    }

    // 清理分类缓存（增删改分类时调用）
    public void clearCache() {
        redisTemplate.delete(CATEGORY_LIST_KEY);
        System.out.println("===== 分类缓存已清理 =====");
    }
}