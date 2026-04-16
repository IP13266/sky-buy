package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.common.exception.BizException;
import com.example.common.exception.ErrorCode;
import com.example.dto.AddressDTO;
import com.example.entity.UserAddressEntity;
import com.example.mapper.AddressMapper;
import com.example.service.AddressService;
import com.example.vo.AddressVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final int MAX_ADDRESS_COUNT = 10;

    private final AddressMapper addressMapper;

    @Override
    public List<AddressVO> listAddresses(Long userId) {
        LambdaQueryWrapper<UserAddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddressEntity::getUserId, userId);
        wrapper.orderByDesc(UserAddressEntity::getIsDefault)
               .orderByDesc(UserAddressEntity::getCreateTime);
        List<UserAddressEntity> list = addressMapper.selectList(wrapper);
        return list.stream().map(this::convertToAddressVO).collect(Collectors.toList());
    }

    @Override
    public AddressVO getAddress(Long userId, Long addressId) {
        UserAddressEntity address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId) || address.getDeleted() == 1) {
            throw new BizException(ErrorCode.ADDRESS_NOT_FOUND);
        }
        return convertToAddressVO(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAddress(Long userId, AddressDTO dto) {
        LambdaQueryWrapper<UserAddressEntity> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(UserAddressEntity::getUserId, userId);
        long count = addressMapper.selectCount(countWrapper);
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BizException(ErrorCode.ADDRESS_LIMIT_EXCEEDED);
        }

        UserAddressEntity address = new UserAddressEntity();
        address.setUserId(userId);
        address.setContactName(dto.getContactName());
        address.setContactPhone(dto.getContactPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());

        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefaultAddress(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        addressMapper.insert(address);
        log.info("创建地址: userId={}, addressId={}", userId, address.getId());
        return address.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, AddressDTO dto) {
        UserAddressEntity address = addressMapper.selectById(dto.getId());
        if (address == null || !address.getUserId().equals(userId) || address.getDeleted() == 1) {
            throw new BizException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        address.setContactName(dto.getContactName());
        address.setContactPhone(dto.getContactPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());

        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefaultAddress(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        addressMapper.updateById(address);
        log.info("更新地址: userId={}, addressId={}", userId, dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        UserAddressEntity address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId) || address.getDeleted() == 1) {
            throw new BizException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        boolean wasDefault = address.getIsDefault() == 1;

        addressMapper.deleteById(addressId);

        if (wasDefault) {
            transferDefaultAddress(userId);
        }

        log.info("删除地址: userId={}, addressId={}", userId, addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        UserAddressEntity address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId) || address.getDeleted() == 1) {
            throw new BizException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        clearDefaultAddress(userId);

        address.setIsDefault(1);
        addressMapper.updateById(address);

        log.info("设置默认地址: userId={}, addressId={}", userId, addressId);
    }

    private void clearDefaultAddress(Long userId) {
        LambdaUpdateWrapper<UserAddressEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserAddressEntity::getUserId, userId)
               .eq(UserAddressEntity::getIsDefault, 1)
               .set(UserAddressEntity::getIsDefault, 0);
        addressMapper.update(null, wrapper);
    }

    private void transferDefaultAddress(Long userId) {
        LambdaQueryWrapper<UserAddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddressEntity::getUserId, userId)
               .orderByAsc(UserAddressEntity::getCreateTime)
               .last("LIMIT 1");
        UserAddressEntity oldestAddress = addressMapper.selectOne(wrapper);
        if (oldestAddress != null) {
            oldestAddress.setIsDefault(1);
            addressMapper.updateById(oldestAddress);
            log.info("转移默认地址: userId={}, newDefaultAddressId={}", userId, oldestAddress.getId());
        }
    }

    private AddressVO convertToAddressVO(UserAddressEntity address) {
        return AddressVO.builder()
                .id(address.getId())
                .contactName(address.getContactName())
                .contactPhone(address.getContactPhone())
                .province(address.getProvince())
                .city(address.getCity())
                .district(address.getDistrict())
                .detailAddress(address.getDetailAddress())
                .isDefault(address.getIsDefault())
                .build();
    }
}
