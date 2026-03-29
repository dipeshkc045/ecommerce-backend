package com.codesphere.user_service.domain.user.service.impl;

import com.codesphere.user_service.domain.common.AccountStatus;
import com.codesphere.user_service.domain.user.entity.Merchant;
import com.codesphere.user_service.shared.exception.UnauthorizedException;
import com.codesphere.user_service.domain.user.service.AccountStatusChecker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Qualifier("merchantAccountStatusChecker")
public class MerchantAccountStatusChecker implements AccountStatusChecker {
    @Override
    public void checkAccountStatus(Object account) {
        if (!(account instanceof Merchant merchant)) {
            throw new IllegalArgumentException("Account must be of type Merchant");
        }

        if (merchant.getStatus() == AccountStatus.SUSPENDED) {
            throw new UnauthorizedException("Account is suspended. Please contact support.");
        }

        if (merchant.getStatus() == AccountStatus.DEACTIVATED) {
            throw new UnauthorizedException("Account is deactivated. Please contact support.");
        }
    }
}

