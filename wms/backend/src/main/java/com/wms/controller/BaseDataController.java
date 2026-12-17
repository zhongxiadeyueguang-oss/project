package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.entity.Location;
import com.wms.entity.Sku;
import com.wms.entity.Supplier;
import com.wms.entity.Warehouse;
import com.wms.service.BaseDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/base")
@RequiredArgsConstructor
public class BaseDataController {

    private final BaseDataService baseDataService;

    @GetMapping("/warehouses")
    public Result<List<Warehouse>> warehouses() {
        return Result.ok(baseDataService.warehouses());
    }

    @PostMapping("/warehouses")
    @RequirePerm("basedata:manage")
    public Result<Void> saveWarehouse(@RequestBody Warehouse warehouse) {
        baseDataService.saveWarehouse(warehouse);
        return Result.ok();
    }

    @DeleteMapping("/warehouses/{id}")
    @RequirePerm("basedata:manage")
    public Result<Void> deleteWarehouse(@PathVariable Long id) {
        baseDataService.deleteWarehouse(id);
        return Result.ok();
    }

    @GetMapping("/locations")
    public Result<List<Location>> locations(@RequestParam(required = false) Long warehouseId,
                                            @RequestParam(required = false) String zone,
                                            @RequestParam(required = false) Boolean includeDisabled) {
        return Result.ok(baseDataService.locations(warehouseId, zone, includeDisabled));
    }

    @PostMapping("/locations")
    @RequirePerm("basedata:manage")
    public Result<Void> saveLocation(@RequestBody Location location) {
        baseDataService.saveLocation(location);
        return Result.ok();
    }

    @DeleteMapping("/locations/{id}")
    @RequirePerm("basedata:manage")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        baseDataService.deleteLocation(id);
        return Result.ok();
    }

    @GetMapping("/skus")
    public Result<IPage<Sku>> skus(@RequestParam(defaultValue = "1") long page,
                                   @RequestParam(defaultValue = "10") long size,
                                   @RequestParam(required = false) String kw,
                                   @RequestParam(required = false) String category) {
        return Result.ok(baseDataService.skuPage(page, size, kw, category));
    }

    @GetMapping("/skus/all")
    public Result<List<Sku>> allSkus() {
        return Result.ok(baseDataService.skus());
    }

    @PostMapping("/skus")
    @RequirePerm("basedata:manage")
    public Result<Void> saveSku(@RequestBody Sku sku) {
        baseDataService.saveSku(sku);
        return Result.ok();
    }

    @DeleteMapping("/skus/{id}")
    @RequirePerm("basedata:manage")
    public Result<Void> deleteSku(@PathVariable Long id) {
        baseDataService.deleteSku(id);
        return Result.ok();
    }

    @GetMapping("/suppliers")
    public Result<List<Supplier>> suppliers() {
        return Result.ok(baseDataService.suppliers());
    }

    @PostMapping("/suppliers")
    @RequirePerm("basedata:manage")
    public Result<Void> saveSupplier(@RequestBody Supplier supplier) {
        baseDataService.saveSupplier(supplier);
        return Result.ok();
    }

    @DeleteMapping("/suppliers/{id}")
    @RequirePerm("basedata:manage")
    public Result<Void> deleteSupplier(@PathVariable Long id) {
        baseDataService.deleteSupplier(id);
        return Result.ok();
    }
}
