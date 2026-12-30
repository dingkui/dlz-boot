package com.dlz.boot.base.convert;

import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.lang.Nullable;
import org.springframework.util.StringValueResolver;

/**
 * 类型 转换 服务，添加了 IEnum 转换
 *
 * @author dk
 */
public class DlzConversionService extends ApplicationConversionService {
	@Nullable
	private static volatile DlzConversionService SHARED_INSTANCE;

	public DlzConversionService() {
		this(null);
	}

	public DlzConversionService(@Nullable StringValueResolver embeddedValueResolver) {
		super(embeddedValueResolver);
		super.addConverter(new EnumToStringConverter());
		super.addConverter(new StringToEnumConverter());
	}

	/**
	 * Return a shared default application {@code ConversionService} instance, lazily
	 * building it once needed.
	 * <p>
	 * Note: This method actually returns an {@link DlzConversionService}
	 * instance. However, the {@code ConversionService} signature has been preserved for
	 * binary compatibility.
	 * @return the shared {@code DlzConversionService} instance (never{@code null})
	 */
	public static GenericConversionService getInstance() {
		DlzConversionService sharedInstance = DlzConversionService.SHARED_INSTANCE;
		if (sharedInstance == null) {
			synchronized (DlzConversionService.class) {
				sharedInstance = DlzConversionService.SHARED_INSTANCE;
				if (sharedInstance == null) {
					sharedInstance = new DlzConversionService();
					DlzConversionService.SHARED_INSTANCE = sharedInstance;
				}
			}
		}
		return sharedInstance;
	}

}
