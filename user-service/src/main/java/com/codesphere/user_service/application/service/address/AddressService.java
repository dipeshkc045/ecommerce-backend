package com.codesphere.user_service.application.service.address;

import com.codesphere.user_service.application.dto.request.address.AddressRequest;
import com.codesphere.user_service.application.dto.response.address.AddressResponse;
import java.util.List;
import java.util.UUID;

public interface AddressService {
    AddressResponse createAddress(UUID userId, String userType, AddressRequest request);
    AddressResponse updateAddress(UUID userId, String userType, UUID addressId, AddressRequest request);
    void deleteAddress(UUID userId, String userType, UUID addressId);
    List<AddressResponse> getUserAddresses(UUID userId, String userType);
    AddressResponse getAddressById(UUID userId, String userType, UUID addressId);
    AddressResponse setDefaultAddress(UUID userId, String userType, UUID addressId);
}

