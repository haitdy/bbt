package guat.lxy.smartshop.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import guat.lxy.smartshop.entity.Product;
import guat.lxy.smartshop.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // Redis缓存key前缀
    private static final String PRODUCT_LIST_KEY_PREFIX = "product:list:";

    // 分页 + 多条件查询（带Redis缓存）
    public PageInfo<Product> findByPage(int pageNum, int pageSize,
                                        String name, Integer catId,
                                        Double minPrice, Double maxPrice) {

        String cacheKey = PRODUCT_LIST_KEY_PREFIX +
                pageNum + "_" + pageSize + "_" +
                name + "_" + catId + "_" +
                minPrice + "_" + maxPrice;

        // 1. 先从Redis查
        Object obj = redisTemplate.opsForValue().get(cacheKey);

        if (obj != null) {
            System.out.println("===== 商品列表命中Redis缓存 =====");
            return (PageInfo<Product>) obj;
        }

        // 2. Redis没有，查数据库
        System.out.println("===== 商品列表查数据库 =====");
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findByCondition(name, catId, minPrice, maxPrice);
        PageInfo<Product> pageInfo = new PageInfo<>(list);

        // 3. 存入Redis，5分钟过期
        redisTemplate.opsForValue().set(cacheKey, pageInfo, 5, TimeUnit.MINUTES);

        return pageInfo;
    }

    // 清理商品列表缓存
    public void clearListCache() {
        Set<String> keys = redisTemplate.keys(PRODUCT_LIST_KEY_PREFIX + "*");
        if (keys != null && keys.size() > 0) {
            redisTemplate.delete(keys);
            System.out.println("===== 商品列表缓存已清理，共清理 " + keys.size() + " 条 =====");
        }
    }

    // 根据ID查询商品（声明式缓存）
    @Cacheable(value = "product", key = "#id")
    public Product findById(Integer id) {
        System.out.println("===== 根据ID查商品（走数据库）=====");
        return productMapper.findById(id);
    }

    // 新增商品
    @CacheEvict(value = "product", allEntries = true)
    public boolean add(Product product) {
        int result = productMapper.add(product);
        clearListCache(); // 清理列表缓存
        return result > 0;
    }

    // 修改商品
    @CachePut(value = "product", key = "#product.id")
    public Product update(Product product) {
        productMapper.update(product);
        clearListCache(); // 清理列表缓存
        return productMapper.findById(product.getId());
    }

    // 删除商品
    @CacheEvict(value = "product", key = "#id")
    public boolean delete(Integer id) {
        int result = productMapper.delete(id);
        clearListCache(); // 清理列表缓存
        return result > 0;
    }
}