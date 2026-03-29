package com.codesphere.inventory_service.shared.exception;

import com.codesphere.inventory_service.application.service.MessageService;
import org.springframework.stereotype.Component;

@Component
public class BaseExceptionMessageServiceInjector {

    public BaseExceptionMessageServiceInjector(MessageService messageService) {
        BaseException.setMessageService(messageService);
    }
}
