package com.codesphere.user_service.application.service.address.impl;

import com.codesphere.user_service.application.dto.request.address.AddressRequest;
import com.codesphere.user_service.application.dto.response.address.AddressResponse;
import com.codesphere.user_service.application.service.address.AddressService;
import com.codesphere.user_service.domain.address.entity.Address;
import com.codesphere.user_service.domain.address.repository.AddressRepository;
import com.codesphere.user_service.infrastructure.mybatis.mapper.AddressReadMapper;
import com.codesphere.user_service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;
    private final AddressReadMapper addressReadMapper;

    @Override
    @Transactional
    public AddressResponse createAddress(UUID userId, String userType, AddressRequest request) {
        // If this is set as default, unset other defaults
        if (Boolean.TRUE.equals(request.isDefault())) {
            unsetDefaultAddresses(userId, Address.UserType.valueOf(userType));
        }

        Address address = new Address();
        address.setUserId(userId);
        address.setUserType(Address.UserType.valueOf(userType));
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setCountry(request.country());
        address.setZipCode(request.zipCode());
        address.setLandmark(request.landmark());
        address.setType(request.type());
        address.setIsDefault(request.isDefault() != null ? request.isDefault() : false);
        address.setIsActive(true);
        address.setLabel(request.label());

        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(UUID userId, String userType, UUID addressId, AddressRequest request) {
        Address address = getAddress(addressId);

        if (!address.getUserId().equals(userId) || !address.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("Address", addressId.toString());
        }

        // If setting as default, unset other defaults
        if (Boolean.TRUE.equals(request.isDefault()) && !address.getIsDefault()) {
            unsetDefaultAddresses(userId, Address.UserType.valueOf(userType));
        }

        address.setAddressLine1(request.addressLine1());
        if (request.addressLine2() != null) address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setCountry(request.country());
        address.setZipCode(request.zipCode());
        if (request.landmark() != null) address.setLandmark(request.landmark());
        address.setType(request.type());
        if (request.isDefault() != null) address.setIsDefault(request.isDefault());
        if (request.label() != null) address.setLabel(request.label());

        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    @Override
    @Transactional
    public void deleteAddress(UUID userId, String userType, UUID addressId) {
        Address address = getAddress(addressId);

        if (!address.getUserId().equals(userId) || !address.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("Address", addressId.toString());
        }

        address.setIsActive(false);
        addressRepository.save(address);
    }

    @Override
    public List<AddressResponse> getUserAddresses(UUID userId, String userType) {
        List<Address> addresses = addressReadMapper.findActiveAddresses(userId, Address.UserType.valueOf(userType));
        return addresses.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public AddressResponse getAddressById(UUID userId, String userType, UUID addressId) {
        Address address = getAddress(addressId);

        if (!address.getUserId().equals(userId) || !address.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("Address", addressId.toString());
        }

        return mapToResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(UUID userId, String userType, UUID addressId) {
        Address address = getAddress(addressId);

        if (!address.getUserId().equals(userId) || !address.getUserType().name().equals(userType)) {
            throw new ResourceNotFoundException("Address", addressId.toString());
        }

        unsetDefaultAddresses(userId, Address.UserType.valueOf(userType));
        address.setIsDefault(true);
        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    private void unsetDefaultAddresses(UUID userId, Address.UserType userType) {
        Address defaultAddress = addressReadMapper.findDefaultAddress(userId, userType);
        if (defaultAddress != null) {
            defaultAddress.setIsDefault(false);
            addressRepository.save(defaultAddress);
        }
    }

    private Address getAddress(UUID addressId) {
        Address address = addressReadMapper.findById(addressId);
        if (address == null) {
            throw new ResourceNotFoundException("Address", addressId.toString());
        }
        return address;
    }

    private AddressResponse mapToResponse(Address address) {
        return AddressResponse.builder().id(address.getId()).addressLine1(address.getAddressLine1()).addressLine2(address.getAddressLine2()).city(address.getCity()).state(address.getState()).country(address.getCountry()).zipCode(address.getZipCode()).landmark(address.getLandmark()).type(address.getType()).isDefault(address.getIsDefault()).isActive(address.getIsActive()).label(address.getLabel()).createdAt(address.getCreatedAt()).updatedAt(address.getUpdatedAt()).build();
    }
}
