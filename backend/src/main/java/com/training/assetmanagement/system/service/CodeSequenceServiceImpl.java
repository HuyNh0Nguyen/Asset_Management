package com.training.assetmanagement.system.service;

import com.training.assetmanagement.system.domain.SequenceKey;
import com.training.assetmanagement.system.repository.CodeSequenceJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CodeSequenceServiceImpl implements CodeSequenceService {

    private final CodeSequenceJdbcRepository codeSequenceJdbcRepository;
    private final CodeSequenceInitializer codeSequenceInitializer;
    private final Clock clock;

    // Không SELECT ... FOR UPDATE trên khóa chưa có: Hai giao dịch cùng giữ khoá khe rồi cùng INSERT -> deadlock
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int next(SequenceKey key) {
        if (!codeSequenceJdbcRepository.exists(key)) {
            codeSequenceInitializer.ensure(key);
        }
        int value = codeSequenceJdbcRepository.lockNextValue(key);
        codeSequenceJdbcRepository.advance(key, value + 1, LocalDateTime.now(clock));
        return value;
    }
}
