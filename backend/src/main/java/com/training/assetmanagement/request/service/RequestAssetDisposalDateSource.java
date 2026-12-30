package com.training.assetmanagement.request.service;

import com.training.assetmanagement.asset.service.AssetDisposalDateSource;
import com.training.assetmanagement.request.repository.DisposalDateJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

// Miền request hiện thực cổng của asset - chỉ tiêm repository của chính mình (khuôn LifecucleAssetHoldingSource)
@Service
@RequiredArgsConstructor
public class RequestAssetDisposalDateSource implements AssetDisposalDateSource {

    private final DisposalDateJdbcRepository disposalDateJdbcRepository;

    @Override
    public Map<UUID, LocalDate> disposalDates(Collection<UUID> assetIds) {
        return disposalDateJdbcRepository.findDisposalDates(assetIds);
    }
}
