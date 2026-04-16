package com.example.controller;

import com.example.common.result.Result;
import com.example.dto.AddressDTO;
import com.example.interceptor.AuthInterceptor;
import com.example.service.AddressService;
import com.example.vo.AddressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
@Tag(name = "地址接口")
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    @Operation(summary = "地址列表")
    public Result<List<AddressVO>> listAddresses() {
        Long userId = AuthInterceptor.getUserId();
        return Result.success(addressService.listAddresses(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "地址详情")
    public Result<AddressVO> getAddress(@PathVariable Long id) {
        Long userId = AuthInterceptor.getUserId();
        return Result.success(addressService.getAddress(userId, id));
    }

    @PostMapping
    @Operation(summary = "新增地址")
    public Result<Long> createAddress(@Valid @RequestBody AddressDTO dto) {
        Long userId = AuthInterceptor.getUserId();
        return Result.success(addressService.createAddress(userId, dto));
    }

    @PutMapping
    @Operation(summary = "更新地址")
    public Result<Void> updateAddress(@Valid @RequestBody AddressDTO dto) {
        Long userId = AuthInterceptor.getUserId();
        addressService.updateAddress(userId, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除地址")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        Long userId = AuthInterceptor.getUserId();
        addressService.deleteAddress(userId, id);
        return Result.success();
    }

    @PutMapping("/default/{id}")
    @Operation(summary = "设置默认地址")
    public Result<Void> setDefaultAddress(@PathVariable Long id) {
        Long userId = AuthInterceptor.getUserId();
        addressService.setDefaultAddress(userId, id);
        return Result.success();
    }
}
