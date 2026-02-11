package com.dlz.boot.app.sys.desk.wrapper;

import com.dlz.boot.app.comm.base.BaseEntityWrapper;
import com.dlz.boot.app.sys.desk.entity.Notice;
import com.dlz.boot.app.sys.desk.vo.NoticeVO;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.comm.utils.BeanUtil;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.ValUtil;

import java.util.Map;
import java.util.Objects;

/**
 * Notice包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class NoticeWrapper extends BaseEntityWrapper<Notice, NoticeVO> {

	public static NoticeWrapper build() {
		return new NoticeWrapper();
	}

	@Override
	public NoticeVO entityVO(Notice notice) {
		NoticeVO noticeVO = Objects.requireNonNull(BeanUtil.copy(notice, NoticeVO.class));
		String dictValue = DictCache.NOTICE.getValue(noticeVO.getCategory());
		noticeVO.setCategoryName(dictValue);
		return noticeVO;
	}

	/**
	 * 查询条件处理
	 */
	public void noticeQuery(Map<String, Object> notice) {
		// 此场景仅在 pg数据库 map类型传参的情况下需要处理，entity传参已经包含数据类型，则无需关心
		// 针对 pg数据库 int类型字段查询需要强转的处理示例
		String searchKey = "category";
		if (StringUtils.isNotEmpty(notice.get(searchKey))) {
			// 数据库字段为int类型，设置"="查询，具体查询参数请见 @com.dlz.boot.core.mp.support.SqlKeyword
			notice.put(searchKey.concat("_equal"), ValUtil.toInt(notice.get(searchKey)));
			// 默认"like"查询，pg数据库 场景会报错，所以将其删除
			notice.remove(searchKey);
		}
	}

}
