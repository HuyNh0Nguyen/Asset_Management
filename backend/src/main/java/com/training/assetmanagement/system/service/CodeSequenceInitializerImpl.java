package com.training.assetmanagement.system.service;

import com.training.assetmanagement.shared.persistence.UuidV7;
import com.training.assetmanagement.system.domain.SequenceKey;
import com.training.assetmanagement.system.repository.CodeSequenceJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CodeSequenceInitializerImpl implements CodeSequenceInitializer {

    private static final Logger log = LoggerFactory.getLogger(CodeSequenceInitializerImpl.class);

    private final CodeSequenceJdbcRepository codeSequenceJdbcRepository;
    private final Clock clock;

    // Chỉ chờ khi giao dịch khác vừa chèn cùng khóa - bên kia không chờ mình nên không có vòng.
    // Cần kết nối thứ hai, chỉ xảy ra với mã đầu tiên của một loại trong năm
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ensure(SequenceKey key) {
        codeSequenceJdbcRepository.insertIfAbsent(UuidV7.generate(clock), key, LocalDateTime.now(clock));
        log.info("Code sequence {} ensured", key.value());
    }
}
