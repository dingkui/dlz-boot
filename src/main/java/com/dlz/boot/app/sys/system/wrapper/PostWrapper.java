package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.base.BaseEntityWrapper;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.entity.Post;
import com.dlz.boot.app.sys.system.vo.PostVO;
import com.dlz.boot.comm.utils.BeanUtil;

import java.util.Objects;

/**
 * 岗位表包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class PostWrapper extends BaseEntityWrapper<Post, PostVO> {

	public static PostWrapper build() {
		return new PostWrapper();
	}

	@Override
	public PostVO entityVO(Post post) {
		PostVO postVO = Objects.requireNonNull(BeanUtil.copy(post, PostVO.class));
		String categoryName = DictCache.POST_CATEGORY.getValue(post.getCategory());
		postVO.setCategoryName(categoryName);
		return postVO;
	}

}
