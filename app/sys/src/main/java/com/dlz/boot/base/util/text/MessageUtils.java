package com.dlz.boot.base.util.text;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

@RequiredArgsConstructor
public class MessageUtils {
    private final MessageSource source;

    public String message(String code, Object... args) {
        return source.getMessage(code, args, LocaleContextHolder.getLocale());
    }
}
