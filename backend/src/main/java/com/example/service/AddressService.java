package com.example.service;

import com.example.dto.AddressDTO;
import com.example.vo.AddressVO;
import java.util.List;

public interface AddressService {
    List<AddressVO> listAddresses(Long userId);

    AddressVO getAddress(Long userId, Long addressId);

    Long createAddress(Long userId, AddressDTO dto);

    void updateAddress(Long userId, AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefaultAddress(Long userId, Long addressId);
}
