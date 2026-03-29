package com.codesphere.user_service.domain.user.service.impl;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.user.entity.Customer;
import com.codesphere.user_service.domain.user.service.AccountStatusChecker;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("customerAccountStatusChecker")
public class CustomerAccountStatusChecker implements AccountStatusChecker {
    @Override
    public void checkAccountStatus(Object account) {
        if (!(account instanceof Customer customer)) {
            throw new IllegalArgumentException("Account must be of type Customer");
        }

        if (customer.getStatus() == AccountStatus.SUSPENDED) {
            throw new UnauthorizedException("Account is suspended. Please contact support.");
        }

        if (customer.getStatus() == AccountStatus.DEACTIVATED) {
            throw new UnauthorizedException("Account is deactivated. Please contact support.");
        }
    }
}

