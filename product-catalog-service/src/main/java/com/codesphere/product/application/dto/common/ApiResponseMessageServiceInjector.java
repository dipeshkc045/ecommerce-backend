package com.codesphere.product.application.dto.common;

import com.codesphere.product.application.service.MessageService;
import org.springframework.stereotype.Component;

/**
 * External injector to set MessageService for ApiResponse without placing
 * Spring annotations on DTOs.
 */
@Component
public class ApiResponseMessageServiceInjector {

    public ApiResponseMessageServiceInjector(MessageService messageService) {
        GlobalApiResponse.setMessageService(messageService);
    }
}
