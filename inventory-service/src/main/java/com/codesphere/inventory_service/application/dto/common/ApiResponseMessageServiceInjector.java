package com.codesphere.inventory_service.application.dto.common;

import com.codesphere.inventory_service.application.service.MessageService;
import org.springframework.stereotype.Component;

/**
 * External injector to set MessageService for GlobalApiResponse.
 */
@Component
public class ApiResponseMessageServiceInjector {

    public ApiResponseMessageServiceInjector(MessageService messageService) {
        GlobalApiResponse.setMessageService(messageService);
    }
}
