package com.training.assetmanagement.catalog.service;

import com.training.assetmanagement.catalog.domain.SupplierProfile;
import com.training.assetmanagement.catalog.domain.SupplierView;

import java.util.UUID;

public interface SupplierService {

    SupplierView create(String code, SupplierProfile profile);

    SupplierView update(UUID id, SupplierProfile profile);

    void deactivate(UUID id);

    void reactivate(UUID id);

    void delete(UUID id);
}
